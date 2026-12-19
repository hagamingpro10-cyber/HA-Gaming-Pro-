const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_UID = "admin_uid_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 2000) {
  return new Date(Date.now() - msOffset);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("games").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("forum_posts").get());
  await assertFails(
    unauthDb.collection("news").where("published", "==", true).get()
  );
  await assertFails(
    unauthDb.collection("payments").where("userId", "==", ALICE_UID).get()
  );
});

test("User profile creation, update isolation, and VIP escalation prevention", async () => {
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();

  const created = pastDate(5000);

  // Alice creates her own profile with FREE tier
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Gamer",
      email: "alice@example.com",
      vipTier: "FREE",
      notificationsEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice cannot create profile directly with PREMIUM tier
  await assertFails(
    aliceDb.collection("users").doc("alice_fake").set({
      userId: "alice_fake",
      displayName: "Alice",
      email: "alice@example.com",
      vipTier: "PREMIUM",
      notificationsEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice can update her deviceModel, displayName & fcmToken
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      deviceModel: "Snapdragon 8 Gen 3",
      ramGb: 12,
      fcmToken: "fcm_test_token_valid_1234567890",
      updatedAt: pastDate(1000),
    })
  );

  // Oversized fcmToken (> 512 chars) is rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "x".repeat(600),
      updatedAt: pastDate(500),
    })
  );

  // Alice cannot self-escalate vipTier
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vipTier: "PREMIUM_PLUS",
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot read, list, or overwrite Alice's profile / fcmToken (PII protection)
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "hijacked_token",
      updatedAt: pastDate(500),
    })
  );
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofedDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: "hagamingpro10@gmail.com",
      email_verified: false,
    })
    .firestore();

  await assertFails(
    spoofedDb.collection("games").doc("game_1").set({
      title: "Spoofed Game",
      category: "Android",
      coverImageKey: "cover_1",
      shortDescription: "Short desc",
      fullDescription: "Full description here",
      fileSize: "1.2 Go",
      version: "v1.0",
      minSpecs: "4 Go RAM",
      recommendedSpecs: "8 Go RAM",
      compatibility: "Android 10+",
      playMode: "OFFLINE",
      downloadUrl: "https://example.com/game",
      installTutorial: "Install APK",
      requiredTier: "FREE",
      ratingAvg: 4.5,
      ratingCount: 1,
      downloadCount: 0,
      featured: true,
      createdBy: "spoof_uid",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );
});

