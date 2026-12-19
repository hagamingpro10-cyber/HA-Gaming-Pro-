package com.example.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

internal typealias LangMap = Map<AppLanguage, String>

internal fun langEntry(
    en: String,
    es: String = en,
    pt: String = en,
    ar: String = en,
    de: String = en,
    zh: String = en,
    ru: String = en,
    ja: String = en,
    it: String = en,
    ha: String = en,
    hi: String = en,
    tr: String = en,
    id: String = en,
    ko: String = en
): LangMap = mapOf(
    AppLanguage.EN to en,
    AppLanguage.ES to es,
    AppLanguage.PT to pt,
    AppLanguage.AR to ar,
    AppLanguage.DE to de,
    AppLanguage.ZH to zh,
    AppLanguage.RU to ru,
    AppLanguage.JA to ja,
    AppLanguage.IT to it,
    AppLanguage.HA to ha,
    AppLanguage.HI to hi,
    AppLanguage.TR to tr,
    AppLanguage.ID to id,
    AppLanguage.KO to ko
)

private val UI_TRANSLATIONS_PRIMARY: Map<String, LangMap> = mapOf(
    // Auth & Credentials
    "Bienvenue sur HA Gaming Pro" to langEntry(
        en = "Welcome to HA Gaming Pro",
        es = "Bienvenido a HA Gaming Pro",
        pt = "Bem-vindo ao HA Gaming Pro",
        ar = "مرحباً بك في HA Gaming Pro",
        de = "Willkommen bei HA Gaming Pro",
        zh = "欢迎来到 HA Gaming Pro",
        ru = "Добро пожаловать в HA Gaming Pro",
        ja = "HA Gaming Pro へようこそ",
        it = "Benvenuto su HA Gaming Pro",
        ha = "Barka da zuwa HA Gaming Pro",
        hi = "HA Gaming Pro में आपका स्वागत है",
        tr = "HA Gaming Pro'ya Hoş Geldiniz",
        id = "Selamat datang di HA Gaming Pro",
        ko = "HA Gaming Pro에 오신 것을 환영합니다"
    ),
    "Choisissez votre méthode de connexion préférée pour synchroniser vos favoris, points VIP et alertes." to langEntry(
        en = "Choose your preferred sign-in method to sync your favorites, VIP points, and alerts.",
        es = "Elige tu método de inicio de sesión preferido para sincronizar favoritos, puntos VIP y alertas.",
        pt = "Escolha seu método de login preferido para sincronizar favoritos, pontos VIP e alertas.",
        ar = "اختر طريقة تسجيل الدخول المفضلة لديك لمزامنة المفضلة ونقاط VIP والتنبيهات.",
        de = "Wähle deine bevorzugte Anmeldemethode, um Favoriten, VIP-Punkte und Hinweise zu synchronisieren.",
        zh = "选择您喜欢的登录方式以同步收藏、VIP 积分和通知。",
        ru = "Выберите удобный способ входа для синхронизации избранного, VIP-очков и уведомлений.",
        ja = "お気に入り・VIPポイント・通知を同期するためのログイン方法を選択してください。",
        it = "Scegli il tuo metodo di accesso preferito per sincronizzare preferiti, punti VIP e avvisi.",
        ha = "Zaɓi hanyar shiga da kuka fi so don daidaita abubuwan da kuka fi so, maki VIP da sanarwa.",
        hi = "अपने पसंदीदा, VIP अंक और अलर्ट सिंक करने के लिए साइन-इन तरीका चुनें।",
        tr = "Favorilerinizi, VIP puanlarınızı ve bildirimlerinizi senkronize etmek için giriş yöntemini seçin.",
        id = "Pilih metode masuk favorit Anda untuk menyinkronkan favorit, poin VIP, dan notifikasi.",
        ko = "즐겨찾기, VIP 포인트 및 알림을 동기화할 로그인 방법을 선택하세요."
    ),
    "Se connecter" to langEntry(
        en = "Sign in", es = "Iniciar sesión", pt = "Entrar", ar = "تسجيل الدخول",
        de = "Anmelden", zh = "登录", ru = "Войти", ja = "ログイン",
        it = "Accedi", ha = "Shiga", hi = "साइन इन", tr = "Giriş yap", id = "Masuk", ko = "로그인"
    ),
    "Créer un compte" to langEntry(
        en = "Create account", es = "Crear cuenta", pt = "Criar conta", ar = "إنشاء حساب",
        de = "Konto erstellen", zh = "创建账号", ru = "Создать аккаунт", ja = "アカウント作成",
        it = "Crea account", ha = "Ƙirƙiri asusu", hi = "खाता बनाएं", tr = "Hesap oluştur", id = "Buat akun", ko = "계정 만들기"
    ),
    "Continuer avec E-mail" to langEntry(
        en = "Continue with Email", es = "Continuar con Correo", pt = "Continuar com E-mail", ar = "المتابعة بالبريد الإلكتروني",
        de = "Mit E-Mail fortfahren", zh = "使用邮箱继续", ru = "Продолжить с Email", ja = "メールで続ける",
        it = "Continua con Email", ha = "Ci gaba da Imel", hi = "ईमेल से जारी रखें", tr = "E-posta ile devam et", id = "Lanjutkan dengan Email", ko = "이메일로 계속"
    ),
    "Continuer avec Google" to langEntry(
        en = "Continue with Google", es = "Continuar con Google", pt = "Continuar com Google", ar = "المتابعة عبر Google",
        de = "Mit Google fortfahren", zh = "使用 Google 继续", ru = "Продолжить через Google", ja = "Google で続ける",
        it = "Continua con Google", ha = "Ci gaba da Google", hi = "Google से जारी रखें", tr = "Google ile devam et", id = "Lanjutkan dengan Google", ko = "Google로 계속"
    ),
    "Continuer avec Facebook" to langEntry(
        en = "Continue with Facebook", es = "Continuar con Facebook", pt = "Continuar com Facebook", ar = "المتابعة عبر Facebook",
        de = "Mit Facebook fortfahren", zh = "使用 Facebook 继续", ru = "Продолжить через Facebook", ja = "Facebook で続ける",
        it = "Continua con Facebook", ha = "Ci gaba da Facebook", hi = "Facebook से जारी रखें", tr = "Facebook ile devam et", id = "Lanjutkan dengan Facebook", ko = "Facebook으로 계속"
    ),
    "Continuer avec GitHub" to langEntry(
        en = "Continue with GitHub", es = "Continuar con GitHub", pt = "Continuar com GitHub", ar = "المتابعة عبر GitHub",
        de = "Mit GitHub fortfahren", zh = "使用 GitHub 继续", ru = "Продолжить через GitHub", ja = "GitHub で続ける",
        it = "Continua con GitHub", ha = "Ci gaba da GitHub", hi = "GitHub से जारी रखें", tr = "GitHub ile devam et", id = "Lanjutkan dengan GitHub", ko = "GitHub로 계속"
    ),
    "Autres méthodes" to langEntry(
        en = "Other methods", es = "Otros métodos", pt = "Outros métodos", ar = "طرق أخرى",
        de = "Weitere Methoden", zh = "其他方式", ru = "Другие способы", ja = "その他の方法",
        it = "Altri metodi", ha = "Sauran hanyoyi", hi = "अन्य तरीके", tr = "Diğer yöntemler", id = "Metode lainnya", ko = "다른 방법"
    ),
    "Connexion en cours..." to langEntry(
        en = "Signing in...", es = "Iniciando sesión...", pt = "Entrando...", ar = "جارٍ تسجيل الدخول...",
        de = "Anmeldung läuft...", zh = "正在登录...", ru = "Вход...", ja = "ログイン中...",
        it = "Accesso in corso...", ha = "Ana shiga...", hi = "साइन इन हो रहा है...", tr = "Giriş yapılıyor...", id = "Sedang masuk...", ko = "로그인 중..."
    ),
    "Plus tard — Explorer sans compte" to langEntry(
        en = "Later — Explore without account", es = "Más tarde — Explorar sin cuenta", pt = "Depois — Explorar sem conta", ar = "لاحقاً — التصفح بدون حساب",
        de = "Später — Ohne Konto erkunden", zh = "稍后 — 游客模式浏览", ru = "Позже — Без аккаунта", ja = "あとで — アカウントなしで探索",
        it = "Più tardi — Esplora senza account", ha = "Daga baya — Bincika ba tare da asusu ba", hi = "बाद में — बिना खाते के देखें", tr = "Sonra — Hesapsız keşfet", id = "Nanti — Jelajahi tanpa akun", ko = "나중에 — 계정 없이 둘러보기"
    ),
    "Mode invité (Anonyme) : tu peux explorer le catalogue en direct, mais le téléchargement et les fonctions communautaires demandent un compte." to langEntry(
        en = "Guest Mode: you can browse the live catalog, while downloads and community features require an account.",
        es = "Modo invitado: puedes explorar el catálogo en vivo, pero las descargas y la comunidad requieren una cuenta.",
        pt = "Modo visitante: você pode explorar o catálogo, mas downloads e funções da comunidade exigem uma conta.",
        ar = "وضع الضيف: يمكنك تصفح الكتالوج، لكن التنزيل وميزات المجتمع تتطلب حساباً.",
        de = "Gastmodus: Du kannst den Katalog durchstöbern, aber Downloads und Community-Funktionen erfordern ein Konto.",
        zh = "游客模式：您可以浏览实时目录，但下载和社区功能需要登录账号。",
        ru = "Гостевой режим: вы можете просматривать каталог, но загрузки и форум требуют аккаунт.",
        ja = "ゲストモード：カタログの閲覧は可能ですが、ダウンロードとコミュニティ機能にはアカウントが必要です。",
        it = "Modalità ospite: puoi esplorare il catalogo, ma download e community richiedono un account.",
        ha = "Yanayin baƙo: zaka iya duba kundin wasanni, amma saukewa da dandali suna buƙatar asusu.",
        hi = "अतिथि मोड: आप कैटलॉग देख सकते हैं, लेकिन डाउनलोड और फ़ोरम के लिए खाता आवश्यक है।",
        tr = "Misafir Modu: kataloğu gezebilirsiniz ancak indirmeler ve topluluk için hesap gerekir.",
        id = "Mode Tamu: Anda dapat menjelajahi katalog, namun unduhan dan komunitas memerlukan akun.",
        ko = "게스트 모드: 카탈로그를 탐색할 수 있지만 다운로드 및 커뮤니티 기능은 계정이 필요합니다."
    ),
    "Connexion" to langEntry(
        en = "Sign In", es = "Iniciar sesión", pt = "Entrar", ar = "تسجيل الدخول",
        de = "Anmeldung", zh = "登录", ru = "Вход", ja = "ログイン",
        it = "Accesso", ha = "Shiga", hi = "लॉगिन", tr = "Giriş", id = "Masuk", ko = "로그인"
    ),
    "Lier une adresse e-mail" to langEntry(
        en = "Link an email address", es = "Vincular correo", pt = "Vincular e-mail", ar = "ربط بريد إلكتروني",
        de = "E-Mail-Adresse verknüpfen", zh = "绑定邮箱", ru = "Привязать email", ja = "メールアドレスを連携",
        it = "Collega email", ha = "Haɗa imel", hi = "ईमेल लिंक करें", tr = "E-posta bağla", id = "Tautkan email", ko = "이메일 연결"
    ),
    "Pseudo joueur" to langEntry(
        en = "Gamer nickname", es = "Apodo de jugador", pt = "Apelido de jogador", ar = "اسم اللاعب",
        de = "Spielername", zh = "玩家昵称", ru = "Никнейм", ja = "プレイヤー名",
        it = "Nome giocatore", ha = "Sunan ɗan wasa", hi = "खिलाड़ी का नाम", tr = "Oyuncu adı", id = "Nama panggilan", ko = "플레이어 닉네임"
    ),
    "Adresse e-mail" to langEntry(
        en = "Email address", es = "Correo electrónico", pt = "Endereço de e-mail", ar = "البريد الإلكتروني",
        de = "E-Mail-Adresse", zh = "电子邮箱", ru = "Email", ja = "メールアドレス",
        it = "Indirizzo email", ha = "Adireshin imel", hi = "ईमेल पता", tr = "E-posta adresi", id = "Alamat email", ko = "이메일 주소"
    ),
    "Mot de passe (min 6 car.)" to langEntry(
        en = "Password (min 6 chars)", es = "Contraseña (mín. 6 car.)", pt = "Senha (mín. 6 car.)", ar = "كلمة المرور (6 أحرف على الأقل)",
        de = "Passwort (mind. 6 Zeichen)", zh = "密码（至少6位）", ru = "Пароль (мин. 6 симв.)", ja = "パスワード（6文字以上）",
        it = "Password (min 6 car.)", ha = "Kalmar sirri (akalla haruffa 6)", hi = "पासवर्ड (न्यूनतम 6 अक्षर)", tr = "Şifre (en az 6 karakter)", id = "Kata sandi (min 6 karakter)", ko = "비밀번호 (최소 6자)"
    ),
    "Mot de passe oublié ?" to langEntry(
        en = "Forgot password?", es = "¿Olvidaste tu contraseña?", pt = "Esqueceu a senha?", ar = "هل نسيت كلمة المرور؟",
        de = "Passwort vergessen?", zh = "忘记密码？", ru = "Забыли пароль?", ja = "パスワードをお忘れですか？",
        it = "Password dimenticata?", ha = "An manta kalmar sirri?", hi = "पासवर्ड भूल गए?", tr = "Şifremi unuttum?", id = "Lupa kata sandi?", ko = "비밀번호를 잊으셨나요?"
    ),
    "Déjà un compte ?" to langEntry(
        en = "Already have an account?", es = "¿Ya tienes cuenta?", pt = "Já tem conta?", ar = "لديك حساب بالفعل؟",
        de = "Schon ein Konto?", zh = "已有账号？", ru = "Уже есть аккаунт?", ja = "アカウントをお持ちですか？",
        it = "Hai già un account?", ha = "Kuna da asusu?", hi = "पहले से खाता है?", tr = "Zaten hesabın var mı?", id = "Sudah punya akun?", ko = "계정이 있으신가요?"
    ),
    "Lier l'e-mail" to langEntry(
        en = "Link email", es = "Vincular correo", pt = "Vincular e-mail", ar = "ربط البريد",
        de = "E-Mail verknüpfen", zh = "绑定邮箱", ru = "Привязать email", ja = "メールを連携",
        it = "Collega email", ha = "Haɗa imel", hi = "ईमेल लिंक करें", tr = "E-posta bağla", id = "Tautkan email", ko = "이메일 연결"
    ),
    "Créer le compte" to langEntry(
        en = "Create account", es = "Crear cuenta", pt = "Criar conta", ar = "إنشاء الحساب",
        de = "Konto erstellen", zh = "创建账号", ru = "Создать", ja = "作成",
        it = "Crea account", ha = "Ƙirƙiri asusu", hi = "खाता बनाएं", tr = "Hesap oluştur", id = "Buat akun", ko = "계정 생성"
    ),
    "Annuler" to langEntry(
        en = "Cancel", es = "Cancelar", pt = "Cancelar", ar = "إلغاء",
        de = "Abbrechen", zh = "取消", ru = "Отмена", ja = "キャンセル",
        it = "Annulla", ha = "Soke", hi = "रद्द करें", tr = "İptal", id = "Batal", ko = "취소"
    ),
    "Fermer" to langEntry(
        en = "Close", es = "Cerrar", pt = "Fechar", ar = "إغلاق",
        de = "Schließen", zh = "关闭", ru = "Закрыть", ja = "閉じる",
        it = "Chiudi", ha = "Rufe", hi = "बंद करें", tr = "Kapat", id = "Tutup", ko = "닫기"
    ),
    "Envoyer" to langEntry(
        en = "Send", es = "Enviar", pt = "Enviar", ar = "إرسال",
        de = "Senden", zh = "发送", ru = "Отправить", ja = "送信",
        it = "Invia", ha = "Aika", hi = "भेजें", tr = "Gönder", id = "Kirim", ko = "전송"
    ),
    "Enregistrer" to langEntry(
        en = "Save", es = "Guardar", pt = "Salvar", ar = "حفظ",
        de = "Speichern", zh = "保存", ru = "Сохранить", ja = "保存",
        it = "Salva", ha = "Ajiye", hi = "सहेजें", tr = "Kaydet", id = "Simpan", ko = "저장"
    ),
    "Valider" to langEntry(
        en = "Confirm", es = "Validar", pt = "Validar", ar = "تأكيد",
        de = "Bestätigen", zh = "确认", ru = "Подтвердить", ja = "確認",
        it = "Conferma", ha = "Tabbatar", hi = "पुष्टि करें", tr = "Onayla", id = "Konfirmasi", ko = "확인"
    ),
    "Application" to langEntry(
        en = "Application", es = "Aplicación", pt = "Aplicativo", ar = "التطبيق",
        de = "Anwendung", zh = "应用名称", ru = "Приложение", ja = "アプリ",
        it = "Applicazione", ha = "Manhaja", hi = "ऐप", tr = "Uygulama", id = "Aplikasi", ko = "앱"
    ),
    "Version" to langEntry(
        en = "Version", es = "Versión", pt = "Versão", ar = "الإصدار",
        de = "Version", zh = "版本", ru = "Версия", ja = "バージョン",
        it = "Versione", ha = "Sigar", hi = "संस्करण", tr = "Sürüm", id = "Versi", ko = "버전"
    ),
    "Langue sélectionnée" to langEntry(
        en = "Selected language", es = "Idioma seleccionado", pt = "Idioma selecionado", ar = "اللغة المختارة",
        de = "Ausgewählte Sprache", zh = "当前语言", ru = "Выбранный язык", ja = "選択中の言語",
        it = "Lingua selezionata", ha = "Harshen da aka zaɓa", hi = "चयनित भाषा", tr = "Seçili dil", id = "Bahasa terpilih", ko = "선택된 언어"
    ),

    // Settings Rows & Identity
    "Informations personnelles" to langEntry(
        en = "Personal information", es = "Información personal", pt = "Informações pessoais", ar = "المعلومات الشخصية",
        de = "Persönliche Daten", zh = "个人信息", ru = "Личная информация", ja = "個人情報",
        it = "Informazioni personali", ha = "Bayanin sirri", hi = "व्यक्तिगत जानकारी", tr = "Kişisel bilgiler", id = "Informasi pribadi", ko = "개인 정보"
    ),
    "Sécurité et mot de passe" to langEntry(
        en = "Security & password", es = "Seguridad y contraseña", pt = "Segurança e senha", ar = "الأمان وكلمة المرور",
        de = "Sicherheit & Passwort", zh = "安全与密码", ru = "Безопасность и пароль", ja = "セキュリティとパスワード",
        it = "Sicurezza e password", ha = "Tsaro da kalmar sirri", hi = "सुरक्षा और पासवर्ड", tr = "Güvenlik ve şifre", id = "Keamanan & kata sandi", ko = "보안 및 비밀번호"
    ),
    "Classement" to langEntry(
        en = "Leaderboard", es = "Clasificación", pt = "Ranking", ar = "لوحة الصدارة",
        de = "Rangliste", zh = "排行榜", ru = "Рейтинг", ja = "ランキング",
        it = "Classifica", ha = "Jerin ƙwararru", hi = "लीडरबोर्ड", tr = "Liderlik tablosu", id = "Peringkat", ko = "리더보드"
    ),
    "Mon abonnement" to langEntry(
        en = "My subscription", es = "Mi suscripción", pt = "Minha assinatura", ar = "اشتراكي",
        de = "Mein Abo", zh = "我的订阅", ru = "Моя подписка", ja = "サブスクリプション",
        it = "Il mio abbonamento", ha = "Biya na VIP", hi = "मेरी सदस्यता", tr = "Aboneliğim", id = "Langganan saya", ko = "내 구독"
    ),
    "Téléchargements" to langEntry(
        en = "Downloads", es = "Descargas", pt = "Downloads", ar = "التنزيلات",
        de = "Downloads", zh = "下载记录", ru = "Загрузки", ja = "ダウンロード",
        it = "Download", ha = "Abubuwan da aka sauke", hi = "डाउनलोड", tr = "İndirmeler", id = "Unduhan", ko = "다운로드"
    ),
    "Store" to langEntry(
        en = "Store", es = "Tienda", pt = "Loja", ar = "المتجر",
        de = "Store", zh = "应用商店", ru = "Магазин", ja = "ストア",
        it = "Store", ha = "Shago", hi = "स्टोर", tr = "Mağaza", id = "Toko", ko = "스토어"
    ),
    "Roue des Récompenses" to langEntry(
        en = "Reward Wheel", es = "Ruleta de Premios", pt = "Roleta de Prêmios", ar = "عجلة المكافآت",
        de = "Glücksrad", zh = "幸运转盘", ru = "Колесо призов", ja = "報酬ルーレット",
        it = "Ruota dei Premi", ha = "Keken Kyaututtuka", hi = "इनाम चक्र", tr = "Ödül Çarkı", id = "Roda Hadiah", ko = "보상 룰렛"
    ),
    "Mini-Jeux & Quiz" to langEntry(
        en = "Mini-Games & Quiz", es = "Minijuegos y Quiz", pt = "Minijogos e Quiz", ar = "ألعاب مصغرة واختبار",
        de = "Minispiele & Quiz", zh = "迷你游戏与问答", ru = "Мини-игры и квиз", ja = "ミニゲーム＆クイズ",
        it = "Minigiochi e Quiz", ha = "Ƙananan Wasanni", hi = "मिनी-गेम्स और क्विज़", tr = "Mini Oyunlar ve Quiz", id = "Mini-Game & Kuis", ko = "미니게임 및 퀴즈"
    ),
    "Apparence et langue" to langEntry(
        en = "Appearance & language", es = "Apariencia e idioma", pt = "Aparência e idioma", ar = "المظهر واللغة",
        de = "Design & Sprache", zh = "外观与语言", ru = "Оформление и язык", ja = "外観と言語",
        it = "Aspetto e lingua", ha = "Kamanni da harshe", hi = "दिखावट और भाषा", tr = "Görünüm ve dil", id = "Tampilan & bahasa", ko = "화면 및 언어"
    ),
    "Contact et assistance" to langEntry(
        en = "Contact & support", es = "Contacto y soporte", pt = "Contato e suporte", ar = "التواصل والدعم",
        de = "Kontakt & Support", zh = "联系与支持", ru = "Контакты и поддержка", ja = "お問い合わせ・サポート",
        it = "Contatti e supporto", ha = "Tuntuba da tallafi", hi = "संपर्क और सहायता", tr = "İletişim ve destek", id = "Kontak & dukungan", ko = "문의 및 지원"
    ),
    "À propos de nous" to langEntry(
        en = "About us", es = "Sobre nosotros", pt = "Sobre nós", ar = "معلومات عنا",
        de = "Über uns", zh = "关于我们", ru = "О нас", ja = "私たちについて",
        it = "Chi siamo", ha = "Game da mu", hi = "हमारे बारे में", tr = "Hakkımızda", id = "Tentang kami", ko = "앱 정보"
    ),
    "Espace Administrateur" to langEntry(
        en = "Admin Dashboard", es = "Panel de Administrador", pt = "Painel do Administrador", ar = "لوحة الإدارة",
        de = "Admin-Bereich", zh = "管理后台", ru = "Панель администратора", ja = "管理ダッシュボード",
        it = "Pannello Admin", ha = "Fannin Admin", hi = "एडमिन डैशबोर्ड", tr = "Yönetici Paneli", id = "Dasbor Admin", ko = "관리자 대시보드"
    ),
    "Lier un compte (Google, Facebook ou E-mail)" to langEntry(
        en = "Link an account (Google, Facebook or Email)", es = "Vincular una cuenta (Google, Facebook o Correo)",
        pt = "Vincular conta (Google, Facebook ou E-mail)", ar = "ربط حساب (Google أو Facebook أو البريد)",
        de = "Konto verknüpfen (Google, Facebook oder E-Mail)", zh = "绑定账号（Google、Facebook 或邮箱）",
        ru = "Привязать аккаунт (Google, Facebook или Email)", ja = "アカウント連携（Google・Facebook・メール）",
        it = "Collega un account (Google, Facebook o Email)", ha = "Haɗa asusu (Google, Facebook ko Imel)",
        hi = "खाता लिंक करें (Google, Facebook या ईमेल)", tr = "Hesap bağla (Google, Facebook veya E-posta)",
        id = "Tautkan akun (Google, Facebook, atau Email)", ko = "계정 연결 (Google, Facebook 또는 이메일)"
    ),
    "Quitter le mode invité / Se connecter" to langEntry(
        en = "Exit guest mode / Sign in", es = "Salir de invitado / Iniciar sesión", pt = "Sair do visitante / Entrar",
        ar = "الخروج من وضع الضيف / تسجيل الدخول", de = "Gastmodus verlassen / Anmelden", zh = "退出游客模式 / 登录",
        ru = "Выйти из гостя / Войти", ja = "ゲスト終了 / ログイン", it = "Esci da ospite / Accedi",
        ha = "Fita daga baƙo / Shiga", hi = "अतिथि मोड छोड़ें / लॉगिन", tr = "Misafirden çık / Giriş yap",
        id = "Keluar mode tamu / Masuk", ko = "게스트 종료 / 로그인"
    ),
    "Invité Anonyme" to langEntry(
        en = "Anonymous Guest", es = "Invitado", pt = "Visitante", ar = "ضيف مجهول",
        de = "Anonymer Gast", zh = "匿名游客", ru = "Гость", ja = "匿名ゲスト",
        it = "Ospite", ha = "Baƙo", hi = "अतिथि", tr = "Misafir", id = "Tamu", ko = "게스트"
    ),
    "Mode invité • Liez un compte pour débloquer tout" to langEntry(
        en = "Guest mode • Link an account to unlock everything", es = "Modo invitado • Vincula una cuenta para desbloquear todo",
        pt = "Modo visitante • Vincule uma conta para desbloquear tudo", ar = "وضع الضيف • اربط حساباً لفتح كل المزايا",
        de = "Gastmodus • Konto verknüpfen für vollen Zugriff", zh = "游客模式 • 绑定账号解锁全部功能",
        ru = "Гостевой режим • Привяжите аккаунт для полного доступа", ja = "ゲストモード • アカウント連携で全機能解放",
        it = "Modalità ospite • Collega un account per sbloccare tutto", ha = "Yanayin baƙo • Haɗa asusu don buɗe komai",
        hi = "अतिथि मोड • सब कुछ अनलॉक करने के लिए खाता लिंक करें", tr = "Misafir modu • Her şeyi açmak için hesap bağlayın",
        id = "Mode tamu • Tautkan akun untuk buka semua", ko = "게스트 모드 • 모든 기능을 열려면 계정을 연결하세요"
    ),
    "Membre HA Gaming Pro" to langEntry(
        en = "HA Gaming Pro Member", es = "Miembro HA Gaming Pro", pt = "Membro HA Gaming Pro", ar = "عضو HA Gaming Pro",
        de = "HA Gaming Pro Mitglied", zh = "HA Gaming Pro 会员", ru = "Участник HA Gaming Pro", ja = "HA Gaming Pro メンバー",
        it = "Membro HA Gaming Pro", ha = "Memban HA Gaming Pro", hi = "HA Gaming Pro सदस्य", tr = "HA Gaming Pro Üyesi",
        id = "Anggota HA Gaming Pro", ko = "HA Gaming Pro 회원"
    ),
    "Anonyme" to langEntry(
        en = "Guest", es = "Invitado", pt = "Visitante", ar = "ضيف", de = "Gast", zh = "游客",
        ru = "Гость", ja = "ゲスト", it = "Ospite", ha = "Baƙo", hi = "अतिथि", tr = "Misafir", id = "Tamu", ko = "게스트"
    ),
    "Pause" to langEntry(
        en = "Paused", es = "Pausa", pt = "Pausado", ar = "متوقف", de = "Pausiert", zh = "暂停",
        ru = "Пауза", ja = "一時停止", it = "In pausa", ha = "An dakata", hi = "रुका", tr = "Duraklatıldı", id = "Jeda", ko = "일시정지"
    )
)

