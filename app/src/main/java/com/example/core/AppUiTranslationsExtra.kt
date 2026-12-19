package com.example.core

private val UI_TRANSLATIONS_EXTRA: Map<String, LangMap> = mapOf(
    // Home & Discovery
    "Tout voir" to langEntry(
        en = "See all", es = "Ver todo", pt = "Ver tudo", ar = "عرض الكل", de = "Alle ansehen",
        zh = "查看全部", ru = "Все", ja = "すべて見る", it = "Vedi tutto", ha = "Duba duka",
        hi = "सभी देखें", tr = "Tümünü gör", id = "Lihat semua", ko = "모두 보기"
    ),
    "Effacer" to langEntry(
        en = "Clear", es = "Borrar", pt = "Limpar", ar = "مسح", de = "Löschen",
        zh = "清除", ru = "Очистить", ja = "クリア", it = "Cancella", ha = "Share",
        hi = "साफ़ करें", tr = "Temizle", id = "Hapus", ko = "지우기"
    ),
    "Roue Cadeaux" to langEntry(
        en = "Reward Wheel", es = "Ruleta Premios", pt = "Roleta Prêmios", ar = "عجلة الهدايا",
        de = "Glücksrad", zh = "幸运转盘", ru = "Колесо призов", ja = "ギフトルーレット",
        it = "Ruota Premi", ha = "Keken Kyauta", hi = "इनाम चक्र", tr = "Ödül Çarkı", id = "Roda Hadiah", ko = "보상 룰렛"
    ),
    "Store Apps" to langEntry(
        en = "App Store", es = "Tienda Apps", pt = "Loja Apps", ar = "متجر التطبيقات",
        de = "App-Store", zh = "应用商店", ru = "Магазин", ja = "アプリストア",
        it = "Store App", ha = "Shagon Manhaja", hi = "ऐप स्टोर", tr = "Uygulama Mağazası", id = "Toko Aplikasi", ko = "앱 스토어"
    ),
    "Émulateurs" to langEntry(
        en = "Emulators", es = "Emuladores", pt = "Emuladores", ar = "المحاكيّات",
        de = "Emulatoren", zh = "模拟器", ru = "Эмуляторы", ja = "エミュレータ",
        it = "Emulatori", ha = "Manhajojin Emulators", hi = "एमुलेटर", tr = "Emülatörler", id = "Emulator", ko = "에뮬레이터"
    ),
    "Plateformes Android, Consoles & Émulateurs" to langEntry(
        en = "Android, Console & Emulator Platforms", es = "Plataformas Android, Consolas y Emuladores",
        pt = "Plataformas Android, Consoles e Emuladores", ar = "منصات أندرويد والكونسول والمحاكيات",
        de = "Android-, Konsolen- & Emulator-Plattformen", zh = "安卓、主机与模拟器平台",
        ru = "Android, консоли и эмуляторы", ja = "Android・コンソール・エミュレータ",
        it = "Piattaforme Android, Console & Emulatori", ha = "Android, Consoles da Emulators",
        hi = "Android, कंसोल और एमुलेटर प्लेटफ़ॉर्म", tr = "Android, Konsol ve Emülatör Platformları",
        id = "Platform Android, Konsol & Emulator", ko = "Android, 콘솔 및 에뮬레이터 플랫폼"
    ),
    "Top 10 Téléchargements" to langEntry(
        en = "Top 10 Downloads", es = "Top 10 Descargas", pt = "Top 10 Downloads", ar = "أكثر 10 تنزيلات",
        de = "Top 10 Downloads", zh = "下载榜前10", ru = "Топ 10 загрузок", ja = "ダウンロード Top 10",
        it = "Top 10 Download", ha = "Mafi Sauke 10", hi = "टॉप 10 डाउनलोड", tr = "En Çok İndirilen 10",
        id = "Top 10 Unduhan", ko = "다운로드 Top 10"
    ),
    "Les jeux les plus téléchargés de H.A Gaming Pro" to langEntry(
        en = "Most downloaded games on H.A Gaming Pro", es = "Los juegos más descargados de H.A Gaming Pro",
        pt = "Jogos mais baixados do H.A Gaming Pro", ar = "أكثر الألعاب تحميلاً على H.A Gaming Pro",
        de = "Meistgeladene Spiele auf H.A Gaming Pro", zh = "H.A Gaming Pro 最热门下载游戏",
        ru = "Самые скачиваемые игры в H.A Gaming Pro", ja = "H.A Gaming Pro で最もダウンロードされたゲーム",
        it = "I giochi più scaricati su H.A Gaming Pro", ha = "Wasannin da aka fi saukewa a H.A Gaming Pro",
        hi = "H.A Gaming Pro पर सबसे ज़्यादा डाउनलोड किए गए गेम्स", tr = "H.A Gaming Pro'da en çok indirilen oyunlar",
        id = "Game paling banyak diunduh di H.A Gaming Pro", ko = "H.A Gaming Pro 최다 다운로드 게임"
    ),
    "Nouvelles sorties ajoutées au catalogue" to langEntry(
        en = "New releases added to the catalog", es = "Nuevos lanzamientos añadidos", pt = "Novos lançamentos no catálogo",
        ar = "إصدارات جديدة مضافة للكتالوج", de = "Neuerscheinungen im Katalog", zh = "目录最新上架游戏",
        ru = "Новые релизы в каталоге", ja = "カタログの新作ゲーム", it = "Nuove uscite nel catalogo",
        ha = "Sabbin wasannin da aka ƙara", hi = "कैटलॉग में नए जोड़े गए गेम्स", tr = "Kataloğa eklenen yeni oyunlar",
        id = "Rilis baru di katalog", ko = "카탈로그에 추가된 신작"
    ),
    "Sélection favorite des joueurs" to langEntry(
        en = "Players' top picks", es = "Favoritos de los jugadores", pt = "Favoritos dos jogadores",
        ar = "اختيارات اللاعبين المفضلة", de = "Lieblingsspiele der Community", zh = "玩家最爱精选",
        ru = "Выбор игроков", ja = "プレイヤーの人気作", it = "Scelti dai giocatori",
        ha = "Zaɓin 'yan wasa", hi = "खिलाड़ियों की पसंदीदा पसंद", tr = "Oyuncuların favorileri",
        id = "Pilihan favorit pemain", ko = "플레이어 인기 추천"
    ),
    "Derniers correctifs et versions optimisées" to langEntry(
        en = "Latest patches and optimized builds", es = "Últimos parches y versiones optimizadas",
        pt = "Últimos patches e versões otimizadas", ar = "أحدث التحديثات والإصدارات المحسّنة",
        de = "Neueste Patches und optimierte Versionen", zh = "最新补丁与优化版本",
        ru = "Свежие патчи и оптимизации", ja = "最新パッチと最適化ビルド", it = "Ultime patch e versioni ottimizzate",
        ha = "Sabbin gyare-gyare masu kyau", hi = "नवीनतम पैच और ऑप्टिमाइज़्ड वर्ज़न", tr = "Son yamalar ve optimize sürümler",
        id = "Patch terbaru & versi optimal", ko = "최신 패치 및 최적화 버전"
    ),
    "Compatibilité optimale selon votre appareil" to langEntry(
        en = "Best match for your device specs", es = "Compatibilidad óptima para tu dispositivo",
        pt = "Compatibilidade ideal para seu aparelho", ar = "أفضل توافق حسب مواصفات جهازك",
        de = "Optimal kompatibel mit deinem Gerät", zh = "根据您的设备精准匹配",
        ru = "Лучшая совместимость с вашим устройством", ja = "お使いの端末に最適なゲーム",
        it = "Compatibilità ottimale per il tuo dispositivo", ha = "Mafi dacewa da wayarka",
        hi = "आपके डिवाइस के लिए सर्वश्रेष्ठ संगतता", tr = "Cihazınızla en uyumlu oyunlar",
        id = "Kompatibilitas terbaik untuk perangkat Anda", ko = "기기에 최적화된 추천 게임"
    ),
    "Guides vidéo & configurations 60 FPS" to langEntry(
        en = "Video guides & 60 FPS setups", es = "Guías en video y ajustes 60 FPS",
        pt = "Guias em vídeo e ajustes 60 FPS", ar = "شروحات فيديو وإعدادات 60 إطار",
        de = "Video-Guides & 60-FPS-Setups", zh = "视频教程与 60 帧配置",
        ru = "Видеогайды и настройки 60 FPS", ja = "動画ガイド＆60FPS設定",
        it = "Guide video e config 60 FPS", ha = "Bidiyo da saitin 60 FPS",
        hi = "वीडियो गाइड और 60 FPS सेटअप", tr = "Video rehberler ve 60 FPS ayarları",
        id = "Panduan video & pengaturan 60 FPS", ko = "영상 가이드 및 60 FPS 설정"
    ),
    "Actualités & Communauté" to langEntry(
        en = "News & Community", es = "Noticias y Comunidad", pt = "Notícias e Comunidade", ar = "الأخبار والمجتمع",
        de = "News & Community", zh = "资讯与社区", ru = "Новости и сообщество", ja = "ニュース＆コミュニティ",
        it = "Notizie e Community", ha = "Labarai da Dandali", hi = "समाचार और समुदाय", tr = "Haberler ve Topluluk",
        id = "Berita & Komunitas", ko = "뉴스 및 커뮤니티"
    ),
    "Annonces officielles et entraide du forum" to langEntry(
        en = "Official announcements & forum help", es = "Anuncios oficiales y ayuda del foro",
        pt = "Anúncios oficiais e ajuda do fórum", ar = "إعلانات رسمية ومساعدة المنتدى",
        de = "Offizielle Ankündigungen & Forum-Hilfe", zh = "官方公告与论坛互助",
        ru = "Официальные новости и помощь", ja = "公式お知らせ＆フォーラム", it = "Annunci ufficiali e forum",
        ha = "Sanarwar hukuma da taimakon dandali", hi = "आधिकारिक घोषणाएँ और फ़ोरम सहायता", tr = "Resmi duyurular ve forum desteği",
        id = "Pengumuman resmi & bantuan forum", ko = "공식 공지 및 포럼 지원"
    ),
    "Espace VIP Premium" to langEntry(
        en = "VIP Premium Hub", es = "Zona VIP Premium", pt = "Área VIP Premium", ar = "مساحة VIP بريميوم",
        de = "VIP Premium-Bereich", zh = "VIP 尊享专区", ru = "VIP Премиум", ja = "VIP プレミアム",
        it = "Area VIP Premium", ha = "Fannin VIP Premium", hi = "VIP प्रीमियम हब", tr = "VIP Premium Alanı",
        id = "Zona VIP Premium", ko = "VIP 프리미엄"
    ),
    "Liens directs haute vitesse & zéro publicité" to langEntry(
        en = "High-speed direct links & zero ads", es = "Enlaces directos rápidos y sin anuncios",
        pt = "Links diretos rápidos e sem anúncios", ar = "روابط مباشرة سريعة وبدون إعلانات",
        de = "Direkte Highspeed-Links ohne Werbung", zh = "高速直链下载且无任何广告",
        ru = "Быстрые прямые ссылки без рекламы", ja = "高速直リンク＆広告なし",
        it = "Link diretti veloci e zero pubblicità", ha = "Hanyoyin saukewa masu sauri ba talla",
        hi = "हाई-स्पीड डायरेक्ट लिंक और बिना विज्ञापन", tr = "Hızlı doğrudan bağlantılar ve reklamsız",
        id = "Tautan langsung cepat & tanpa iklan", ko = "초고속 직링크 & 광고 없음"
    ),
    "ABONNEMENTS VIP" to langEntry(
        en = "VIP PASSES", es = "PASES VIP", pt = "PASSES VIP", ar = "اشتراكات VIP", de = "VIP-PÄSSE",
        zh = "VIP 会员", ru = "VIP ПОДПИСКИ", ja = "VIP プラン", it = "ABBONAMENTI VIP", ha = "KUDIN VIP",
        hi = "VIP पास", tr = "VIP ÜYELİK", id = "PAKET VIP", ko = "VIP 멤버십"
    ),
    "Découvrir" to langEntry(
        en = "Discover", es = "Descubrir", pt = "Descobrir", ar = "اكتشف", de = "Entdecken",
        zh = "探索", ru = "Открыть", ja = "見る", it = "Scopri", ha = "Duba",
        hi = "देखें", tr = "Keşfet", id = "Jelajahi", ko = "살펴보기"
    ),
    "Explorer" to langEntry(
        en = "Explore", es = "Explorar", pt = "Explorar", ar = "تصفح", de = "Erkunden",
        zh = "浏览", ru = "Обзор", ja = "探す", it = "Esplora", ha = "Bincika",
        hi = "खोजें", tr = "Göz at", id = "Jelajahi", ko = "탐색"
    ),
    "IA Pro" to langEntry(
        en = "AI Pro", es = "IA Pro", pt = "IA Pro", ar = "الذكاء AI", de = "KI Pro",
        zh = "AI 助手", ru = "ИИ Pro", ja = "AI Pro", it = "IA Pro", ha = "AI Pro",
        hi = "AI Pro", tr = "AI Pro", id = "AI Pro", ko = "AI Pro"
    ),
    "Voir" to langEntry(
        en = "View", es = "Ver", pt = "Ver", ar = "عرض", de = "Ansehen",
        zh = "查看", ru = "Смотреть", ja = "見る", it = "Vedi", ha = "Duba",
        hi = "देखें", tr = "Gör", id = "Lihat", ko = "보기"
    ),
    "Rechercher un jeu..." to langEntry(
        en = "Search a game...", es = "Buscar un juego...", pt = "Pesquisar um jogo...", ar = "ابحث عن لعبة...",
        de = "Spiel suchen...", zh = "搜索游戏...", ru = "Поиск игры...", ja = "ゲームを検索...",
        it = "Cerca un gioco...", ha = "Nemo wasa...", hi = "गेम खोजें...", tr = "Oyun ara...",
        id = "Cari game...", ko = "게임 검색..."
    ),
    "Catégories" to langEntry(
        en = "Categories", es = "Categorías", pt = "Categorias", ar = "الفئات", de = "Kategorien",
        zh = "分类", ru = "Категории", ja = "カテゴリ", it = "Categorie", ha = "Rukunai",
        hi = "श्रेणियाँ", tr = "Kategoriler", id = "Kategori", ko = "카테고리"
    ),
    "Retour aux catégories" to langEntry(
        en = "Back to categories", es = "Volver a categorías", pt = "Voltar às categorias", ar = "العودة للفئات",
        de = "Zurück zu Kategorien", zh = "返回分类", ru = "К категориям", ja = "カテゴリへ戻る",
        it = "Torna alle categorie", ha = "Koma rukunai", hi = "श्रेणियों पर वापस", tr = "Kategorilere dön",
        id = "Kembali ke kategori", ko = "카테고리로 돌아가기"
    ),
    "Aucun jeu dans cette catégorie" to langEntry(
        en = "No games in this category", es = "Sin juegos en esta categoría", pt = "Nenhum jogo nesta categoria",
        ar = "لا توجد ألعاب في هذه الفئة", de = "Keine Spiele in dieser Kategorie", zh = "该分类暂无游戏",
        ru = "В этой категории нет игр", ja = "このカテゴリにゲームはありません", it = "Nessun gioco in questa categoria",
        ha = "Babu wasa a wannan rukuni", hi = "इस श्रेणी में कोई गेम नहीं", tr = "Bu kategoride oyun yok",
        id = "Belum ada game di kategori ini", ko = "이 카테고리에 게임이 없습니다"
    ),

    // Game Detail Actions & Sections
    "Favoris" to langEntry(
        en = "Favorite", es = "Favoritos", pt = "Favoritos", ar = "المفضلة", de = "Favorit",
        zh = "收藏", ru = "Избранное", ja = "お気に入り", it = "Preferiti", ha = "Fi so",
        hi = "पसंदीदा", tr = "Favori", id = "Favorit", ko = "즐겨찾기"
    ),
    "Favori" to langEntry(
        en = "Saved", es = "Guardado", pt = "Salvo", ar = "مفضل", de = "Gespeichert",
        zh = "已收藏", ru = "В избранном", ja = "登録済", it = "Salvato", ha = "An ajiye",
        hi = "सहेजा गया", tr = "Kaydedildi", id = "Tersimpan", ko = "저장됨"
    ),
    "Like" to langEntry(
        en = "Like", es = "Me gusta", pt = "Curtir", ar = "إعجاب", de = "Gefällt mir",
        zh = "点赞", ru = "Нравится", ja = "いいね", it = "Mi piace", ha = "So",
        hi = "लाइक", tr = "Beğen", id = "Suka", ko = "좋아요"
    ),
    "Partager" to langEntry(
        en = "Share", es = "Compartir", pt = "Compartilhar", ar = "مشاركة", de = "Teilen",
        zh = "分享", ru = "Поделиться", ja = "共有", it = "Condividi", ha = "Raba",
        hi = "शेयर", tr = "Paylaş", id = "Bagikan", ko = "공유"
    ),
    "Taille" to langEntry(
        en = "Size", es = "Tamaño", pt = "Tamanho", ar = "الحجم", de = "Größe",
        zh = "大小", ru = "Размер", ja = "容量", it = "Dimensione", ha = "Girma",
        hi = "आकार", tr = "Boyut", id = "Ukuran", ko = "크기"
    ),
    "Captures d'écran" to langEntry(
        en = "Screenshots", es = "Capturas", pt = "Capturas", ar = "لقطات الشاشة", de = "Screenshots",
        zh = "游戏截图", ru = "Скриншоты", ja = "スクリーンショット", it = "Screenshot", ha = "Hotunan allo",
        hi = "स्क्रीनशॉट", tr = "Ekran Görüntüleri", id = "Tangkapan Layar", ko = "스크린샷"
    ),
    "Description" to langEntry(
        en = "Description", es = "Descripción", pt = "Descrição", ar = "الوصف", de = "Beschreibung",
        zh = "游戏介绍", ru = "Описание", ja = "説明", it = "Descrizione", ha = "Bayani",
        hi = "विवरण", tr = "Açıklama", id = "Deskripsi", ko = "설명"
    ),
    "Points forts" to langEntry(
        en = "Highlights", es = "Puntos clave", pt = "Destaques", ar = "أبرز المزايا", de = "Highlights",
        zh = "游戏亮点", ru = "Особенности", ja = "特徴", it = "Punti di forza", ha = "Mahimman siffofi",
        hi = "मुख्य विशेषताएं", tr = "Öne çıkanlar", id = "Fitur unggulan", ko = "주요 특징"
    ),
    "Configurations requises" to langEntry(
        en = "System requirements", es = "Requisitos", pt = "Requisitos", ar = "متطلبات التشغيل", de = "Systemanforderungen",
        zh = "配置要求", ru = "Системные требования", ja = "動作環境", it = "Requisiti di sistema", ha = "Abubuwan da ake buƙata",
        hi = "आवश्यक स्पेसिफिकेशन", tr = "Sistem gereksinimleri", id = "Spesifikasi", ko = "시스템 요구 사양"
    ),
    "Minimale :" to langEntry(
        en = "Minimum:", es = "Mínimo:", pt = "Mínimo:", ar = "الحد الأدنى:", de = "Minimum:",
        zh = "最低配置：", ru = "Минимальные:", ja = "最小スペック：", it = "Minimo:", ha = "Mafi ƙanƙanta:",
        hi = "न्यूनतम:", tr = "Minimum:", id = "Minimum:", ko = "최소 사양:"
    ),
    "Recommandée :" to langEntry(
        en = "Recommended:", es = "Recomendado:", pt = "Recomendado:", ar = "الموصى به:", de = "Empfohlen:",
        zh = "推荐配置：", ru = "Рекомендуемые:", ja = "推奨スペック：", it = "Consigliato:", ha = "Shawarwari:",
        hi = "अनुशंसित:", tr = "Önerilen:", id = "Direkomendasikan:", ko = "권장 사양:"
    ),
    "Tutoriel d'installation" to langEntry(
        en = "Install guide", es = "Guía de instalación", pt = "Tutorial de instalação", ar = "دليل التثبيت",
        de = "Installationsanleitung", zh = "安装教程", ru = "Инструкция по установке", ja = "インストール手順",
        it = "Guida installazione", ha = "Koyarwar sakawa", hi = "इंस्टॉल गाइड", tr = "Kurulum rehberi",
        id = "Panduan instalasi", ko = "설치 가이드"
    ),
    "Vidéo d'installation" to langEntry(
        en = "Install video", es = "Video de instalación", pt = "Vídeo de instalação", ar = "فيديو التثبيت",
        de = "Installationsvideo", zh = "安装视频", ru = "Видеоинструкция", ja = "インストール動画",
        it = "Video installazione", ha = "Bidiyon sakawa", hi = "इंस्टॉल वीडियो", tr = "Kurulum videosu",
        id = "Video instalasi", ko = "설치 영상"
    ),
    "Regarder la vidéo d'installation" to langEntry(
        en = "Watch install video", es = "Ver video de instalación", pt = "Assistir vídeo", ar = "مشاهدة فيديو التثبيت",
        de = "Installationsvideo ansehen", zh = "观看安装视频", ru = "Смотреть видео", ja = "インストール動画を見る",
        it = "Guarda video", ha = "Kalli bidiyon sakawa", hi = "वीडियो देखें", tr = "Kurulum videosunu izle",
        id = "Tonton video instalasi", ko = "설치 영상 보기"
    ),
    "Aide d'installation avec H.A Gaming AI" to langEntry(
        en = "Install help with H.A Gaming AI", es = "Ayuda de instalación con H.A Gaming AI",
        pt = "Ajuda com H.A Gaming AI", ar = "مساعدة التثبيت مع H.A Gaming AI", de = "Installationshilfe mit H.A Gaming AI",
        zh = "使用 H.A Gaming AI 获取安装帮助", ru = "Помощь с установкой от H.A Gaming AI", ja = "H.A Gaming AI に質問する",
        it = "Aiuto installazione con H.A Gaming AI", ha = "Taimakon sakawa da H.A Gaming AI",
        hi = "H.A Gaming AI से सहायता लें", tr = "H.A Gaming AI ile kurulum yardımı",
        id = "Bantuan instalasi dengan H.A Gaming AI", ko = "H.A Gaming AI 설치 도우미"
    ),
    "Notes et avis" to langEntry(
        en = "Ratings & reviews", es = "Reseñas y notas", pt = "Notas e avaliações", ar = "التقييمات والمراجعات",
        de = "Bewertungen", zh = "评分与评论", ru = "Оценки и отзывы", ja = "評価とレビュー",
        it = "Valutazioni e recensioni", ha = "Sharhi da ƙima", hi = "रेटिंग और समीक्षाएँ", tr = "Puanlar ve yorumlar",
        id = "Rating & ulasan", ko = "평점 및 리뷰"
    ),
    "Note ce jeu !" to langEntry(
        en = "Rate this game!", es = "¡Califica este juego!", pt = "Avalie este jogo!", ar = "قيّم هذه اللعبة!",
        de = "Bewerte dieses Spiel!", zh = "给这款游戏评分！", ru = "Оцените игру!", ja = "このゲームを評価！",
        it = "Valuta questo gioco!", ha = "Yi ƙimar wannan wasa!", hi = "इस गेम को रेट करें!", tr = "Bu oyunu puanla!",
        id = "Beri rating game ini!", ko = "이 게임을 평가해 주세요!"
    ),
    "Ton avis aide les autres joueurs à décider" to langEntry(
        en = "Your review helps other gamers decide", es = "Tu opinión ayuda a otros jugadores",
        pt = "Sua opinião ajuda outros jogadores", ar = "رأيك يساعد اللاعبين الآخرين",
        de = "Deine Bewertung hilft anderen Spielern", zh = "您的评价能帮助其他玩家选择",
        ru = "Ваш отзыв поможет другим игрокам", ja = "レビューは他のプレイヤーの参考になります",
        it = "La tua opinione aiuta gli altri giocatori", ha = "Ra'ayinka yana taimaka wa sauran 'yan wasa",
        hi = "आपकी समीक्षा अन्य खिलाड़ियों की मदद करती है", tr = "Yorumunuz diğer oyunculara yardımcı olur",
        id = "Ulasan Anda membantu pemain lain", ko = "회원님의 리뷰가 다른 플레이어에게 도움이 됩니다"
    ),
    "PUBLIER MON AVIS" to langEntry(
        en = "POST REVIEW", es = "PUBLICAR RESEÑA", pt = "PUBLICAR AVALIAÇÃO", ar = "نشر التقييم",
        de = "BEWERTUNG SENDEN", zh = "发布评论", ru = "ОПУБЛИКОВАТЬ", ja = "レビューを投稿",
        it = "PUBBLICA RECENSIONE", ha = "WALLAFA RA'AYI", hi = "समीक्षा पोस्ट करें", tr = "YORUMU GÖNDER",
        id = "KIRIM ULASAN", ko = "리뷰 게시"
    ),
    "Signaler" to langEntry(
        en = "Report", es = "Reportar", pt = "Reportar", ar = "إبلاغ", de = "Melden",
        zh = "举报", ru = "Пожаловаться", ja = "報告", it = "Segnala", ha = "Kai rahoto",
        hi = "रिपोर्ट", tr = "Bildir", id = "Laporkan", ko = "신고"
    ),

    // News, Tutorials, Forum, Store & Popups
    "Tout" to langEntry(
        en = "All", es = "Todo", pt = "Tudo", ar = "الكل", de = "Alle", zh = "全部",
        ru = "Все", ja = "すべて", it = "Tutto", ha = "Duka", hi = "सभी", tr = "Tümü", id = "Semua", ko = "전체"
    ),
    "Forum & Communauté" to langEntry(
        en = "Forum & Community", es = "Foro y Comunidad", pt = "Fórum e Comunidade", ar = "المنتدى والمجتمع",
        de = "Forum & Community", zh = "论坛与社区", ru = "Форум и сообщество", ja = "フォーラム＆コミュニティ",
        it = "Forum e Community", ha = "Dandali da Al'umma", hi = "फ़ोरम और समुदाय", tr = "Forum ve Topluluk",
        id = "Forum & Komunitas", ko = "포럼 및 커뮤니티"
    ),
    "Centre de notifications" to langEntry(
        en = "Notification Center", es = "Centro de notificaciones", pt = "Central de notificações", ar = "مركز الإشعارات",
        de = "Benachrichtigungen", zh = "通知中心", ru = "Центр уведомлений", ja = "通知センター",
        it = "Centro notifiche", ha = "Cibiyar Sanarwa", hi = "सूचना केंद्र", tr = "Bildirim Merkezi",
        id = "Pusat Notifikasi", ko = "알림 센터"
    ),
    "Salut ! Je suis l'IA, comment puis-je t'aider ?" to langEntry(
        en = "Hi! I'm your AI assistant, how can I help?", es = "¡Hola! Soy la IA, ¿en qué puedo ayudarte?",
        pt = "Olá! Sou a IA, como posso ajudar?", ar = "مرحباً! أنا المساعد الذكي، كيف أساعدك؟",
        de = "Hallo! Ich bin deine KI, wie kann ich helfen?", zh = "你好！我是 AI 助手，有什么可以帮您？",
        ru = "Привет! Я ИИ-помощник, чем помочь?", ja = "こんにちは！AIです。何かお手伝いできますか？",
        it = "Ciao! Sono l'IA, come posso aiutarti?", ha = "Sannu! Ni ne AI, ta yaya zan taimaka?",
        hi = "नमस्ते! मैं AI हूँ, मैं आपकी क्या मदद कर सकता हूँ?", tr = "Merhaba! Ben yapay zeka asistanınım, nasıl yardımcı olabilirim?",
        id = "Halo! Saya AI, ada yang bisa saya bantu?", ko = "안녕하세요! AI 어시스턴트입니다. 무엇을 도와드릴까요?"
    ),
    "Passe VIP Premium H.A Pro" to langEntry(
        en = "H.A Pro VIP Premium Pass", es = "Pase VIP Premium H.A Pro", pt = "Passe VIP Premium H.A Pro",
        ar = "بطاقة VIP بريميوم H.A Pro", de = "H.A Pro VIP-Premium-Pass", zh = "H.A Pro VIP 尊享通行证",
        ru = "VIP Премиум H.A Pro", ja = "H.A Pro VIP プレミアム", it = "Pass VIP Premium H.A Pro",
        ha = "Katin VIP Premium H.A Pro", hi = "H.A Pro VIP प्रीमियम पास", tr = "H.A Pro VIP Premium",
        id = "Pass VIP Premium H.A Pro", ko = "H.A Pro VIP 프리미엄 패스"
    ),
    "Zéro publicité, liens directs & jeux exclusifs dès 500 FCFA !" to langEntry(
        en = "Zero ads, direct links & exclusive games from 500 FCFA!", es = "¡Cero anuncios, enlaces directos y juegos exclusivos desde 500 FCFA!",
        pt = "Zero anúncios, links diretos e jogos exclusivos desde 500 FCFA!", ar = "بدون إعلانات، روابط مباشرة وألعاب حصرية ابتداءً من 500 FCFA!",
        de = "Keine Werbung, Direktlinks & exklusive Spiele ab 500 FCFA!", zh = "零广告、直链下载及独家游戏，500 FCFA 起！",
        ru = "Без рекламы, прямые ссылки и эксклюзивные игры от 500 FCFA!", ja = "広告なし・高速直リンク・限定ゲーム（500 FCFA〜）！",
        it = "Zero pubblicità, link diretti e giochi esclusivi da 500 FCFA!", ha = "Ba talla, hanyoyin kai tsaye da wasanni na musamman daga 500 FCFA!",
        hi = "कोई विज्ञापन नहीं, डायरेक्ट लिंक और एक्सक्लूसिव गेम्स 500 FCFA से!", tr = "Reklamsız, hızlı bağlantılar ve özel oyunlar 500 FCFA'dan!",
        id = "Tanpa iklan, tautan langsung & game eksklusif mulai 500 FCFA!", ko = "광고 제거, 직링크 및 전용 게임 500 FCFA부터!"
    ),
    "Notifications Push obligatoires" to langEntry(
        en = "Push Notifications Required", es = "Notificaciones Push obligatorias", pt = "Notificações Push obrigatórias",
        ar = "الإشعارات الفورية مطلوبة", de = "Push-Benachrichtigungen erforderlich", zh = "请开启推送通知",
        ru = "Включите Push-уведомления", ja = "プッシュ通知を有効にしてください", it = "Notifiche Push obbligatorie",
        ha = "Sanarwar Push tana da muhimmanci", hi = "पुश सूचनाएँ आवश्यक हैं", tr = "Anlık Bildirimler Gerekli",
        id = "Notifikasi Push Wajib", ko = "푸시 알림 필수"
    ),
    "Active les notifications push pour recevoir instantanément les nouveaux jeux, annonces officielles, cadeaux VIP et mises à jour de H.A Gaming Pro." to langEntry(
        en = "Enable push notifications to instantly receive new games, official news, VIP gifts, and updates from H.A Gaming Pro.",
        es = "Activa las notificaciones push para recibir al instante nuevos juegos, anuncios oficiales, regalos VIP y actualizaciones.",
        pt = "Ative as notificações push para receber novos jogos, anúncios oficiais, brindes VIP e atualizações.",
        ar = "فعّل الإشعارات لتصلك فوراً الألعاب الجديدة، الإعلانات الرسمية، هدايا VIP وتحديثات H.A Gaming Pro.",
        de = "Aktiviere Push-Benachrichtigungen für neue Spiele, offizielle News, VIP-Geschenke und Updates.",
        zh = "开启推送通知，第一时间获取新游戏、官方公告、VIP 福利与版本更新。",
        ru = "Включите push-уведомления, чтобы сразу узнавать о новых играх, новостях и VIP-бонусах.",
        ja = "プッシュ通知を有効にすると、新作ゲーム・公式お知らせ・VIP特典をリアルタイムで受け取れます。",
        it = "Attiva le notifiche push per ricevere subito nuovi giochi, annunci ufficiali, regali VIP e aggiornamenti.",
        ha = "Kunna sanarwar push don samun sabbin wasanni, labarai, kyaututtukan VIP da sabuntawa nan take.",
        hi = "नए गेम्स, आधिकारिक घोषणाएं, VIP उपहार और अपडेट तुरंत पाने के लिए पुश सूचनाएँ चालू करें।",
        tr = "Yeni oyunlar, resmi duyurular, VIP hediyeler ve güncellemeler için anlık bildirimleri etkinleştirin.",
        id = "Aktifkan notifikasi push untuk menerima game baru, pengumuman resmi, hadiah VIP, dan pembaruan secara instan.",
        ko = "신작 게임, 공식 공지, VIP 혜택 및 업데이트를 즉시 받으려면 푸시 알림을 활성화하세요."
    ),
    "Activer la" to langEntry(
        en = "Enable Now", es = "Activar ahora", pt = "Ativar agora", ar = "تفعيل الآن", de = "Jetzt aktivieren",
        zh = "立即开启", ru = "Включить", ja = "有効にする", it = "Attiva ora", ha = "Kunna yanzu",
        hi = "अभी चालू करें", tr = "Şimdi Etkinleştir", id = "Aktifkan Sekarang", ko = "지금 활성화"
    ),
    "Hors ligne" to langEntry(
        en = "Offline", es = "Sin conexión", pt = "Offline", ar = "أوفلاين", de = "Offline",
        zh = "离线", ru = "Офлайн", ja = "オフライン", it = "Offline", ha = "Ba tare da intanet ba",
        hi = "ऑफ़लाइन", tr = "Çevrimdışı", id = "Offline", ko = "오프라인"
    ),
    "En ligne" to langEntry(
        en = "Online", es = "En línea", pt = "Online", ar = "أونلاين", de = "Online",
        zh = "在线", ru = "Онлайн", ja = "オンライン", it = "Online", ha = "Da intanet",
        hi = "ऑनलाइन", tr = "Çevrimiçi", id = "Online", ko = "온라인"
    ),
    "Hors ligne & En ligne" to langEntry(
        en = "Offline & Online", es = "Sin conexión y En línea", pt = "Offline e Online", ar = "أوفلاين وأونلاين",
        de = "Offline & Online", zh = "离线与在线", ru = "Офлайн и Онлайн", ja = "オフライン＆オンライン",
        it = "Offline & Online", ha = "Ba intanet & Da intanet", hi = "ऑफ़लाइन और ऑनलाइन", tr = "Çevrimdışı & Çevrimiçi",
        id = "Offline & Online", ko = "오프라인 및 온라인"
    ),
    "Gratuit" to langEntry(
        en = "Free", es = "Gratis", pt = "Grátis", ar = "مجاني", de = "Kostenlos", zh = "免费",
        ru = "Бесплатно", ja = "無料", it = "Gratis", ha = "Kyauta", hi = "मुफ़्त", tr = "Ücretsiz", id = "Gratis", ko = "무료"
    ),

    // Views, Suggestions & Animated Download
    "Vues" to langEntry(
        en = "Views", es = "Vistas", pt = "Visualizações", ar = "مشاهدات", de = "Aufrufe",
        zh = "浏览", ru = "Просмотры", ja = "閲覧数", it = "Visualizzazioni", ha = "Kallo",
        hi = "दृश्य", tr = "Görüntüleme", id = "Dilihat", ko = "조회수"
    ),
    "Peut-être vous l'aimerez" to langEntry(
        en = "You may also like", es = "Quizás te guste", pt = "Talvez você goste", ar = "قد يعجبك أيضاً",
        de = "Das könnte dir gefallen", zh = "猜你喜欢", ru = "Вам также может понравиться", ja = "こちらもおすすめ",
        it = "Potrebbe piacerti anche", ha = "Wataƙila za ka so wannan", hi = "आपको यह भी पसंद आ सकता है", tr = "Bunları da beğenebilirsiniz",
        id = "Mungkin Anda juga suka", ko = "추천 게임"
    ),
    "Suggestions sélectionnées pour vous" to langEntry(
        en = "Recommended picks for you", es = "Sugerencias para ti", pt = "Sugestões para você", ar = "اقتراحات مختارة لك",
        de = "Empfehlungen für dich", zh = "为你精选相似游戏", ru = "Похожие игры для вас", ja = "あなたへのおすすめゲーム",
        it = "Suggerimenti per te", ha = "Shawarwarin wasanni gare ku", hi = "आपके लिए सुझाव", tr = "Sizin için öneriler",
        id = "Rekomendasi untuk Anda", ko = "맞춤 추천 게임"
    ),

    // Settings Screen, App Info Footer & Sub-Sheets
    "Informations personnelles" to langEntry(
        en = "Personal information", es = "Información personal", pt = "Informações pessoais", ar = "المعلومات الشخصية",
        de = "Persönliche Infos", zh = "个人信息", ru = "Личные данные", ja = "個人情報",
        it = "Informazioni personali", ha = "Bayanin sirri", hi = "व्यक्तिगत जानकारी", tr = "Kişisel bilgiler",
        id = "Informasi pribadi", ko = "개인 정보"
    ),
    "Sécurité et mot de passe" to langEntry(
        en = "Security & password", es = "Seguridad y contraseña", pt = "Segurança e senha", ar = "الأمان وكلمة المرور",
        de = "Sicherheit & Passwort", zh = "安全与密码", ru = "Безопасность и пароль", ja = "セキュリティとパスワード",
        it = "Sicurezza e password", ha = "Tsaro da kalmar sirri", hi = "सुरक्षा और पासवर्ड", tr = "Güvenlik ve şifre",
        id = "Keamanan & kata sandi", ko = "보안 및 비밀번호"
    ),
    "Classement" to langEntry(
        en = "Leaderboard", es = "Clasificación", pt = "Ranking", ar = "التصنيف",
        de = "Bestenliste", zh = "排行榜", ru = "Рейтинг", ja = "ランキング",
        it = "Classifica", ha = "Jerin ƙwararru", hi = "लीडरबोर्ड", tr = "Sıralama",
        id = "Peringkat", ko = "리더보드"
    ),
    "Mon abonnement" to langEntry(
        en = "My subscription", es = "Mi suscripción", pt = "Minha assinatura", ar = "اشتراكي",
        de = "Mein Abo", zh = "我的订阅", ru = "Моя подписка", ja = "マイプラン",
        it = "Il mio abbonamento", ha = "Biyan kuɗina", hi = "मेरी सदस्यता", tr = "Aboneliğim",
        id = "Langganan saya", ko = "내 구독"
    ),
    "Jeux favoris" to langEntry(
        en = "Favorite games", es = "Juegos favoritos", pt = "Jogos favoritos", ar = "الألعاب المفضلة",
        de = "Lieblingsspiele", zh = "收藏游戏", ru = "Избранные игры", ja = "お気に入りゲーム",
        it = "Giochi preferiti", ha = "Wasannin da aka fi so", hi = "पसंदीदा गेम्स", tr = "Favori oyunlar",
        id = "Game favorit", ko = "즐겨찾는 게임"
    ),
    "Téléchargements" to langEntry(
        en = "Downloads", es = "Descargas", pt = "Downloads", ar = "التنزيلات",
        de = "Downloads", zh = "下载记录", ru = "Загрузки", ja = "ダウンロード",
        it = "Download", ha = "Abubuwan da aka sauke", hi = "डाउनलोड", tr = "İndirilenler",
        id = "Unduhan", ko = "다운로드"
    ),
    "Roue des Récompenses" to langEntry(
        en = "Reward Wheel", es = "Ruleta de Premios", pt = "Roleta de Prêmios", ar = "عجلة المكافآت",
        de = "Belohnungsrad", zh = "幸运大转盘", ru = "Колесо наград", ja = "報酬ルーレット",
        it = "Ruota dei Premi", ha = "Keken Lada", hi = "इनाम व्हील", tr = "Ödül Çarkı",
        id = "Roda Hadiah", ko = "보상 룰렛"
    ),
    "Mini-Jeux & Quiz" to langEntry(
        en = "Mini-Games & Quiz", es = "Minijuegos y Quiz", pt = "Minijogos e Quiz", ar = "ألعاب مصغرة واختبار",
        de = "Minispiele & Quiz", zh = "小游戏与问答", ru = "Мини-игры и квиз", ja = "ミニゲーム＆クイズ",
        it = "Minigiochi e Quiz", ha = "Ƙananan Wasanni da Tambayoyi", hi = "मिनी-गेम्स और क्विज़", tr = "Mini Oyunlar & Test",
        id = "Mini-Game & Kuis", ko = "미니게임 & 퀴즈"
    ),
    "Apparence et langue" to langEntry(
        en = "Appearance & language", es = "Apariencia e idioma", pt = "Aparência e idioma", ar = "المظهر واللغة",
        de = "Design & Sprache", zh = "外观与语言", ru = "Тема и язык", ja = "外観と言語",
        it = "Aspetto e lingua", ha = "Kama da Harshe", hi = "दिखावट और भाषा", tr = "Görünüm ve dil",
        id = "Tampilan & bahasa", ko = "테마 및 언어"
    ),
    "Notifications" to langEntry(
        en = "Notifications", es = "Notificaciones", pt = "Notificações", ar = "الإشعارات",
        de = "Benachrichtigungen", zh = "通知", ru = "Уведомления", ja = "通知",
        it = "Notifiche", ha = "Sanarwa", hi = "सूचनाएं", tr = "Bildirimler",
        id = "Notifikasi", ko = "알림"
    ),
    "Contact et assistance" to langEntry(
        en = "Contact & support", es = "Contacto y soporte", pt = "Contato e suporte", ar = "التواصل والدعم",
        de = "Kontakt & Support", zh = "联系与支持", ru = "Контакты и поддержка", ja = "お問い合わせ・サポート",
        it = "Contatti e supporto", ha = "Tuntuba da taimako", hi = "संपर्क और सहायता", tr = "İletişim ve destek",
        id = "Kontak & bantuan", ko = "문의 및 지원"
    ),
    "À propos de nous" to langEntry(
        en = "About us", es = "Sobre nosotros", pt = "Sobre nós", ar = "معلومات عنا",
        de = "Über uns", zh = "关于我们", ru = "О нас", ja = "アプリについて",
        it = "Chi siamo", ha = "Game da mu", hi = "हमारे बारे में", tr = "Hakkımızda",
        id = "Tentang kami", ko = "앱 정보"
    ),
    "Lier un compte (Google, Facebook ou E-mail)" to langEntry(
        en = "Link an account (Google, Facebook or Email)", es = "Vincular una cuenta (Google, Facebook o Email)",
        pt = "Vincular conta (Google, Facebook ou E-mail)", ar = "ربط حساب (Google أو Facebook أو البريد)",
        de = "Konto verknüpfen (Google, Facebook oder E-Mail)", zh = "绑定账号（Google、Facebook 或邮箱）",
        ru = "Привязать аккаунт (Google, Facebook или Email)", ja = "アカウント連携（Google・Facebook・メール）",
        it = "Collega un account (Google, Facebook o Email)", ha = "Haɗa asusu (Google, Facebook ko Imel)",
        hi = "खाता लिंक करें (Google, Facebook या ईमेल)", tr = "Hesap bağla (Google, Facebook veya E-posta)",
        id = "Hubungkan akun (Google, Facebook, atau Email)", ko = "계정 연결 (Google, Facebook 또는 이메일)"
    ),
    "Espace Administrateur" to langEntry(
        en = "Admin Dashboard", es = "Panel de Administrador", pt = "Painel Administrativo", ar = "لوحة الإدارة",
        de = "Admin-Bereich", zh = "管理员控制台", ru = "Панель администратора", ja = "管理者ダッシュボード",
        it = "Area Amministratore", ha = "Sashen Gudanarwa", hi = "एडमिन डैशबोर्ड", tr = "Yönetici Paneli",
        id = "Dasbor Admin", ko = "관리자 대시보드"
    ),
    "Quitter le mode invité / Se connecter" to langEntry(
        en = "Exit guest mode / Sign in", es = "Salir de invitado / Iniciar sesión",
        pt = "Sair do visitante / Entrar", ar = "الخروج من وضع الضيف / تسجيل الدخول",
        de = "Gastmodus beenden / Anmelden", zh = "退出访客模式 / 登录",
        ru = "Выйти из гостя / Войти", ja = "ゲスト終了 / ログイン",
        it = "Esci da ospite / Accedi", ha = "Fita baƙo / Shiga",
        hi = "अतिथि मोड छोड़ें / साइन इन करें", tr = "Misafir modundan çık / Giriş yap",
        id = "Keluar mode tamu / Masuk", ko = "게스트 종료 / 로그인"
    ),
    "Invité Anonyme" to langEntry(
        en = "Anonymous Guest", es = "Invitado Anónimo", pt = "Convidado Anônimo", ar = "ضيف مجهول",
        de = "Anonymer Gast", zh = "匿名访客", ru = "Анонимный гость", ja = "匿名ゲスト",
        it = "Ospite Anonimo", ha = "Baƙo mara suna", hi = "अनाम अतिथि", tr = "Anonim Misafir",
        id = "Tamu Anonim", ko = "익명 게스트"
    ),
    "Mode invité • Liez un compte pour débloquer tout" to langEntry(
        en = "Guest mode • Link an account to unlock everything", es = "Modo invitado • Vincula una cuenta para desbloquear todo",
        pt = "Modo visitante • Vincule uma conta para desbloquear tudo", ar = "وضع الضيف • اربط حساباً لفتح كل المزايا",
        de = "Gastmodus • Konto verknüpfen für vollen Zugriff", zh = "访客模式 • 绑定账号即可解锁全部功能",
        ru = "Гостевой режим • Привяжите аккаунт", ja = "ゲストモード • アカウント連携で全機能解放",
        it = "Modalità ospite • Collega un account per sbloccare tutto", ha = "Yanayin baƙo • Haɗa asusu don buɗe komai",
        hi = "अतिथि मोड • सब अनलॉक करने के लिए खाता लिंक करें", tr = "Misafir modu • Her şeyi açmak için hesap bağla",
        id = "Mode tamu • Hubungkan akun untuk membuka semua fitur", ko = "게스트 모드 • 모든 기능을 이용하려면 계정 연결"
    ),
    "Membre HA Gaming Pro" to langEntry(
        en = "HA Gaming Pro Member", es = "Miembro HA Gaming Pro", pt = "Membro HA Gaming Pro", ar = "عضو HA Gaming Pro",
        de = "HA Gaming Pro Mitglied", zh = "HA Gaming Pro 会员", ru = "Участник HA Gaming Pro", ja = "HA Gaming Pro メンバー",
        it = "Membro HA Gaming Pro", ha = "Memban HA Gaming Pro", hi = "HA Gaming Pro सदस्य", tr = "HA Gaming Pro Üyesi",
        id = "Anggota HA Gaming Pro", ko = "HA Gaming Pro 멤버"
    ),
    "Version" to langEntry(
        en = "Version", es = "Versión", pt = "Versão", ar = "الإصدار", de = "Version",
        zh = "版本", ru = "Версия", ja = "バージョン", it = "Versione", ha = "Sigar",
        hi = "संस्करण", tr = "Sürüm", id = "Versi", ko = "버전"
    ),
    "Langue sélectionnée" to langEntry(
        en = "Selected language", es = "Idioma seleccionado", pt = "Idioma selecionado", ar = "اللغة المحددة",
        de = "Ausgewählte Sprache", zh = "当前语言", ru = "Выбранный язык", ja = "選択中の言語",
        it = "Lingua selezionata", ha = "Yaren da aka zaɓa", hi = "चयनित भाषा", tr = "Seçili dil",
        id = "Bahasa terpilih", ko = "선택된 언어"
    ),
    "Nom de l'application" to langEntry(
        en = "Application", es = "Aplicación", pt = "Aplicativo", ar = "التطبيق",
        de = "Anwendung", zh = "应用名称", ru = "Приложение", ja = "アプリ名",
        it = "Applicazione", ha = "Manhaja", hi = "एप्लिकेशन", tr = "Uygulama",
        id = "Aplikasi", ko = "애플리케이션"
    ),
    "Plateforme Multi-Plateformes • © H.A Gaming Pro" to langEntry(
        en = "Multi-Platform Gaming Hub • © H.A Gaming Pro", es = "Plataforma Multiplataforma • © H.A Gaming Pro",
        pt = "Plataforma Multiplataforma • © H.A Gaming Pro", ar = "منصة ألعاب متعددة المنصات • © H.A Gaming Pro",
        de = "Multi-Plattform Gaming • © H.A Gaming Pro", zh = "全平台游戏中心 • © H.A Gaming Pro",
        ru = "Мультиплатформенный хаб • © H.A Gaming Pro", ja = "マルチプラットフォーム • © H.A Gaming Pro",
        it = "Piattaforma Multipiattaforma • © H.A Gaming Pro", ha = "Dandalin Wasanni • © H.A Gaming Pro",
        hi = "मल्टी-प्लेटफ़ॉर्म गेमिंग • © H.A Gaming Pro", tr = "Çoklu Platform • © H.A Gaming Pro",
        id = "Platform Multi-Platform • © H.A Gaming Pro", ko = "멀티 플랫폼 • © H.A Gaming Pro"
    ),
    "Anonyme" to langEntry(
        en = "Guest", es = "Anónimo", pt = "Anônimo", ar = "زائر", de = "Gast", zh = "匿名",
        ru = "Гость", ja = "匿名", it = "Ospite", ha = "Baƙo", hi = "अतिथि", tr = "Anonim", id = "Tamu", ko = "익명"
    ),
    "Pause" to langEntry(
        en = "Paused", es = "Pausa", pt = "Pausa", ar = "متوقف", de = "Pause", zh = "暂停",
        ru = "Пауза", ja = "停止", it = "Pausa", ha = "Tsaya", hi = "रुका", tr = "Duraklatıldı", id = "Jeda", ko = "일시정지"
    ),
    "tours" to langEntry(
        en = "spins", es = "giros", pt = "giros", ar = "دورات", de = "Drehs", zh = "次",
        ru = "вращ.", ja = "回", it = "giri", ha = "juyi", hi = "स्पिन", tr = "çevirme", id = "putaran", ko = "회"
    ),
    "jeux" to langEntry(
        en = "games", es = "juegos", pt = "jogos", ar = "ألعاب", de = "Spiele", zh = "款游戏",
        ru = "игр", ja = "ゲーム", it = "giochi", ha = "wasanni", hi = "गेम्स", tr = "oyun", id = "game", ko = "게임"
    ),
    "Fermer" to langEntry(
        en = "Close", es = "Cerrar", pt = "Fechar", ar = "إغلاق", de = "Schließen", zh = "关闭",
        ru = "Закрыть", ja = "閉じる", it = "Chiudi", ha = "Rufe", hi = "बंद करें", tr = "Kapat", id = "Tutup", ko = "닫기"
    ),
    "Enregistrer" to langEntry(
        en = "Save", es = "Guardar", pt = "Salvar", ar = "حفظ", de = "Speichern", zh = "保存",
        ru = "Сохранить", ja = "保存", it = "Salva", ha = "Ajiye", hi = "सहेजें", tr = "Kaydet", id = "Simpan", ko = "저장"
    ),
    "Connecté" to langEntry(
        en = "Connected", es = "Conectado", pt = "Conectado", ar = "متصل", de = "Verbunden", zh = "已连接",
        ru = "Подключено", ja = "接続済み", it = "Connesso", ha = "An haɗa", hi = "जुड़ा हुआ", tr = "Bağlı", id = "Terhubung", ko = "연결됨"
    ),
    "Disponible" to langEntry(
        en = "Available", es = "Disponible", pt = "Disponível", ar = "متاح", de = "Verfügbar", zh = "可用",
        ru = "Доступно", ja = "利用可能", it = "Disponibile", ha = "Akwai", hi = "उपलब्ध", tr = "Kullanılabilir", id = "Tersedia", ko = "사용 가능"
    ),

    // Welcome Push Notification
    "Bienvenue sur H.A Gaming Pro !" to langEntry(
        en = "Welcome to H.A Gaming Pro!", es = "¡Bienvenido a H.A Gaming Pro!", pt = "Bem-vindo ao H.A Gaming Pro!",
        ar = "مرحباً بك في H.A Gaming Pro!", de = "Willkommen bei H.A Gaming Pro!", zh = "欢迎来到 H.A Gaming Pro！",
        ru = "Добро пожаловать в H.A Gaming Pro!", ja = "H.A Gaming Pro へようこそ！", it = "Benvenuto in H.A Gaming Pro!",
        ha = "Barka da zuwa H.A Gaming Pro!", hi = "H.A Gaming Pro में आपका स्वागत है!", tr = "H.A Gaming Pro'ya hoş geldiniz!",
        id = "Selamat datang di H.A Gaming Pro!", ko = "H.A Gaming Pro에 오신 것을 환영합니다!"
    ),
    "Ravi de t'accueillir ! Découvre nos jeux multi-plateformes, tutoriels 60 FPS et cadeaux VIP." to langEntry(
        en = "Glad you're here! Explore multi-platform games, 60 FPS guides, and VIP rewards.",
        es = "¡Qué alegría tenerte! Descubre juegos multiplataforma, guías 60 FPS y premios VIP.",
        pt = "Que bom ter você aqui! Descubra jogos multiplataforma, guias 60 FPS e prêmios VIP.",
        ar = "سعداء بانضمامك! اكتشف الألعاب المتعددة المنصات وشروحات 60 إطاراً وهدايا VIP.",
        de = "Schön, dass du da bist! Entdecke Multi-Plattform-Spiele, 60-FPS-Guides und VIP-Boni.",
        zh = "很高兴见到你！探索跨平台游戏、60 帧教程以及 VIP 专属好礼。",
        ru = "Рады видеть вас! Открывайте игры для разных платформ, гайды 60 FPS и VIP-подарки.",
        ja = "ようこそ！マルチプラットフォームゲーム、60FPSガイド、VIP特典をお楽しみください。",
        it = "Felici di averti qui! Scopri giochi multipiattaforma, guide 60 FPS e premi VIP.",
        ha = "Muna farin cikin zuwanka! Bincika wasanni, koyarwar 60 FPS da kyaututtukan VIP.",
        hi = "आपका स्वागत है! मल्टी-प्लेटफ़ॉर्म गेम्स, 60 FPS गाइड और VIP इनाम देखें।",
        tr = "Hoş geldin! Çoklu platform oyunları, 60 FPS rehberleri ve VIP ödülleri keşfet.",
        id = "Senang menyambutmu! Jelajahi game multi-platform, panduan 60 FPS, dan hadiah VIP.",
        ko = "방문을 환영합니다! 멀티 플랫폼 게임, 60 FPS 가이드 및 VIP 혜택을 만나보세요."
    ),

    // Mini-Games & Action/Combat
    "Mini-Jeux & Quiz Gaming" to langEntry(
        en = "Mini-Games & Gaming Quiz", es = "Minijuegos y Quiz Gaming", pt = "Minijogos e Quiz Gaming",
        ar = "ألعاب مصغرة واختبار الألعاب", de = "Minispiele & Gaming-Quiz", zh = "小游戏与游戏问答",
        ru = "Мини-игры и викторина", ja = "ミニゲーム＆ゲームクイズ", it = "Minigiochi e Quiz Gaming",
        ha = "Ƙananan Wasanni da Tambayoyi", hi = "मिनी-गेम्स और गेमिंग क्विज़", tr = "Mini Oyunlar ve Test",
        id = "Mini-Game & Kuis Gaming", ko = "미니게임 & 게이밍 퀴즈"
    ),
    "7 mini-jeux hors ligne dont Action & Combat intégrés" to langEntry(
        en = "7 offline mini-games including Action & Combat", es = "7 minijuegos sin conexión incluidos Acción y Combate",
        pt = "7 minijogos offline incluindo Ação e Combate", ar = "7 ألعاب مصغرة أوفلاين تشمل الأكشن والقتال",
        de = "7 Offline-Minispiele inkl. Action & Kampf", zh = "内置 7 款离线小游戏（含动作与格斗）",
        ru = "7 офлайн мини-игр, включая экшен и бои", ja = "アクション＆バトルを含む7つのオフラインゲーム",
        it = "7 minigiochi offline tra cui Azione e Combattimento", ha = "Ƙananan wasanni 7 ba intanet har da Faɗa",
        hi = "एक्शन और कॉम्बैट सहित 7 ऑफ़लाइन मिनी-गेम", tr = "Aksiyon ve Dövüş dahil 7 çevrimdışı mini oyun",
        id = "7 mini-game offline termasuk Aksi & Pertarungan", ko = "액션 및 격투 포함 7가지 오프라인 미니게임"
    ),
    "Cyber Combat Arena" to langEntry(
        en = "Cyber Combat Arena", es = "Arena de Combate Cyber", pt = "Arena de Combate Cyber",
        ar = "ساحة القتال السيبرانية", de = "Cyber-Kampfarena", zh = "赛博格斗竞技场",
        ru = "Кибер-боевая арена", ja = "サイバーコンバットアリーナ", it = "Arena Cyber Combat",
        ha = "Filin Faɗa na Cyber", hi = "साइबर कॉम्बैट एरिना", tr = "Siber Dövüş Arenası",
        id = "Arena Pertarungan Siber", ko = "사이버 컴뱃 아레나"
    ),
    "Duel RPG tactique : affronte 3 boss avec combos, garde et furie ultime" to langEntry(
        en = "Tactical RPG duel: defeat 3 bosses with combos, guard & ultimate fury",
        es = "Duelo RPG táctico: vence a 3 jefes con combos, guardia y furia",
        pt = "Duelo RPG tático: derrote 3 chefes com combos, defesa e fúria",
        ar = "مبارزة قتالية تكتيكية: اهزم 3 زعماء بالضربات المتتالية والدفاع",
        de = "Taktisches Kampfduell: Besiege 3 Bosse mit Combos & Ultimates",
        zh = "战术动作格斗：连击、格挡与终极大招挑战 3 大 Boss",
        ru = "Тактический бой: победи 3 боссов комбо-ударами и ультой",
        ja = "タクティカルバトル：コンボとガード、必殺技で3体のボスを倒せ",
        it = "Duello RPG tattico: sconfiggi 3 boss con combo, parata e furia",
        ha = "Faɗan RPG: ci boss 3 da dabarun kai hari da kare kai",
        hi = "रणनीतिक कॉम्बैट द्वंद्व: कॉम्बो और अल्टीमेट से 3 बॉस हराएं",
        tr = "Taktiksel dövüş: kombo ve savunma ile 3 boss'u yen",
        id = "Duel RPG taktis: kalahkan 3 bos dengan kombo, bertahan & jurus pamungkas",
        ko = "전술 액션 결투: 콤보, 가드, 궁극기로 3명의 보스를 처치하세요"
    ),
    "Action Boss Blitz" to langEntry(
        en = "Action Boss Blitz", es = "Acción Boss Blitz", pt = "Ação Boss Blitz",
        ar = "هجوم الأكشن السريع", de = "Action Boss Blitz", zh = "动作快打突袭",
        ru = "Экшен Блиц-Атака", ja = "アクションボスブリッツ", it = "Action Boss Blitz",
        ha = "Harin Action Boss Blitz", hi = "एक्शन बॉस ब्लिट्ज़", tr = "Aksiyon Boss Baskını",
        id = "Serangan Aksi Bos", ko = "액션 보스 블리츠"
    ),
    "Frappe les ennemis en 25s, esquive les pièges rouges et enchaîne les combos" to langEntry(
        en = "Slash enemies in 25s, dodge red traps & build huge combos",
        es = "Ataca enemigos en 25s, esquiva trampas rojas y encadena combos",
        pt = "Acerte inimigos em 25s, desvie de armadilhas e faça combos",
        ar = "اضرب الأعداء في 25 ثانية وتجنب الفخاخ الحمراء لمضاعفة النقاط",
        de = "Triff Gegner in 25s, weiche roten Fallen aus & baue Combos",
        zh = "25 秒动作连击：击倒敌兵、躲避红色陷阱并叠加连招倍率",
        ru = "Бей врагов за 25с, избегай красных ловушек и копи комбо",
        ja = "25秒以内に敵を撃破！赤いトラップを避けてコンボを繋げ",
        it = "Colpisci i nemici in 25s, evita le trappole rosse e fai combo",
        ha = "Kai wa abokan gaba hari cikin sakan 25 ka guji tarko",
        hi = "25 सेकंड में दुश्मनों पर प्रहार करें, लाल जाल से बचें और कॉम्बो बनाएं",
        tr = "25 saniyede düşmanlara vur, kırmızı tuzaklardan kaç ve kombo yap",
        id = "Tebas musuh dalam 25 detik, hindari jebakan merah & rangkai kombo",
        ko = "25초 동안 적을 베고 붉은 함정을 피해 콤보를 쌓으세요"
    ),
    "Duel Réflexe Samurai" to langEntry(
        en = "Samurai Reflex Duel", es = "Duelo Reflejo Samurái", pt = "Duelo Reflexo Samurai",
        ar = "مبارزة الساموراي السريعة", de = "Samurai-Reflexduell", zh = "武士拔刀对决",
        ru = "Самурайская дуэль", ja = "サムライ居合バトル", it = "Duello Riflessi Samurai",
        ha = "Gasar Takobin Samurai", hi = "समुराई रिफ्लेक्स द्वंद्व", tr = "Samuray Refleks Düellosu",
        id = "Duel Refleks Samurai", ko = "사무라이 리플렉스 결투"
    ),
    "5 manches de combat au sabre : dégaine exactement au signal FRAPPE !" to langEntry(
        en = "5 sword combat rounds: strike the instant STRIKE! appears",
        es = "5 rondas de combate con espada: ataca al ver ¡GOLPEA!",
        pt = "5 rodadas de combate com espada: ataque no sinal GOLPE!",
        ar = "5 جولات مبارزة بالسيف: اضرب فور ظهور إشارة الهجوم!",
        de = "5 Schwertkampf-Runden: Schlage exakt beim Signal zu!",
        zh = "5 回合拔刀剑斗：看准“出招！”信号瞬间反击制胜",
        ru = "5 раундов боя на мечах: ударь точно по сигналу!",
        ja = "剣戟5本勝負：「斬！」の合図で最速の一閃を放て",
        it = "5 round di combattimento: colpisci al segnale COLPISCI!",
        ha = "Zagaye 5 na faɗan takobi: buga da zarar alamar ta fito",
        hi = "5 तलवारबाज़ी राउंड: संकेत दिखते ही तुरंत प्रहार करें!",
        tr = "5 kılıç düellosu raundu: VUR! sinyali anında hamle yap",
        id = "5 ronde duel pedang: tebas tepat saat sinyal SERANG! muncul",
        ko = "검술 대결 5라운드: 공격 신호가 뜨는 순간 가장 빠르게 베세요!"
    ),
    "Mot de passe :" to langEntry(
        en = "Password:", es = "Contraseña:", pt = "Senha:", ar = "كلمة المرور:", de = "Passwort:", zh = "解压密码：",
        ru = "Пароль:", ja = "パスワード：", it = "Password:", ha = "Kalmar sirri:", hi = "पासवर्ड:", tr = "Şifre:",
        id = "Kata sandi:", ko = "비밀번호:"
    ),
    "Copier" to langEntry(
        en = "Copy", es = "Copiar", pt = "Copiar", ar = "نسخ", de = "Kopieren", zh = "复制",
        ru = "Копировать", ja = "コピー", it = "Copia", ha = "Kwafa", hi = "कॉपी करें", tr = "Kopyala", id = "Salin", ko = "복사"
    ),
    "Mot de passe copié !" to langEntry(
        en = "Password copied!", es = "¡Contraseña copiada!", pt = "Senha copiada!", ar = "تم نسخ كلمة المرور!",
        de = "Passwort kopiert!", zh = "密码已复制！", ru = "Пароль скопирован!", ja = "パスワードをコピーしました！",
        it = "Password copiata!", ha = "An kwafi kalmar sirri!", hi = "पासवर्ड कॉपी हो गया!", tr = "Şifre kopyalandı!",
        id = "Kata sandi disalin!", ko = "비밀번호가 복사되었습니다!"
    ),
    "Réseaux sociaux" to langEntry(
        en = "Social Networks", es = "Redes Sociales", pt = "Redes Sociais", ar = "شبكات التواصل الاجتماعي",
        de = "Soziale Netzwerke", zh = "官方社交平台", ru = "Социальные сети", ja = "公式SNS", it = "Social Network",
        ha = "Shafukan Sada Zumunta", hi = "सोशल मीडिया", tr = "Sosyal Ağlar", id = "Media Sosial", ko = "소셜 네트워크"
    ),
    "Partager l'application" to langEntry(
        en = "Share the app", es = "Compartir la app", pt = "Compartilhar app", ar = "مشاركة التطبيق",
        de = "App teilen", zh = "分享应用", ru = "Поделиться приложением", ja = "アプリを共有", it = "Condividi l'app",
        ha = "Raba manhaja", hi = "ऐप शेयर करें", tr = "Uygulamayı paylaş", id = "Bagikan aplikasi", ko = "앱 공유하기"
    ),
    "Évaluer l'application" to langEntry(
        en = "Rate the app", es = "Calificar la app", pt = "Avaliar o app", ar = "تقييم التطبيق",
        de = "App bewerten", zh = "评价应用", ru = "Оценить приложение", ja = "アプリを評価", it = "Valuta l'app",
        ha = "Yaba manhaja", hi = "ऐप को रेट करें", tr = "Uygulamayı değerlendir", id = "Beri nilai aplikasi", ko = "앱 평가하기"
    ),
    "Votre avis sur H.A Gaming Pro" to langEntry(
        en = "Your review of H.A Gaming Pro", es = "Tu opinión sobre H.A Gaming Pro", pt = "Sua avaliação do H.A Gaming Pro",
        ar = "تقييمك لتطبيق H.A Gaming Pro", de = "Deine Bewertung für H.A Gaming Pro", zh = "为 H.A Gaming Pro 评分",
        ru = "Ваш отзыв о H.A Gaming Pro", ja = "H.A Gaming Pro の評価", it = "La tua valutazione di H.A Gaming Pro",
        ha = "Ra'ayinka kan H.A Gaming Pro", hi = "H.A Gaming Pro पर आपकी राय", tr = "H.A Gaming Pro Değerlendirmen",
        id = "Ulasanmu tentang H.A Gaming Pro", ko = "H.A Gaming Pro 평가하기"
    ),
    "Envoyer la note" to langEntry(
        en = "Submit rating", es = "Enviar calificación", pt = "Enviar avaliação", ar = "إرسال التقييم",
        de = "Bewertung senden", zh = "提交评分", ru = "Отправить оценку", ja = "評価を送信", it = "Invia valutazione",
        ha = "Aika maki", hi = "रेटिंग भेजें", tr = "Puanı gönder", id = "Kirim penilaian", ko = "평가 제출"
    ),
    "Noter sur Google Play" to langEntry(
        en = "Rate on Google Play", es = "Calificar en Google Play", pt = "Avaliar no Google Play", ar = "التقييم على Google Play",
        de = "Auf Google Play bewerten", zh = "前往 Google Play 评分", ru = "Оценить в Google Play", ja = "Google Playで評価",
        it = "Valuta su Google Play", ha = "Yaba a Google Play", hi = "Google Play पर रेट करें", tr = "Google Play'de değerlendir",
        id = "Nilai di Google Play", ko = "Google Play에서 평가"
    ),
    "Commentaires & Discussions" to langEntry(
        en = "Comments & Discussions", es = "Comentarios y Discusiones", pt = "Comentários e Discussões",
        ar = "التعليقات والنقاشات", de = "Kommentare & Diskussionen", zh = "社区评论与讨论", ru = "Комментарии и обсуждения",
        ja = "コメント＆ディスカッション", it = "Commenti e Discussioni", ha = "Sharhi da Tattaunawa", hi = "टिप्पणियाँ और चर्चा",
        tr = "Yorumlar ve Tartışmalar", id = "Komentar & Diskusi", ko = "댓글 및 토론"
    ),
    "Annonces Officielles" to langEntry(
        en = "Official Announcements", es = "Anuncios Oficiales", pt = "Anúncios Oficiais", ar = "الإعلانات الرسمية",
        de = "Offizielle Ankündigungen", zh = "官方公告", ru = "Официальные объявления", ja = "公式お知らせ", it = "Annunci Ufficiali",
        ha = "Sanarwar Hukuma", hi = "आधिकारिक घोषणाएँ", tr = "Resmi Duyurular", id = "Pengumuman Resmi", ko = "공식 공지사항"
    ),
    "Contact avec Administrateur" to langEntry(
        en = "Contact Administrator", es = "Contactar Administrador", pt = "Contato com Administrador",
        ar = "التواصل مع المدير", de = "Administrator kontaktieren", zh = "联系管理员", ru = "Связаться с администратором",
        ja = "管理者へのお問い合わせ", it = "Contatta Amministratore", ha = "Tuntuɓi Shugaba", hi = "एडमिन से संपर्क करें",
        tr = "Yönetici ile İletişim", id = "Hubungi Administrator", ko = "관리자 문의"
    ),
    "Réservé aux membres" to langEntry(
        en = "Members only", es = "Solo para miembros", pt = "Apenas para membros", ar = "حصري للأعضاء",
        de = "Nur für Mitglieder", zh = "仅限会员", ru = "Только для участников", ja = "メンバー限定", it = "Riservato ai membri",
        ha = "Na mambobi ne kawai", hi = "केवल सदस्यों के लिए", tr = "Üyelere özel", id = "Khusus anggota", ko = "회원 전용"
    ),
    "Réservé aux membres VIP" to langEntry(
        en = "VIP members only", es = "Solo para miembros VIP", pt = "Exclusivo para VIP", ar = "حصري لأعضاء VIP",
        de = "Nur für VIP-Mitglieder", zh = "VIP 会员专属", ru = "Только для VIP-участников", ja = "VIPメンバー限定",
        it = "Riservato ai membri VIP", ha = "Na VIP ne kawai", hi = "केवल VIP सदस्यों के लिए", tr = "VIP üyelere özel",
        id = "Khusus anggota VIP", ko = "VIP 회원 전용"
    ),
    "Menu Forum" to langEntry(
        en = "Forum Menu", es = "Menú del Foro", pt = "Menu do Fórum", ar = "قائمة المنتدى", de = "Forum-Menü", zh = "论坛菜单",
        ru = "Меню форума", ja = "フォーラムメニュー", it = "Menu Forum", ha = "Menu na Dandali", hi = "फ़ोरम मेनू",
        tr = "Forum Menüsü", id = "Menu Forum", ko = "포럼 메뉴"
    ),
    "Turbo Neon Racing" to langEntry(
        en = "Turbo Neon Racing", es = "Turbo Neon Racing", pt = "Turbo Neon Racing", ar = "سباق تيربو نيون",
        de = "Turbo Neon Racing", zh = "极速霓虹赛车", ru = "Турбо Неон Гонки", ja = "ターボネオンレーシング",
        it = "Turbo Neon Racing", ha = "Gasar Motar Turbo", hi = "टर्बो नियॉन रेसिंग", tr = "Turbo Neon Yarış",
        id = "Balap Turbo Neon", ko = "터보 네온 레이싱"
    ),
    "Course 3 voies à pleine vitesse : esquive les bolides et active le Nitro" to langEntry(
        en = "High-speed 3-lane race: dodge traffic cars & fire Nitro", es = "Carrera de 3 carriles: esquiva autos y activa Nitro",
        pt = "Corrida em 3 pistas: desvie dos carros e ative o Nitro", ar = "سباق سريع من 3 مسارات: تفادَ السيارات وأطلق النيترو",
        de = "3-Spuren-Rennen: Weiche Autos aus & zünde Nitro", zh = "三车道极速狂飙：闪避车流并开启氮气加速",
        ru = "Гонка по 3 полосам: уклоняйся от машин и жми Нитро", ja = "3車線ハイスピードレース：車を避けてニトロ加速",
        it = "Corsa a 3 corsie: schiva le auto e attiva il Nitro", ha = "Tsere kan hanya 3: kauce wa motoci ka kunna Nitro",
        hi = "तेज़ 3-लेन रेस: कारों से बचें और नाइट्रो चालू करें", tr = "3 şeritli hızlı yarış: araçlardan kaç ve Nitro bas",
        id = "Balapan 3 jalur cepat: hindari mobil & nyalakan Nitro", ko = "3차선 고속 레이싱: 차량을 피하고 니트로를 발동하세요"
    ),
    "Shadow Street Fighter" to langEntry(
        en = "Shadow Street Fighter", es = "Shadow Street Fighter", pt = "Shadow Street Fighter", ar = "مقاتل الشوارع",
        de = "Shadow Street Fighter", zh = "暗影街头霸王", ru = "Уличный боец тени", ja = "シャドウストリートファイター",
        it = "Shadow Street Fighter", ha = "Mayaƙin Titi", hi = "शैडो स्ट्रीट फाइटर", tr = "Gölge Sokak Dövüşçüsü",
        id = "Petarung Jalanan Bayangan", ko = "섀도우 스트리트 파이터"
    ),
    "Combat de rue en 3 rounds : Jab, Uppercut, Esquive & Coup Spécial" to langEntry(
        en = "3-round street fight: Jab, Uppercut, Dodge & Special Move", es = "Pelea callejera 3 rondas: Jab, Uppercut, Esquiva y Especial",
        pt = "Luta de rua em 3 rounds: Jab, Gancho, Esquiva e Especial", ar = "قتال شوارع من 3 جولات: لكمات سريعة ومراوغة وضربة قاضية",
        de = "3-Runden-Straßenkampf: Jab, Uppercut, Ausweichen & Spezial", zh = "3 回合街头格斗：刺拳、升龙拳、闪避与必杀技",
        ru = "Уличный бой в 3 раунда: джеб, апперкот, уклон и суперудар", ja = "3ラウンド格闘：ジャブ、アッパー、回避、必殺技",
        it = "Combattimento a 3 round: Jab, Montante, Schivata e Speciale", ha = "Faɗa zagaye 3: Naushi, Karewa da Motsi na Musamman",
        hi = "3-राउंड स्ट्रीट फाइट: जैब, अपरकट, चकमा और स्पेशल मूव", tr = "3 raunt sokak dövüşü: Yumruk, Aparkat, Kaçış ve Özel",
        id = "Pertarungan jalanan 3 ronde: Jab, Uppercut, Hindar & Jurus", ko = "3라운드 거리 격투: 잽, 어퍼컷, 회피 및 필살기"
    ),
    "Nitro Moto Combat GP" to langEntry(
        en = "Nitro Moto Combat GP", es = "Nitro Moto Combat GP", pt = "Nitro Moto Combat GP", ar = "سباق وقتال الدراجات نيترو",
        de = "Nitro Moto Combat GP", zh = "氮气摩托格斗大奖赛", ru = "Нитро Мото Комбат ГП", ja = "ニトロモトコンバットGP",
        it = "Nitro Moto Combat GP", ha = "Tsere da Faɗan Babur", hi = "नाइट्रो मोटो कॉम्बैट जीपी", tr = "Nitro Moto Dövüş GP",
        id = "Balap Tempur Motor Nitro", ko = "니트로 모토 컴뱃 GP"
    ),
    "Course moto combat : change de voie, frappe les rivaux et prends les turbos" to langEntry(
        en = "Combat bike race: switch lanes, smash rivals & grab turbo boosts",
        es = "Carrera de motos con combate: golpea rivales y toma turbos",
        pt = "Corrida combate de moto: derrube rivais e pegue turbos",
        ar = "سباق دراجات قتالي: غيّر المسار واضرب المنافسين والتقط التيربو",
        de = "Kampf-Motorradrennen: Spur wechseln, Gegner treffen & Turbos sammeln",
        zh = "摩托飞车格斗：变道超车、击退对手并拾取加速道具",
        ru = "Мото-бой на трассе: меняй полосы, сбивай соперников и бери турбо",
        ja = "バトルバイクレース：車線変更してライバルを撃退しターボ獲得",
        it = "Corsa moto da combattimento: colpisci i rivali e prendi i turbo",
        ha = "Tsere da dukan abokan gasa akan babur tare da turbo",
        hi = "कॉम्बैट बाइक रेस: लेन बदलें, प्रतिद्वंद्वियों को हराएं और टर्बो लें",
        tr = "Dövüşlü motor yarışı: rakiplere vur ve turbo kap",
        id = "Balap motor tempur: pindah jalur, hajar lawan & ambil turbo",
        ko = "전투 바이크 레이싱: 차선을 변경하며 라이벌을 제압하고 터보를 획득하세요"
    )
)

internal fun lookupExtraTranslation(frText: String, lang: AppLanguage): String? =
    UI_TRANSLATIONS_EXTRA[frText]?.get(lang)