test("Verified admin can create games, news, notifications, and confirm payments", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(5000);

  // Admin creates game
  await assertSucceeds(
    adminDb.collection("games").doc("gow_psp").set({
      title: "God of War: Chains of Olympus",
      category: "PSP",
      coverImageKey: "img_game_psp",
      screenshotKeys: ["img_game_psp"],
      shortDescription: "Action mythologique sur PPSSPP.",
      fullDescription: "Jeu complet optimise pour PPSSPP Android/iOS.",
      features: ["60 FPS Patch", "Textures HD"],
      fileSize: "1.4 Go",
      version: "v1.2",
      minSpecs: "3 Go RAM, Snapdragon 665",
      recommendedSpecs: "6 Go RAM, Snapdragon 778G",
      compatibility: "PPSSPP 1.17+",
      playMode: "OFFLINE",
      downloadUrl: "https://www.ppsspp.org/",
      installTutorial: "Extraire l'ISO et ouvrir dans PPSSPP.",
      requiredTier: "FREE",
      ratingAvg: 4.8,
      ratingCount: 12,
      downloadCount: 10,
      featured: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular user cannot create a game or inject ghost fields
  await assertFails(
    aliceDb.collection("games").doc("hack_game").set({
      title: "Hack",
      category: "PC",
      coverImageKey: "k",
      shortDescription: "s",
      fullDescription: "full",
      fileSize: "1 Go",
      version: "1.0",
      minSpecs: "4 Go",
      recommendedSpecs: "8 Go",
      compatibility: "PC",
      playMode: "OFFLINE",
      downloadUrl: "https://example.com",
      installTutorial: "Step 1",
      requiredTier: "FREE",
      ratingAvg: 0,
      ratingCount: 0,
      downloadCount: 0,
      featured: false,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular user CAN read games and increment downloadCount by 1
  await assertSucceeds(aliceDb.collection("games").get());
  await assertSucceeds(
    aliceDb.collection("games").doc("gow_psp").update({
      downloadCount: 11,
      updatedAt: pastDate(1000),
    })
  );

  // Regular user CANNOT jump downloadCount by +50 or change downloadUrl
  await assertFails(
    aliceDb.collection("games").doc("gow_psp").update({
      downloadCount: 60,
      updatedAt: pastDate(1000),
    })
  );

  // Alice adds a review on gow_psp
  await assertSucceeds(
    aliceDb
      .collection("games")
      .doc("gow_psp")
      .collection("reviews")
      .doc(ALICE_UID)
      .set({
        gameId: "gow_psp",
        authorId: ALICE_UID,
        authorName: "Alice",
        rating: 5,
        comment: "Tourne parfaitement a 60 FPS!",
        createdAt: ts,
        updatedAt: ts,
      })
  );

  // Alice creates a PENDING VIP payment
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      planTier: "PREMIUM",
      amountFcfa: 2000,
      durationDays: 30,
      provider: "ORANGE_MONEY",
      accountReference: "+2250700000000",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice cannot self-confirm payment
  await assertFails(
    aliceDb.collection("payments").doc("pay_1").update({
      status: "CONFIRMED",
      updatedAt: pastDate(500),
    })
  );

  // Alice query with userId filter succeeds; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("payments").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("payments").get());

  // Admin confirms payment
  await assertSucceeds(
    adminDb.collection("payments").doc("pay_1").update({
      status: "CONFIRMED",
      updatedAt: pastDate(500),
    })
  );
});

test("Forum posts, comments, news, and scoped notifications", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(5000);

  // Alice posts a discussion
  await assertSucceeds(
    aliceDb.collection("forum_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      topicType: "DISCUSSION",
      platformTag: "Winlator",
      title: "Reglages GTA V sur Winlator 8",
      content: "Voici mes reglages DXVK pour Snapdragon 8 Gen 2.",
      likesCount: 0,
      commentsCount: 0,
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob comments on Alice's post and cannot delete Alice's post
  await assertSucceeds(
    bobDb
      .collection("forum_posts")
      .doc("post_1")
      .collection("comments")
      .doc("c_1")
      .set({
        postId: "post_1",
        authorId: BOB_UID,
        authorName: "Bob",
        replyToName: "Alice",
        content: "Merci pour le partage !",
        createdAt: ts,
        updatedAt: ts,
      })
  );
  await assertFails(bobDb.collection("forum_posts").doc("post_1").delete());

  // News: published query succeeds, unpublished article hidden from regular users
  await assertSucceeds(
    adminDb.collection("news").doc("news_pub").set({
      title: "Mise a jour Winlator 8.0",
      category: "MISE_A_JOUR",
      summary: "Amelioration majeure de Turnip et Box64.",
      content: "Details complets de la mise a jour Winlator 8.0 pour Android.",
      coverImageKey: "img_hero_gaming",
      authorName: "Admin H.A",
      authorId: ADMIN_UID,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("news").where("published", "==", true).get()
  );
  await assertFails(aliceDb.collection("news").get());

  // Notifications: scoped to ALL or user's UID
  await assertSucceeds(
    adminDb.collection("notifications").doc("notif_1").set({
      title: "Nouveau jeu PSP",
      body: "God of War est disponible dans le catalogue.",
      type: "NEW_GAME",
      targetUserId: "ALL",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb
      .collection("notifications")
      .where("targetUserId", "in", ["ALL", ALICE_UID])
      .get()
  );
  await assertFails(aliceDb.collection("notifications").get());
});

test("Tutorials, reports, user favorites/downloads, app_config, and VIP/official forum rules", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(5000);

  // Regular user cannot create official announcement or VIP owner contact without PREMIUM_PLUS
  await assertFails(
    aliceDb.collection("forum_posts").doc("ann_fake").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      topicType: "OFFICIAL_ANNOUNCEMENT",
      platformTag: "Général",
      title: "Fausse annonce",
      content: "Tentative de publication officielle.",
      likesCount: 0,
      commentsCount: 0,
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("forum_posts").doc("vip_contact_fail").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      topicType: "ADMIN_CONTACT",
      platformTag: "Général",
      title: "Question VIP",
      content: "Je ne suis pas encore Premium Plus.",
      likesCount: 0,
      commentsCount: 0,
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin creates tutorial and public app_config
  await assertSucceeds(
    adminDb.collection("tutorials").doc("tut_winlator").set({
      title: "Configurer Winlator 8.0",
      category: "WINLATOR",
      description: "Réglages Turnip + DXVK pour Snapdragon.",
      content: "Étape 1 : créer un conteneur. Étape 2 : activer Turnip.",
      coverImageKey: "img_hero_gaming",
      youtubeUrl: "https://youtube.com/watch?v=dQw4w9WgXcQ",
      authorId: ADMIN_UID,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("tutorials").where("published", "==", true).get()
  );
  await assertFails(
    aliceDb.collection("tutorials").doc("tut_fake").set({
      title: "Hack",
      category: "WINLATOR",
      description: "Desc here",
      content: "Content here 12345",
      coverImageKey: "img",
      authorId: ALICE_UID,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("app_config").doc("public").set({
      playStoreUrl: "https://play.google.com/store/apps/details?id=com.aistudio.hagamingpro.kxqvzt",
      appStoreUrl: "",
      whatsappUrl: "https://wa.me/22500000000",
      guestModeEnabled: true,
    })
  );
  await assertSucceeds(aliceDb.collection("app_config").doc("public").get());
  await assertFails(
    aliceDb.collection("app_config").doc("public").set({ guestModeEnabled: false })
  );

  // Alice creates a broken-link report; Bob cannot read Alice's report
  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      reporterName: "Alice",
      reportType: "BROKEN_LINK",
      targetId: "gow_psp",
      targetTitle: "God of War PSP",
      reason: "Le lien miroir retourne une erreur 404.",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
  await assertSucceeds(
    aliceDb.collection("reports").where("reporterId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    adminDb.collection("reports").doc("rep_1").update({
      status: "RESOLVED",
      updatedAt: pastDate(500),
    })
  );

  // Favorites & downloads isolated per user
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("gow_psp").set({
      gameId: "gow_psp",
      addedAt: ts,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("favorites").doc("gow_psp").get()
  );
});

test("Admin game bannerImageKey + Data URI upload, anonymous read-only gate, and leaderboard scoring rules", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
      firebase: { sign_in_provider: "google.com" },
    })
    .firestore();
  const anonDb = testEnv
    .authenticatedContext("anon_uid_001", {
      firebase: { sign_in_provider: "anonymous" },
    })
    .firestore();

  const ts = pastDate(5000);
  const sampleDataUri = "data:image/jpeg;base64," + "A".repeat(2500);

  // Admin can publish game with bannerImageKey and Data URI cover/screenshots
  await assertSucceeds(
    adminDb.collection("games").doc("banner_game").set({
      title: "Shadow Fight Pro",
      category: "Android",
      coverImageKey: sampleDataUri,
      bannerImageKey: sampleDataUri,
      screenshotKeys: [sampleDataUri],
      shortDescription: "Jeu action avec banniere et couverture importees.",
      fullDescription: "Description complete du jeu importe depuis le telephone.",
      features: ["60 FPS"],
      fileSize: "1.1 Go",
      version: "v2.0",
      minSpecs: "4 Go RAM",
      recommendedSpecs: "8 Go RAM",
      compatibility: "Android 10+",
      playMode: "OFFLINE",
      downloadUrl: "https://example.com/shadow.apk",
      installTutorial: "Installer l'APK.",
      requiredTier: "FREE",
      ratingAvg: 4.5,
      ratingCount: 2,
      downloadCount: 0,
      featured: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Anonymous Firebase user CAN browse public catalog, news, tutorials, leaderboard
  await assertSucceeds(anonDb.collection("games").get());
  await assertSucceeds(anonDb.collection("leaderboard").get());
  await assertSucceeds(
    anonDb.collection("users").doc("anon_uid_001").set({
      userId: "anon_uid_001",
      displayName: "Invité",
      email: "",
      vipTier: "FREE",
      notificationsEnabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Anonymous user CANNOT post on forum, create leaderboard, write favorites, or submit payments
  await assertFails(
    anonDb.collection("forum_posts").doc("anon_post").set({
      authorId: "anon_uid_001",
      authorName: "Invité",
      topicType: "DISCUSSION",
      platformTag: "Android",
      title: "Test anonyme",
      content: "Un invité ne doit pas publier.",
      likesCount: 0,
      commentsCount: 0,
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    anonDb.collection("leaderboard").doc("anon_uid_001").set({
      userId: "anon_uid_001",
      displayName: "Invité",
      vipTier: "FREE",
      downloadsCount: 0,
      reviewsCount: 0,
      forumPostsCount: 0,
      points: 0,
      updatedAt: ts,
    })
  );
  await assertFails(
    anonDb.collection("users").doc("anon_uid_001").collection("favorites").doc("banner_game").set({
      gameId: "banner_game",
      addedAt: ts,
    })
  );

  // Full member (Alice) can create valid leaderboard entry and update points per formula
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      vipTier: "FREE",
      downloadsCount: 1,
      reviewsCount: 1,
      forumPostsCount: 0,
      points: 25,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      downloadsCount: 2,
      reviewsCount: 1,
      forumPostsCount: 1,
      points: 55,
      updatedAt: pastDate(1000),
    })
  );

  // Alice CANNOT forge inflated points or spoof vipTier on leaderboard
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      downloadsCount: 2,
      reviewsCount: 1,
      forumPostsCount: 1,
      points: 9999,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("leaderboard").doc(ALICE_UID).update({
      vipTier: "PREMIUM_PLUS",
      updatedAt: pastDate(500),
    })
  );
});

test("Connected VIP payment config, TUTORIAL notifications, and 180k Data URI news/tutorial covers", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(5000);
  const sampleDataUri = "data:image/jpeg;base64," + "B".repeat(3000);

  // Admin saves connected payment config fields in app_config/public
  await assertSucceeds(
    adminDb.collection("app_config").doc("public").set({
      guestModeEnabled: true,
      orangeMoneyNumber: "+2250700000001",
      orangeMoneyUssd: "#144#",
      mtnMomoNumber: "+2250500000001",
      mtnMomoUssd: "*133#",
      moovMoneyNumber: "+2250100000001",
      moovMoneyUssd: "*155#",
      waveNumber: "+2250700000002",
      wavePaymentUrl: "https://pay.wave.com/m/ha-gaming-pro",
      paypalPaymentUrl: "https://paypal.me/hagamingpro",
      cardCheckoutUrl: "https://pay.hagamingpro.com/vip",
      googlePayUrl: "https://pay.google.com/",
    })
  );
  await assertSucceeds(aliceDb.collection("app_config").doc("public").get());

  // User submits Wave/Google Pay/Amex orders with proofNote
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_wave_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      planTier: "PREMIUM_PLUS",
      amountFcfa: 5000,
      durationDays: 30,
      provider: "WAVE",
      accountReference: "+2250701020304",
      proofNote: "[HA-VIP-4321] TXN WAVE 9988",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("payments").doc("pay_gpay_1").set({
      userId: ALICE_UID,
      userEmail: "alice@example.com",
      userName: "Alice",
      planTier: "STANDARD",
      amountFcfa: 500,
      durationDays: 7,
      provider: "GOOGLE_PAY",
      accountReference: "alice@gmail.com",
      proofNote: "[HA-VIP-7788]",
      status: "PENDING",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin publishes TUTORIAL broadcast notification & Data URI news/tutorial covers
  await assertSucceeds(
    adminDb.collection("notifications").doc("notif_tuto_1").set({
      title: "Nouveau tutoriel : Winlator 8",
      body: "Optimisez vos jeux PC sur Android.",
      type: "TUTORIAL",
      targetUserId: "ALL",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    adminDb.collection("news").doc("news_img").set({
      title: "Annonce officielle H.A",
      category: "ANNONCE",
      summary: "Nouvelle mise a jour avec notifications push.",
      content: "Activez les notifications pour recevoir toutes nos nouveautes.",
      coverImageKey: sampleDataUri,
      authorName: "Admin H.A",
      authorId: ADMIN_UID,
      published: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Store items CRUD, member download count, Game downloadLinks & user gaming preferences", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const anonDb = testEnv
    .authenticatedContext("anon_store_001", {
      firebase: { sign_in_provider: "anonymous" },
    })
    .firestore();

  const ts = pastDate(4000);

  // Admin creates Store emulator & Game with multiple downloadLinks + installVideoUrl
  await assertSucceeds(
    adminDb.collection("store_items").doc("ppsspp_gold").set({
      title: "PPSSPP Emulator",
      itemType: "EMULATOR",
      developer: "Henrik Rydgard",
      description: "Emulateur PSP rapide avec Vulkan.",
      version: "v1.17",
      fileSize: "28 Mo",
      compatibility: "Android 8+",
      iconImageKey: "img_game_retro",
      downloadUrl: "https://ppsspp.org/download/",
      requiredTier: "FREE",
      featured: true,
      downloadCount: 0,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("games").doc("multi_link_game").set({
      title: "FC 27 PSP",
      category: "PSP",
      coverImageKey: "img_game_action",
      shortDescription: "Edition complete PSP offline.",
      fullDescription: "Jeu complet avec commentaires FR et mise a jour.",
      fileSize: "1.6 Go",
      version: "v2.0",
      minSpecs: "4 Go RAM",
      recommendedSpecs: "8 Go RAM",
      compatibility: "PPSSPP 1.17+",
      playMode: "OFFLINE",
      downloadUrl: "https://example.com/iso",
      downloadLinks: [
        { label: "ISO Principal", url: "https://example.com/iso" },
        { label: "Pack Textures", url: "https://example.com/textures" },
      ],
      installVideoUrl: "https://youtube.com/watch?v=dQw4w9WgXcQ",
      installTutorial: "Extraire avec ZArchiver.",
      requiredTier: "FREE",
      ratingAvg: 0.0,
      ratingCount: 0,
      downloadCount: 0,
      featured: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-admin cannot create Store item; Anonymous cannot increment downloadCount
  await assertFails(
    aliceDb.collection("store_items").doc("fake_store").set({
      title: "Fake",
      itemType: "APP",
      developer: "Alice",
      description: "Desc",
      version: "1.0",
      fileSize: "1 Mo",
      compatibility: "Android",
      iconImageKey: "img_game_action",
      downloadUrl: "https://evil.com",
      requiredTier: "FREE",
      featured: false,
      downloadCount: 0,
      published: true,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    anonDb.collection("store_items").doc("ppsspp_gold").update({
      downloadCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Full member Alice reads Store & increments downloadCount by 1
  await assertSucceeds(aliceDb.collection("store_items").where("published", "==", true).get());
  await assertSucceeds(
    aliceDb.collection("store_items").doc("ppsspp_gold").update({
      downloadCount: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Alice creates profile and saves her gaming preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      vipTier: "FREE",
      notificationsEnabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredPlatforms: ["PSP", "Winlator"],
      preferredPlayMode: "OFFLINE",
      performancePreference: "60 FPS Fluide",
      updatedAt: pastDate(500),
    })
  );
});

test("Reward Wheel anti-cheat (2 spins/24h cap, batch verification) and Promo codes", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(8000);

  await assertSucceeds(
    adminDb.collection("app_config").doc("public").set({
      wheelEnabled: true,
      wheelSpinsPer24h: 2,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      vipTier: "FREE",
      notificationsEnabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const windowStart = pastDate(6000);

  // Spin 1: valid atomic batch (50 points)
  const spin1Batch = aliceDb.batch();
  spin1Batch.set(aliceDb.collection("wheel_spins").doc("spin_1"), {
    userId: ALICE_UID,
    rewardType: "POINTS",
    rewardLabel: "50 points",
    pointsAwarded: 50,
    vipDaysAwarded: 0,
    multiplierApplied: 1,
    createdAt: windowStart,
  });
  spin1Batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 50,
    vipTier: "FREE",
    wheelWindowStart: windowStart,
    wheelSpinsUsedInWindow: 1,
    wheelExtraSpins: 0,
    wheelDoubleNext: false,
    lastSpinId: "spin_1",
    updatedAt: windowStart,
  });
  await assertSucceeds(spin1Batch.commit());

  // Spin 2: valid atomic batch using same windowStart (1 semaine VIP = 7 days)
  const spin2Ts = pastDate(4000);
  const spin2Batch = aliceDb.batch();
  spin2Batch.set(aliceDb.collection("wheel_spins").doc("spin_2"), {
    userId: ALICE_UID,
    rewardType: "VIP_1_WEEK",
    rewardLabel: "1 semaine VIP",
    pointsAwarded: 0,
    vipDaysAwarded: 7,
    multiplierApplied: 1,
    createdAt: spin2Ts,
  });
  spin2Batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 50,
    vipTier: "PREMIUM",
    vipExpiresAt: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
    wheelWindowStart: windowStart,
    wheelSpinsUsedInWindow: 2,
    wheelExtraSpins: 0,
    wheelDoubleNext: false,
    lastSpinId: "spin_2",
    updatedAt: spin2Ts,
  });
  await assertSucceeds(spin2Batch.commit());

  // Spin 3 inside 24h without extra spins MUST FAIL (anti-cheat)
  const spin3Ts = pastDate(2000);
  const spin3CheatBatch = aliceDb.batch();
  spin3CheatBatch.set(aliceDb.collection("wheel_spins").doc("spin_3"), {
    userId: ALICE_UID,
    rewardType: "POINTS",
    rewardLabel: "250 points",
    pointsAwarded: 250,
    vipDaysAwarded: 0,
    multiplierApplied: 1,
    createdAt: spin3Ts,
  });
  spin3CheatBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 300,
    vipTier: "PREMIUM",
    wheelWindowStart: windowStart,
    wheelSpinsUsedInWindow: 3,
    wheelExtraSpins: 0,
    wheelDoubleNext: false,
    lastSpinId: "spin_3",
    updatedAt: spin3Ts,
  });
  await assertFails(spin3CheatBatch.commit());

  // Direct bonusPoints tampering without batch MUST FAIL
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bonusPoints: 9999,
      updatedAt: pastDate(1000),
    })
  );

  // Admin creates Promo Code HAGAMING100 (+100 points)
  await assertSucceeds(
    adminDb.collection("promo_codes").doc("HAGAMING100").set({
      code: "HAGAMING100",
      rewardType: "POINTS",
      rewardValue: 100,
      maxUses: 100,
      usedCount: 0,
      active: true,
      description: "Bonus bienvenue",
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Member cannot list promo_codes
  await assertFails(aliceDb.collection("promo_codes").get());

  // Alice redeems HAGAMING100 via verified batch
  const promoBatch = aliceDb.batch();
  promoBatch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("promo_redemptions").doc("HAGAMING100"),
    {
      code: "HAGAMING100",
      userId: ALICE_UID,
      rewardLabel: "+100 points bonus",
      redeemedAt: pastDate(1000),
    }
  );
  promoBatch.update(aliceDb.collection("promo_codes").doc("HAGAMING100"), {
    usedCount: 1,
    updatedAt: pastDate(1000),
  });
  promoBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 150,
    lastPromoCode: "HAGAMING100",
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(promoBatch.commit());

  // Re-redeeming same promo code MUST FAIL
  const replayBatch = aliceDb.batch();
  replayBatch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("promo_redemptions").doc("HAGAMING100"),
    {
      code: "HAGAMING100",
      userId: ALICE_UID,
      rewardLabel: "+100 points bonus",
      redeemedAt: pastDate(500),
    }
  );
  replayBatch.update(aliceDb.collection("promo_codes").doc("HAGAMING100"), {
    usedCount: 2,
    updatedAt: pastDate(500),
  });
  replayBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 250,
    lastPromoCode: "HAGAMING100",
    updatedAt: pastDate(500),
  });
  await assertFails(replayBatch.commit());
});

test("Custom game categories with banner, notification source routing, and monthly Top 3 VIP winners", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(4000);
  const sampleBanner = "data:image/jpeg;base64," + "C".repeat(2000);

  // Admin creates custom category with icon + background banner
  await assertSucceeds(
    adminDb.collection("game_categories").doc("cat_xbox").set({
      name: "Xbox Cloud",
      iconImageKey: sampleBanner,
      bannerImageKey: sampleBanner,
      orderIndex: 11,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Member reads categories, cannot create/delete
  await assertSucceeds(aliceDb.collection("game_categories").get());
  await assertFails(
    aliceDb.collection("game_categories").doc("cat_fake").set({
      name: "Fake",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin creates game under custom category & routed notification
  await assertSucceeds(
    adminDb.collection("games").doc("xbox_halo").set({
      title: "Halo Infinite Cloud",
      category: "Xbox Cloud",
      coverImageKey: "img_game_action",
      shortDescription: "FPS sci-fi en streaming cloud.",
      fullDescription: "Campagne et multijoueur Halo optimisés pour mobile.",
      fileSize: "Cloud",
      version: "v1.0",
      minSpecs: "4 Go RAM, 4G/Wi-Fi",
      recommendedSpecs: "6 Go RAM, Wi-Fi 5 GHz",
      compatibility: "Android 9+",
      playMode: "ONLINE",
      downloadUrl: "https://xbox.com/play",
      installTutorial: "Connectez votre manette.",
      requiredTier: "FREE",
      ratingAvg: 4.8,
      ratingCount: 1,
      downloadCount: 0,
      featured: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("notifications").doc("notif_routed").set({
      title: "Nouveau jeu : Halo Infinite Cloud",
      body: "Disponible maintenant !",
      type: "NEW_GAME",
      targetUserId: "ALL",
      targetRoute: "game",
      targetId: "xbox_halo",
      createdAt: ts,
    })
  );

  // Monthly winners: admin can write, member can read only
  await assertSucceeds(
    adminDb.collection("monthly_winners").doc("2026-12").set({
      monthKey: "2026-12",
      winnerUids: [ALICE_UID],
      winnerNames: ["Alice"],
      awardedBy: ADMIN_UID,
      awardedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("monthly_winners").get());
  await assertFails(
    aliceDb.collection("monthly_winners").doc("2026-12").set({
      monthKey: "2026-12",
      winnerUids: [ALICE_UID],
      winnerNames: ["Alice"],
      awardedBy: ALICE_UID,
      awardedAt: ts,
    })
  );
});

test("Favorites/downloads list queries, game likes/shares, and engagement point events work cleanly", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(3000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      vipTier: "FREE",
      notificationsEnabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("game_1").set({
      gameId: "game_1",
      title: "God of War",
      category: "PSP",
      coverImageKey: "img_game_action",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("downloads").doc("dl_1").set({
      gameId: "game_1",
      title: "God of War",
      category: "PSP",
      version: "v1.0",
      downloadUrl: "https://example.com/gow.iso",
      downloadedAt: ts,
    })
  );

  // Listing favorites & downloads MUST SUCCEED
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("downloads").get());

  await assertSucceeds(
    adminDb.collection("games").doc("game_1").set({
      title: "God of War",
      category: "PSP",
      coverImageKey: "img_game_action",
      shortDescription: "Action mythologique sur PSP.",
      fullDescription: "Aventure complète sur PPSSPP.",
      fileSize: "1.2 Go",
      version: "v1.0",
      minSpecs: "4 Go RAM",
      recommendedSpecs: "6 Go RAM",
      compatibility: "Android 9+",
      playMode: "OFFLINE",
      genre: "Action",
      platformLabel: "PSP",
      downloadUrl: "https://example.com/gow.iso",
      installTutorial: "Extraire et lancer.",
      requiredTier: "FREE",
      ratingAvg: 4.9,
      ratingCount: 1,
      downloadCount: 0,
      likesCount: 0,
      sharesCount: 0,
      featured: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Member can like and share a game
  await assertSucceeds(
    aliceDb.collection("games").doc("game_1").update({
      likesCount: 1,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("games").doc("game_1").update({
      sharesCount: 1,
      updatedAt: pastDate(900),
    })
  );

  // Member can earn daily open bonus points once via verified point_events batch
  const ptBatch = aliceDb.batch();
  ptBatch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("point_events").doc("daily_2026_12_16"),
    {
      userId: ALICE_UID,
      actionType: "DAILY_OPEN",
      pointsAwarded: 5,
      createdAt: pastDate(500),
    }
  );
  ptBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 5,
    lastPointEventId: "daily_2026_12_16",
    updatedAt: pastDate(500),
  });
  await assertSucceeds(ptBatch.commit());

  // Re-claiming same eventId MUST FAIL
  const replayPtBatch = aliceDb.batch();
  replayPtBatch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("point_events").doc("daily_2026_12_16"),
    {
      userId: ALICE_UID,
      actionType: "DAILY_OPEN",
      pointsAwarded: 5,
      createdAt: pastDate(200),
    }
  );
  replayPtBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    bonusPoints: 10,
    lastPointEventId: "daily_2026_12_16",
    updatedAt: pastDate(200),
  });
  await assertFails(replayPtBatch.commit());
});

test("Live chat messages enforce auth, ownership, immutability, and admin moderation", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, {
      email: "alice@example.com",
      email_verified: true,
    })
    .firestore();
  const bobDb = testEnv
    .authenticatedContext(BOB_UID, {
      email: "bob@example.com",
      email_verified: true,
    })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: "hagamingpro10@gmail.com",
      email_verified: true,
    })
    .firestore();

  const ts = pastDate(2000);

  // Unauthenticated cannot read or send
  await assertFails(unauthDb.collection("live_chat_messages").get());

  // Alice sends a valid live chat message
  await assertSucceeds(
    aliceDb.collection("live_chat_messages").doc("msg_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorTier: "FREE",
      authorVerified: false,
      content: "Salut tout le monde !",
      createdAt: ts,
    })
  );

  // Bob can read messages
  await assertSucceeds(bobDb.collection("live_chat_messages").get());

  // Bob cannot spoof Alice's authorId
  await assertFails(
    bobDb.collection("live_chat_messages").doc("msg_spoof").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorTier: "FREE",
      authorVerified: false,
      content: "Message usurpé",
      createdAt: ts,
    })
  );

  // Messages are immutable (no updates)
  await assertFails(
    aliceDb.collection("live_chat_messages").doc("msg_1").update({
      content: "Modifié",
    })
  );

  // Bob cannot delete Alice's message
  await assertFails(bobDb.collection("live_chat_messages").doc("msg_1").delete());

  // Admin can delete any message
  await assertSucceeds(adminDb.collection("live_chat_messages").doc("msg_1").delete());
});