internal fun lookupPrimaryTranslation(frText: String, lang: AppLanguage): String? =
    UI_TRANSLATIONS_PRIMARY[frText]?.get(lang)
        ?: lookupExtraTranslation(frText, lang)

fun lookupStaticTranslation(frText: String, lang: AppLanguage): String? {
    if (lang == AppLanguage.FR) return frText
    return lookupPrimaryTranslation(frText, lang)
}

@Composable
fun tr(frText: String): String {
    val lang = LocalAppLanguage.current
    if (lang == AppLanguage.FR || frText.isBlank()) return frText
    lookupStaticTranslation(frText, lang)?.let { return it }

    // Seamless fallback to Gemini dynamic cache so nothing in the UI stays untranslated
    val cache by AppContentTranslator.cache.collectAsState()
    val trimmed = frText.trim()
    val key = AppContentTranslator.cacheKey(lang, trimmed)
    val cached = cache[key]
    if (!cached.isNullOrBlank()) return cached

    androidx.compose.runtime.LaunchedEffect(lang.code, trimmed) {
        AppContentTranslator.enqueueBatch(listOf(trimmed), lang)
    }
    return lookupStaticTranslation(frText, AppLanguage.EN) ?: frText
}

@Composable
fun trCategoryTitle(rawName: String): String {
    val lang = LocalAppLanguage.current
    val clean = rawName.trim()
    val base = clean
        .removePrefix("Jeux de ")
        .removePrefix("Jeux ")
        .trim()
        .ifBlank { clean }

    if (lang == AppLanguage.FR) {
        return when {
            clean.startsWith("Jeux", ignoreCase = true) -> clean
            clean.equals("Mobile", ignoreCase = true) -> "Jeux Mobile"
            else -> "Jeux de $clean"
        }
    }

    val isMobile = clean.equals("Mobile", ignoreCase = true) || clean.equals("Jeux Mobile", ignoreCase = true)
    return when (lang) {
        AppLanguage.FR -> clean
        AppLanguage.EN -> if (isMobile) "Mobile Games" else "$base Games"
        AppLanguage.ES -> if (isMobile) "Juegos Móvil" else "Juegos de $base"
        AppLanguage.PT -> if (isMobile) "Jogos Mobile" else "Jogos de $base"
        AppLanguage.AR -> if (isMobile) "ألعاب الموبايل" else "ألعاب $base"
        AppLanguage.DE -> if (isMobile) "Mobile-Spiele" else "$base-Spiele"
        AppLanguage.ZH -> if (isMobile) "手机游戏" else "$base 游戏"
        AppLanguage.RU -> if (isMobile) "Мобильные игры" else "Игры $base"
        AppLanguage.JA -> if (isMobile) "モバイルゲーム" else "$base ゲーム"
        AppLanguage.IT -> if (isMobile) "Giochi Mobile" else "Giochi $base"
        AppLanguage.HA -> if (isMobile) "Wasannin Wayar" else "Wasannin $base"
        AppLanguage.HI -> if (isMobile) "मोबाइल गेम्स" else "$base गेम्स"
        AppLanguage.TR -> if (isMobile) "Mobil Oyunlar" else "$base Oyunları"
        AppLanguage.ID -> if (isMobile) "Game Mobile" else "Game $base"
        AppLanguage.KO -> if (isMobile) "모바일 게임" else "$base 게임"
    }
}

