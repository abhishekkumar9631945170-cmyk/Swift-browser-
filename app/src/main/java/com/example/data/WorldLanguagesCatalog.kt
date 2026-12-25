package com.example.data

import androidx.compose.ui.graphics.Color
import java.util.Locale

data class WorldLanguage(
    val name: String,
    val nativeLabel: String,
    val localeTag: String,
    val flag: String,
    val scriptIcon: String,
    val region: String,
    val accentHex: Long,
) {
    val accentColor: Color
        get() = Color(accentHex)
}

val WorldLanguageRegions = listOf(
    "All",
    "India",
    "Asia",
    "Europe",
    "Middle East",
    "Africa",
    "Americas",
    "Pacific",
)

val AllWorldLanguages: List<WorldLanguage> = listOf(
    // ---- Popular & India (All 22 Scheduled + Regional) ----
    WorldLanguage("English", "English", "en-US", "🌐", "A", "Americas", 0xFF0F62FE),
    WorldLanguage("Hindi", "हिन्दी", "hi-IN", "🇮🇳", "अ", "India", 0xFFEA580C),
    WorldLanguage("Hinglish", "Hinglish", "en-IN", "🇮🇳", "Hi", "India", 0xFF2563EB),
    WorldLanguage("Bengali", "বাংলা", "bn-IN", "🇮🇳", "ব", "India", 0xFF0D9488),
    WorldLanguage("Telugu", "తెలుగు", "te-IN", "🇮🇳", "తె", "India", 0xFF7C3AED),
    WorldLanguage("Marathi", "मराठी", "mr-IN", "🇮🇳", "म", "India", 0xFFD97706),
    WorldLanguage("Tamil", "தமிழ்", "ta-IN", "🇮🇳", "த", "India", 0xFFDC2626),
    WorldLanguage("Urdu", "اردو", "ur-PK", "🇵🇰", "ع", "India", 0xFF15803D),
    WorldLanguage("Gujarati", "ગુજરાતી", "gu-IN", "🇮🇳", "ગ", "India", 0xFF0284C7),
    WorldLanguage("Kannada", "ಕನ್ನಡ", "kn-IN", "🇮🇳", "ಕ", "India", 0xFFC026D3),
    WorldLanguage("Malayalam", "മലയാളം", "ml-IN", "🇮🇳", "മ", "India", 0xFF059669),
    WorldLanguage("Odia", "ଓଡ଼ିଆ", "or-IN", "🇮🇳", "ଓ", "India", 0xFFE11D48),
    WorldLanguage("Punjabi", "ਪੰਜਾਬੀ", "pa-IN", "🇮🇳", "ਪ", "India", 0xFFF59E0B),
    WorldLanguage("Assamese", "অসমীয়া", "as-IN", "🇮🇳", "অ", "India", 0xFF16A34A),
    WorldLanguage("Maithili", "मैथिली", "mai-IN", "🇮🇳", "मै", "India", 0xFF4F46E5),
    WorldLanguage("Sanskrit", "संस्कृतम्", "sa-IN", "🇮🇳", "ॐ", "India", 0xFFB45309),
    WorldLanguage("Nepali", "नेपाली", "ne-NP", "🇳🇵", "ने", "India", 0xFFBE123C),
    WorldLanguage("Bhojpuri", "भोजपुरी", "bho-IN", "🇮🇳", "भो", "India", 0xFFEA580C),
    WorldLanguage("Rajasthani", "राजस्थानी", "raj-IN", "🇮🇳", "रा", "India", 0xFFD97706),
    WorldLanguage("Haryanvi", "हरियाणवी", "bgc-IN", "🇮🇳", "ह", "India", 0xFF0891B2),
    WorldLanguage("Chhattisgarhi", "छत्तीसगढ़ी", "hne-IN", "🇮🇳", "छ", "India", 0xFF65A30D),
    WorldLanguage("Konkani", "कोंकणी", "kok-IN", "🇮🇳", "कों", "India", 0xFF0284C7),
    WorldLanguage("Kashmiri", "کٲشُر", "ks-IN", "🇮🇳", "ک", "India", 0xFF475569),
    WorldLanguage("Sindhi", "سنڌي", "sd-IN", "🇮🇳", "س", "India", 0xFF0E7490),
    WorldLanguage("Dogri", "डोगरी", "doi-IN", "🇮🇳", "डो", "India", 0xFF9333EA),
    WorldLanguage("Manipuri", "মৈতৈলোন্", "mni-IN", "🇮🇳", "মৈ", "India", 0xFF0D9488),
    WorldLanguage("Bodo", "बड़ो", "brx-IN", "🇮🇳", "ब", "India", 0xFF2563EB),
    WorldLanguage("Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "sat-IN", "🇮🇳", "ᱥ", "India", 0xFFB91C1C),

    // ---- Asia ----
    WorldLanguage("Chinese", "中文 (简体)", "zh-CN", "🇨🇳", "中", "Asia", 0xFFDC2626),
    WorldLanguage("Traditional Chinese", "繁體中文", "zh-TW", "🇹🇼", "繁", "Asia", 0xFFBE123C),
    WorldLanguage("Japanese", "日本語", "ja-JP", "🇯🇵", "あ", "Asia", 0xFFE11D48),
    WorldLanguage("Korean", "한국어", "ko-KR", "🇰🇷", "한", "Asia", 0xFF2563EB),
    WorldLanguage("Indonesian", "Bahasa Indonesia", "id-ID", "🇮🇩", "Id", "Asia", 0xFFDC2626),
    WorldLanguage("Malay", "Bahasa Melayu", "ms-MY", "🇲🇾", "Ms", "Asia", 0xFF0F62FE),
    WorldLanguage("Thai", "ไทย", "th-TH", "🇹🇭", "ไ", "Asia", 0xFF7C3AED),
    WorldLanguage("Vietnamese", "Tiếng Việt", "vi-VN", "🇻🇳", "Vi", "Asia", 0xFFEF4444),
    WorldLanguage("Filipino", "Tagalog / Filipino", "fil-PH", "🇵🇭", "Ph", "Asia", 0xFF2563EB),
    WorldLanguage("Burmese", "မြန်မာ", "my-MM", "🇲🇲", "မ", "Asia", 0xFFCA8A04),
    WorldLanguage("Khmer", "ខ្មែរ", "km-KH", "🇰🇭", "ខ", "Asia", 0xFF0369A1),
    WorldLanguage("Lao", "ລາວ", "lo-LA", "🇱🇦", "ລ", "Asia", 0xFF1D4ED8),
    WorldLanguage("Sinhala", "සිංහල", "si-LK", "🇱🇰", "සි", "Asia", 0xFFD97706),
    WorldLanguage("Pashto", "پښتو", "ps-AF", "🇦🇫", "پ", "Asia", 0xFF15803D),
    WorldLanguage("Kazakh", "Қазақ тілі", "kk-KZ", "🇰🇿", "Қ", "Asia", 0xFF0284C7),
    WorldLanguage("Uzbek", "Oʻzbekcha", "uz-UZ", "🇺🇿", "Uz", "Asia", 0xFF0891B2),
    WorldLanguage("Mongolian", "Монгол", "mn-MN", "🇲🇳", "М", "Asia", 0xFF1E40AF),
    WorldLanguage("Tibetan", "བོད་སྐད", "bo-CN", "🏔️", "བ", "Asia", 0xFFB45309),
    WorldLanguage("Cebuano", "Binisaya", "ceb-PH", "🇵🇭", "Cb", "Asia", 0xFF0284C7),
    WorldLanguage("Javanese", "Basa Jawa", "jv-ID", "🇮🇩", "Jv", "Asia", 0xFF9A3412),
    WorldLanguage("Sundanese", "Basa Sunda", "su-ID", "🇮🇩", "Su", "Asia", 0xFF15803D),

    // ---- Europe ----
    WorldLanguage("Spanish", "Español", "es-ES", "🇪🇸", "Ñ", "Europe", 0xFFDC2626),
    WorldLanguage("French", "Français", "fr-FR", "🇫🇷", "Fr", "Europe", 0xFF1D4ED8),
    WorldLanguage("German", "Deutsch", "de-DE", "🇩🇪", "Ä", "Europe", 0xFFB45309),
    WorldLanguage("Italian", "Italiano", "it-IT", "🇮🇹", "It", "Europe", 0xFF15803D),
    WorldLanguage("Portuguese", "Português", "pt-PT", "🇵🇹", "Pt", "Europe", 0xFF047857),
    WorldLanguage("Russian", "Русский", "ru-RU", "🇷🇺", "Я", "Europe", 0xFF2563EB),
    WorldLanguage("Dutch", "Nederlands", "nl-NL", "🇳🇱", "Nl", "Europe", 0xFFEA580C),
    WorldLanguage("Polish", "Polski", "pl-PL", "🇵🇱", "Ł", "Europe", 0xFFBE123C),
    WorldLanguage("Ukrainian", "Українська", "uk-UA", "🇺🇦", "Ї", "Europe", 0xFF0284C7),
    WorldLanguage("Greek", "Ελληνικά", "el-GR", "🇬🇷", "Ω", "Europe", 0xFF0369A1),
    WorldLanguage("Czech", "Čeština", "cs-CZ", "🇨🇿", "Č", "Europe", 0xFF1D4ED8),
    WorldLanguage("Romanian", "Română", "ro-RO", "🇷🇴", "Ro", "Europe", 0xFFCA8A04),
    WorldLanguage("Hungarian", "Magyar", "hu-HU", "🇭🇺", "Hu", "Europe", 0xFF15803D),
    WorldLanguage("Swedish", "Svenska", "sv-SE", "🇸🇪", "Å", "Europe", 0xFF0284C7),
    WorldLanguage("Norwegian", "Norsk", "nb-NO", "🇳🇴", "Ø", "Europe", 0xFF1E3A8A),
    WorldLanguage("Danish", "Dansk", "da-DK", "🇩🇰", "Æ", "Europe", 0xFFDC2626),
    WorldLanguage("Finnish", "Suomi", "fi-FI", "🇫🇮", "Fi", "Europe", 0xFF1D4ED8),
    WorldLanguage("Slovak", "Slovenčina", "sk-SK", "🇸🇰", "Sk", "Europe", 0xFF2563EB),
    WorldLanguage("Bulgarian", "Български", "bg-BG", "🇧🇬", "Б", "Europe", 0xFF16A34A),
    WorldLanguage("Croatian", "Hrvatski", "hr-HR", "🇭🇷", "Hr", "Europe", 0xFFE11D48),
    WorldLanguage("Serbian", "Српски", "sr-RS", "🇷🇸", "С", "Europe", 0xFF1D4ED8),
    WorldLanguage("Slovenian", "Slovenščina", "sl-SI", "🇸🇮", "Sl", "Europe", 0xFF0EA5E9),
    WorldLanguage("Lithuanian", "Lietuvių", "lt-LT", "🇱🇹", "Lt", "Europe", 0xFFCA8A04),
    WorldLanguage("Latvian", "Latviešu", "lv-LV", "🇱🇻", "Lv", "Europe", 0xFF9F1239),
    WorldLanguage("Estonian", "Eesti", "et-EE", "🇪🇪", "Et", "Europe", 0xFF0284C7),
    WorldLanguage("Catalan", "Català", "ca-ES", "🏴", "Ca", "Europe", 0xFFD97706),
    WorldLanguage("Irish", "Gaeilge", "ga-IE", "🇮🇪", "Ga", "Europe", 0xFF16A34A),
    WorldLanguage("Welsh", "Cymraeg", "cy-GB", "🏴󠁧󠁢󠁷󠁬󠁳󠁿", "Cy", "Europe", 0xFFDC2626),
    WorldLanguage("Icelandic", "Íslenska", "is-IS", "🇮🇸", "Þ", "Europe", 0xFF0369A1),
    WorldLanguage("Albanian", "Shqip", "sq-AL", "🇦🇱", "Sq", "Europe", 0xFFB91C1C),
    WorldLanguage("Bosnian", "Bosanski", "bs-BA", "🇧🇦", "Bs", "Europe", 0xFF1D4ED8),
    WorldLanguage("Macedonian", "Македонски", "mk-MK", "🇲🇰", "Мк", "Europe", 0xFFDC2626),
    WorldLanguage("Belarusian", "Беларуская", "be-BY", "🇧🇾", "Бе", "Europe", 0xFF15803D),
    WorldLanguage("Maltese", "Malti", "mt-MT", "🇲🇹", "Mt", "Europe", 0xFFBE123C),
    WorldLanguage("Basque", "Euskara", "eu-ES", "🇪🇸", "Eu", "Europe", 0xFF15803D),
    WorldLanguage("Georgian", "ქართული", "ka-GE", "🇬🇪", "ქ", "Europe", 0xFFDC2626),
    WorldLanguage("Armenian", "Հայերեն", "hy-AM", "🇦🇲", "Ա", "Europe", 0xFFEA580C),
    WorldLanguage("Azerbaijani", "Azərbaycanca", "az-AZ", "🇦🇿", "Az", "Europe", 0xFF0284C7),

    // ---- Middle East ----
    WorldLanguage("Arabic", "العربية", "ar-SA", "🇸🇦", "ع", "Middle East", 0xFF15803D),
    WorldLanguage("Persian", "فارسی", "fa-IR", "🇮🇷", "ف", "Middle East", 0xFF0D9488),
    WorldLanguage("Turkish", "Türkçe", "tr-TR", "🇹🇷", "Ğ", "Middle East", 0xFFDC2626),
    WorldLanguage("Hebrew", "עברית", "he-IL", "🇮🇱", "א", "Middle East", 0xFF2563EB),
    WorldLanguage("Kurdish", "Kurdî", "ku-TR", "☀️", "Ku", "Middle East", 0xFFEA580C),

    // ---- Africa ----
    WorldLanguage("Swahili", "Kiswahili", "sw-KE", "🇰🇪", "Sw", "Africa", 0xFF15803D),
    WorldLanguage("Hausa", "Hausa", "ha-NG", "🇳🇬", "Ha", "Africa", 0xFF059669),
    WorldLanguage("Yoruba", "Yorùbá", "yo-NG", "🇳🇬", "Yo", "Africa", 0xFF0284C7),
    WorldLanguage("Igbo", "Igbo", "ig-NG", "🇳🇬", "Ig", "Africa", 0xFFEA580C),
    WorldLanguage("Amharic", "አማርኛ", "am-ET", "🇪🇹", "አ", "Africa", 0xFFCA8A04),
    WorldLanguage("Zulu", "isiZulu", "zu-ZA", "🇿🇦", "Zu", "Africa", 0xFF16A34A),
    WorldLanguage("Xhosa", "isiXhosa", "xh-ZA", "🇿🇦", "Xh", "Africa", 0xFF0D9488),
    WorldLanguage("Afrikaans", "Afrikaans", "af-ZA", "🇿🇦", "Af", "Africa", 0xFF1D4ED8),
    WorldLanguage("Somali", "Soomaali", "so-SO", "🇸🇴", "So", "Africa", 0xFF0284C7),
    WorldLanguage("Malagasy", "Malagasy", "mg-MG", "🇲🇬", "Mg", "Africa", 0xFFDC2626),
    WorldLanguage("Shona", "chiShona", "sn-ZW", "🇿🇼", "Sn", "Africa", 0xFF15803D),
    WorldLanguage("Oromo", "Afaan Oromoo", "om-ET", "🇪🇹", "Om", "Africa", 0xFFB45309),

    // ---- Americas ----
    WorldLanguage("Portuguese (Brazil)", "Português (Brasil)", "pt-BR", "🇧🇷", "Br", "Americas", 0xFF16A34A),
    WorldLanguage("Spanish (LatAm)", "Español (Latinoamérica)", "es-MX", "🇲🇽", "Mx", "Americas", 0xFF047857),
    WorldLanguage("French (Canada)", "Français (Canada)", "fr-CA", "🇨🇦", "Ca", "Americas", 0xFFDC2626),
    WorldLanguage("Haitian Creole", "Kreyòl ayisyen", "ht-HT", "🇭🇹", "Ht", "Americas", 0xFF1D4ED8),
    WorldLanguage("Quechua", "Runasimi", "qu-PE", "🇵🇪", "Qu", "Americas", 0xFFBE123C),
    WorldLanguage("Guarani", "Avañe'ẽ", "gn-PY", "🇵🇾", "Gn", "Americas", 0xFF0284C7),

    // ---- Pacific ----
    WorldLanguage("Maori", "Te Reo Māori", "mi-NZ", "🇳🇿", "Mi", "Pacific", 0xFF1E293B),
    WorldLanguage("Samoan", "Gagana Samoa", "sm-WS", "🇼🇸", "Sm", "Pacific", 0xFF2563EB),
    WorldLanguage("Hawaiian", "ʻŌlelo Hawaiʻi", "haw-US", "🌺", "Hw", "Pacific", 0xFFEA580C),
    WorldLanguage("Fijian", "Vosa Vakaviti", "fj-FJ", "🇫🇯", "Fj", "Pacific", 0xFF0284C7),
)

fun findWorldLanguage(nameOrLabel: String): WorldLanguage {
    val clean = nameOrLabel.trim()
    return AllWorldLanguages.firstOrNull {
        it.name.equals(clean, ignoreCase = true) ||
            it.nativeLabel.equals(clean, ignoreCase = true) ||
            it.localeTag.equals(clean, ignoreCase = true)
    } ?: WorldLanguage(
        name = clean.ifEmpty { "English" },
        nativeLabel = clean.ifEmpty { "English" },
        localeTag = "en-US",
        flag = "🌐",
        scriptIcon = clean.take(2).ifEmpty { "A" }.replaceFirstChar { it.uppercase() },
        region = "Global",
        accentHex = 0xFF0F62FE,
    )
}

fun resolveWorldLocale(languageName: String): Locale {
    val lang = findWorldLanguage(languageName)
    return Locale.forLanguageTag(lang.localeTag)
}

data class AppLocalizedStrings(
    val tagline: String,
    val searchHint: String,
    val worldApps: String,
    val quickShortcuts: String,
    val bookmarks: String,
    val seeAll: String,
    val libraryTools: String,
    val studioTitle: String,
    val studioDesc: String,
    val consolesTitle: String,
    val askAiTitle: String,
    val askAiHint: String,
    val languageTitle: String,
    val languageSubtitle: String,
    val allAppsLabel: String,
    val historyLabel: String,
    val downloadsLabel: String,
    val passwordsLabel: String,
    val settingsLabel: String,
    val menuTitle: String,
    val translatePageLabel: String,
    val summarizePageLabel: String,
)

private val EnglishStrings = AppLocalizedStrings(
    tagline = "Clean, calm mobile browsing",
    searchHint = "Search or enter web address",
    worldApps = "World Web Apps",
    quickShortcuts = "Quick Shortcuts",
    bookmarks = "Bookmarks",
    seeAll = "See all",
    libraryTools = "Library & Setup",
    studioTitle = "Swift Studio",
    studioDesc = "Build live websites, apps & games with AI",
    consolesTitle = "Consoles & Admin Accounts",
    askAiTitle = "Swift AI",
    askAiHint = "Ask Swift AI anything...",
    languageTitle = "World Languages",
    languageSubtitle = "Choose any language for app, AI, Lens & translate",
    allAppsLabel = "All Apps",
    historyLabel = "History",
    downloadsLabel = "Downloads",
    passwordsLabel = "Passwords",
    settingsLabel = "Settings",
    menuTitle = "Browser Menu",
    translatePageLabel = "Translate page",
    summarizePageLabel = "Summarize page",
)

fun localizedStringsFor(languageName: String): AppLocalizedStrings = when (languageName.lowercase(Locale.ROOT)) {
    "hindi" -> AppLocalizedStrings(
        tagline = "तेज़, सुरक्षित और स्मार्ट ब्राउज़िंग",
        searchHint = "खोजें या वेबसाइट का पता लिखें",
        worldApps = "दुनिया के वेब ऐप्स",
        quickShortcuts = "क्विक शॉर्टकट",
        bookmarks = "बुकमार्क्स",
        seeAll = "सभी देखें",
        libraryTools = "लाइब्रेरी और टूल्स",
        studioTitle = "स्विफ्ट स्टूडियो",
        studioDesc = "AI से लाइव वेबसाइट, ऐप और गेम बनाएं",
        consolesTitle = "कंसोल और एडमिन अकाउंट्स",
        askAiTitle = "स्विफ्ट AI",
        askAiHint = "स्विफ्ट AI से कुछ भी पूछें...",
        languageTitle = "दुनिया की भाषाएँ",
        languageSubtitle = "ऐप, AI, लेंस और अनुवाद के लिए भाषा चुनें",
        allAppsLabel = "सभी ऐप्स",
        historyLabel = "हिस्ट्री",
        downloadsLabel = "डाउनलोड्स",
        passwordsLabel = "पासवर्ड्स",
        settingsLabel = "सेटिंग्स",
        menuTitle = "ब्राउज़र मेन्यू",
        translatePageLabel = "पेज अनुवाद करें",
        summarizePageLabel = "पेज का सार निकालें",
    )

    "hinglish" -> AppLocalizedStrings(
        tagline = "Fast, clean aur smart browsing",
        searchHint = "Search karein ya website likhein",
        worldApps = "Duniya ke Web Apps",
        quickShortcuts = "Quick Shortcuts",
        bookmarks = "Bookmarks",
        seeAll = "Sab dekhein",
        libraryTools = "Library & Tools",
        studioTitle = "Swift Studio",
        studioDesc = "AI se live website, app & game banayein",
        consolesTitle = "Consoles & Admin Accounts",
        askAiTitle = "Swift AI",
        askAiHint = "Swift AI se kuch bhi puchein...",
        languageTitle = "World Languages",
        languageSubtitle = "App, AI, Lens aur translate ki bhasha chunein",
        allAppsLabel = "All Apps",
        historyLabel = "History",
        downloadsLabel = "Downloads",
        passwordsLabel = "Passwords",
        settingsLabel = "Settings",
        menuTitle = "Browser Menu",
        translatePageLabel = "Page translate karein",
        summarizePageLabel = "Page summarize karein",
    )

    "bengali" -> EnglishStrings.copy(
        tagline = "দ্রুত ও নিরাপদ ব্রাউজিং",
        searchHint = "খুঁজুন বা ওয়েবসাইট লিখুন",
        worldApps = "বিশ্বের ওয়েব অ্যাপস",
        quickShortcuts = "কুইক শর্টকাট",
        bookmarks = "বুকমার্কস",
        seeAll = "সব দেখুন",
        libraryTools = "লাইব্রেরি ও টুলস",
        studioDesc = "AI দিয়ে ওয়েবসাইট ও অ্যাপ তৈরি করুন",
        askAiHint = "Swift AI কে যেকোনো প্রশ্ন করুন...",
        languageTitle = "বিশ্বের ভাষাসমূহ",
        historyLabel = "হিস্ট্রি",
        downloadsLabel = "ডাউনলোড",
        passwordsLabel = "পাসওয়ার্ড",
        settingsLabel = "সেটিংস",
        translatePageLabel = "পেজ অনুবাদ করুন",
    )

    "tamil" -> EnglishStrings.copy(
        tagline = "வேகமான, பாதுகாப்பான உலாவல்",
        searchHint = "தேடு அல்லது இணைய முகவரியை உள்ளிடவும்",
        worldApps = "உலக இணைய செயலிகள்",
        quickShortcuts = "விரைவு குறுக்குவழிகள்",
        bookmarks = "புக்மார்க்குகள்",
        seeAll = "அனைத்தும்",
        libraryTools = "நூலகம் & கருவிகள்",
        languageTitle = "உலக மொழிகள்",
        historyLabel = "வரலாறு",
        downloadsLabel = "பதிவிறக்கங்கள்",
        passwordsLabel = "கடவுச்சொற்கள்",
        settingsLabel = "அமைப்புகள்",
        translatePageLabel = "பக்கத்தை மொழிபெயர்",
    )

    "telugu" -> EnglishStrings.copy(
        tagline = "వేగవంతమైన, సురక్షిత బ్రౌజింగ్",
        searchHint = "వెతకండి లేదా వెబ్‌సైట్ నమోదు చేయండి",
        worldApps = "ప్రపంచ వెబ్ యాప్స్",
        quickShortcuts = "త్వరిత షార్ట్‌కట్లు",
        bookmarks = "బుక్‌మార్క్‌లు",
        seeAll = "అన్నీ చూడండి",
        languageTitle = "ప్రపంచ భాషలు",
        historyLabel = "హిస్టరీ",
        downloadsLabel = "డౌన్‌లోడ్‌లు",
        passwordsLabel = "పాస్‌వర్డ్‌లు",
        settingsLabel = "సెట్టింగ్‌లు",
        translatePageLabel = "పేజీని అనువదించండి",
    )

    "marathi" -> EnglishStrings.copy(
        tagline = "वेगवान, स्वच्छ आणि सुरक्षित ब्राउझिंग",
        searchHint = "शोधा किंवा वेबसाइट पत्ता टाका",
        worldApps = "जगातील वेब अॅप्स",
        quickShortcuts = "क्विक शॉर्टकट",
        bookmarks = "बुकमार्क्स",
        seeAll = "सर्व पहा",
        languageTitle = "जगातील भाषा",
        historyLabel = "इतिहास",
        downloadsLabel = "डाउनलोड्स",
        passwordsLabel = "पासवर्ड्स",
        settingsLabel = "सेटिंग्ज",
        translatePageLabel = "पेज अनुवाद करा",
    )

    "gujarati" -> EnglishStrings.copy(
        tagline = "ઝડપી અને સુરક્ષિત બ્રાઉઝિંગ",
        searchHint = "શોધો અથવા વેબસાઇટ લખો",
        worldApps = "વિશ્વની વેબ એપ્સ",
        bookmarks = "બુકમાર્ક્સ",
        seeAll = "બધું જુઓ",
        languageTitle = "વિશ્વની ભાષાઓ",
        historyLabel = "ઇતિહાસ",
        downloadsLabel = "ડાઉનલોડ્સ",
        passwordsLabel = "પાસવર્ડ્સ",
        settingsLabel = "સેટિંગ્સ",
        translatePageLabel = "પેજ અનુવાદ કરો",
    )

    "punjabi" -> EnglishStrings.copy(
        tagline = "ਤੇਜ਼ ਅਤੇ ਸੁਰੱਖਿਅਤ ਬ੍ਰਾਊਜ਼ਿੰਗ",
        searchHint = "ਖੋਜੋ ਜਾਂ ਵੈੱਬਸਾਈਟ ਲਿਖੋ",
        worldApps = "ਦੁਨੀਆ ਦੇ ਵੈੱਬ ਐਪਸ",
        bookmarks = "ਬੁੱਕਮਾਰਕ",
        languageTitle = "ਦੁਨੀਆ ਦੀਆਂ ਭਾਸ਼ਾਵਾਂ",
        historyLabel = "ਹਿਸਟਰੀ",
        downloadsLabel = "ਡਾਊਨਲੋਡ",
        settingsLabel = "ਸੈਟਿੰਗਾਂ",
        translatePageLabel = "ਪੇਜ ਅਨੁਵਾਦ ਕਰੋ",
    )

    "urdu" -> EnglishStrings.copy(
        tagline = "تیز اور محفوظ براؤزنگ",
        searchHint = "تلاش کریں یا ویب سائٹ لکھیں",
        worldApps = "دنیا کی ویب ایپس",
        quickShortcuts = "شارٹ کٹس",
        bookmarks = "بُک مارکس",
        seeAll = "سب دیکھیں",
        languageTitle = "دنیا کی زبانیں",
        historyLabel = "ہسٹری",
        downloadsLabel = "ڈاؤن لوڈز",
        passwordsLabel = "پاس ورڈز",
        settingsLabel = "سیٹنگز",
        translatePageLabel = "صفحہ ترجمہ کریں",
    )

    "malayalam" -> EnglishStrings.copy(
        searchHint = "തിരയുക അല്ലെങ്കിൽ വെബ്‌സൈറ്റ് നൽകുക",
        worldApps = "ലോക വെബ് ആപ്പുകൾ",
        bookmarks = "ബുക്ക്‌മാർക്കുകൾ",
        languageTitle = "ലോക ഭാഷകൾ",
        settingsLabel = "ക്രമീകരണങ്ങൾ",
        translatePageLabel = "പേജ് വിവർത്തനം ചെയ്യുക",
    )

    "kannada" -> EnglishStrings.copy(
        searchHint = "ಹುಡುಕಿ ಅಥವಾ ವೆಬ್‌ಸೈಟ್ ನಮೂದಿಸಿ",
        worldApps = "ವಿಶ್ವ ವೆಬ್ ಆ್ಯಪ್‌ಗಳು",
        bookmarks = "ಬುಕ್‌ಮಾರ್ಕ್‌ಗಳು",
        languageTitle = "ವಿಶ್ವ ಭಾಷೆಗಳು",
        settingsLabel = "ಸೆಟ್ಟಿಂಗ್‌ಗಳು",
        translatePageLabel = "ಪುಟ ಅನುವಾದಿಸಿ",
    )

    "nepali" -> EnglishStrings.copy(
        searchHint = "खोज्नुहोस् वा वेबसाइट लेख्नुहोस्",
        worldApps = "विश्वका वेब एप्स",
        bookmarks = "बुकमार्कहरू",
        languageTitle = "विश्वका भाषाहरू",
        settingsLabel = "सेटिङहरू",
        translatePageLabel = "पेज अनुवाद गर्नुहोस्",
    )

    "arabic" -> EnglishStrings.copy(
        tagline = "تصفح سريع وآمن",
        searchHint = "ابحث أو أدخل عنوان موقع",
        worldApps = "تطبيقات الويب العالمية",
        quickShortcuts = "اختصارات سريعة",
        bookmarks = "الإشارات المرجعية",
        seeAll = "عرض الكل",
        languageTitle = "لغات العالم",
        historyLabel = "السجل",
        downloadsLabel = "التنزيلات",
        passwordsLabel = "كلمات المرور",
        settingsLabel = "الإعدادات",
        menuTitle = "قائمة المتصفح",
        translatePageLabel = "ترجمة الصفحة",
    )

    "spanish", "spanish (latam)" -> EnglishStrings.copy(
        tagline = "Navegación rápida y limpia",
        searchHint = "Buscar o escribir dirección web",
        worldApps = "Apps web del mundo",
        quickShortcuts = "Accesos rápidos",
        bookmarks = "Marcadores",
        seeAll = "Ver todo",
        languageTitle = "Idiomas del mundo",
        historyLabel = "Historial",
        downloadsLabel = "Descargas",
        passwordsLabel = "Contraseñas",
        settingsLabel = "Ajustes",
        menuTitle = "Menú",
        translatePageLabel = "Traducir página",
    )

    "french", "french (canada)" -> EnglishStrings.copy(
        tagline = "Navigation rapide et claire",
        searchHint = "Rechercher ou saisir une adresse",
        worldApps = "Apps web du monde",
        quickShortcuts = "Raccourcis rapides",
        bookmarks = "Favoris",
        seeAll = "Tout voir",
        languageTitle = "Langues du monde",
        historyLabel = "Historique",
        downloadsLabel = "Téléchargements",
        passwordsLabel = "Mots de passe",
        settingsLabel = "Paramètres",
        menuTitle = "Menu",
        translatePageLabel = "Traduire la page",
    )

    "german" -> EnglishStrings.copy(
        tagline = "Schnelles, klares Surfen",
        searchHint = "Suchen oder Webadresse eingeben",
        worldApps = "Weltweite Web-Apps",
        quickShortcuts = "Schnellzugriffe",
        bookmarks = "Lesezeichen",
        seeAll = "Alle ansehen",
        languageTitle = "Weltsprachen",
        historyLabel = "Verlauf",
        downloadsLabel = "Downloads",
        passwordsLabel = "Passwörter",
        settingsLabel = "Einstellungen",
        menuTitle = "Menü",
        translatePageLabel = "Seite übersetzen",
    )

    "japanese" -> EnglishStrings.copy(
        tagline = "快適でスマートなブラウジング",
        searchHint = "検索またはURLを入力",
        worldApps = "世界のWebアプリ",
        quickShortcuts = "クイックショートカット",
        bookmarks = "ブックマーク",
        seeAll = "すべて表示",
        languageTitle = "世界の言語",
        historyLabel = "履歴",
        downloadsLabel = "ダウンロード",
        passwordsLabel = "パスワード",
        settingsLabel = "設定",
        menuTitle = "メニュー",
        translatePageLabel = "ページを翻訳",
    )

    "korean" -> EnglishStrings.copy(
        tagline = "빠르고 깔끔한 브라우징",
        searchHint = "검색 또는 웹 주소 입력",
        worldApps = "세계 웹 앱",
        quickShortcuts = "빠른 바로가기",
        bookmarks = "북마크",
        seeAll = "모두 보기",
        languageTitle = "세계 언어",
        historyLabel = "방문 기록",
        downloadsLabel = "다운로드",
        passwordsLabel = "비밀번호",
        settingsLabel = "설정",
        menuTitle = "메뉴",
        translatePageLabel = "페이지 번역",
    )

    "chinese", "traditional chinese" -> EnglishStrings.copy(
        tagline = "简洁、快速的移动浏览",
        searchHint = "搜索或输入网址",
        worldApps = "全球网页应用",
        quickShortcuts = "快捷方式",
        bookmarks = "书签",
        seeAll = "查看全部",
        languageTitle = "世界语言",
        historyLabel = "历史记录",
        downloadsLabel = "下载",
        passwordsLabel = "密码",
        settingsLabel = "设置",
        menuTitle = "浏览器菜单",
        translatePageLabel = "翻译网页",
    )

    "russian" -> EnglishStrings.copy(
        tagline = "Быстрый и удобный браузер",
        searchHint = "Поиск или ввод адреса сайта",
        worldApps = "Веб-приложения мира",
        quickShortcuts = "Быстрые ссылки",
        bookmarks = "Закладки",
        seeAll = "Все",
        languageTitle = "Языки мира",
        historyLabel = "История",
        downloadsLabel = "Загрузки",
        passwordsLabel = "Пароли",
        settingsLabel = "Настройки",
        menuTitle = "Меню",
        translatePageLabel = "Перевести страницу",
    )

    "portuguese", "portuguese (brazil)" -> EnglishStrings.copy(
        tagline = "Navegação rápida e limpa",
        searchHint = "Pesquisar ou digitar endereço",
        worldApps = "Apps web do mundo",
        quickShortcuts = "Atalhos rápidos",
        bookmarks = "Favoritos",
        seeAll = "Ver tudo",
        languageTitle = "Idiomas do mundo",
        historyLabel = "Histórico",
        downloadsLabel = "Downloads",
        passwordsLabel = "Senhas",
        settingsLabel = "Configurações",
        menuTitle = "Menu",
        translatePageLabel = "Traduzir página",
    )

    "turkish" -> EnglishStrings.copy(
        searchHint = "Ara veya web adresi gir",
        worldApps = "Dünya Web Uygulamaları",
        bookmarks = "Yer işaretleri",
        languageTitle = "Dünya Dilleri",
        historyLabel = "Geçmiş",
        downloadsLabel = "İndirilenler",
        passwordsLabel = "Şifreler",
        settingsLabel = "Ayarlar",
        translatePageLabel = "Sayfayı çevir",
    )

    "indonesian" -> EnglishStrings.copy(
        searchHint = "Cari atau masukkan alamat web",
        worldApps = "Aplikasi Web Dunia",
        bookmarks = "Markah",
        languageTitle = "Bahasa Dunia",
        historyLabel = "Riwayat",
        downloadsLabel = "Unduhan",
        passwordsLabel = "Kata sandi",
        settingsLabel = "Setelan",
        translatePageLabel = "Terjemahkan halaman",
    )

    "swahili" -> EnglishStrings.copy(
        searchHint = "Tafuta au andika anwani ya wavuti",
        worldApps = "Programu za Wavuti Duniani",
        bookmarks = "Alamisho",
        languageTitle = "Lugha za Dunia",
        historyLabel = "Historia",
        downloadsLabel = "Vipakuliwa",
        settingsLabel = "Mipangilio",
        translatePageLabel = "Tafsiri ukurasa",
    )

    else -> EnglishStrings
}