@Composable
fun trGameCount(count: Int): String = when (LocalAppLanguage.current) {
    AppLanguage.FR -> if (count <= 1) "$count jeu" else "$count jeux"
    AppLanguage.EN -> if (count <= 1) "$count game" else "$count games"
    AppLanguage.ES -> if (count <= 1) "$count juego" else "$count juegos"
    AppLanguage.PT -> if (count <= 1) "$count jogo" else "$count jogos"
    AppLanguage.AR -> "$count ألعاب"
    AppLanguage.DE -> if (count <= 1) "$count Spiel" else "$count Spiele"
    AppLanguage.ZH -> "$count 款游戏"
    AppLanguage.RU -> "$count игр"
    AppLanguage.JA -> "$count 本"
    AppLanguage.IT -> if (count <= 1) "$count gioco" else "$count giochi"
    AppLanguage.HA -> "$count wasa"
    AppLanguage.HI -> "$count गेम्स"
    AppLanguage.TR -> "$count oyun"
    AppLanguage.ID -> "$count game"
    AppLanguage.KO -> "${count}개 게임"
}

@Composable
fun trGameCountAvailable(count: Int): String = when (LocalAppLanguage.current) {
    AppLanguage.FR -> if (count <= 1) "$count jeu disponible" else "$count jeux disponibles"
    AppLanguage.EN -> if (count <= 1) "$count game available" else "$count games available"
    AppLanguage.ES -> if (count <= 1) "$count juego disponible" else "$count juegos disponibles"
    AppLanguage.PT -> if (count <= 1) "$count jogo disponível" else "$count jogos disponíveis"
    AppLanguage.AR -> "$count ألعاب متاحة"
    AppLanguage.DE -> if (count <= 1) "$count Spiel verfügbar" else "$count Spiele verfügbar"
    AppLanguage.ZH -> "$count 款可用游戏"
    AppLanguage.RU -> "Доступно игр: $count"
    AppLanguage.JA -> "$count 本のゲーム"
    AppLanguage.IT -> if (count <= 1) "$count gioco disponibile" else "$count giochi disponibili"
    AppLanguage.HA -> "Wasanni $count da ake da su"
    AppLanguage.HI -> "$count गेम्स उपलब्ध"
    AppLanguage.TR -> "$count oyun mevcut"
    AppLanguage.ID -> "$count game tersedia"
    AppLanguage.KO -> "${count}개 게임 이용 가능"
}
