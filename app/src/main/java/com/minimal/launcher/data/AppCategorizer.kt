package com.minimal.launcher.data

import android.content.pm.ApplicationInfo
import android.os.Build

/**
 * Suggests a core-nature category ID for an app based on token-aware package/name heuristics
 * and Android's ApplicationInfo.category metadata (API 26+).
 */
object AppCategorizer {

    private val exactPackageOverrides: Map<String, String> = mapOf(
        "com.android.vending" to "utilities",
        "com.google.android.gms" to "utilities",
        "com.android.settings" to "utilities",
        "com.android.dialer" to "communication",
        "com.google.android.dialer" to "communication",
        "com.android.contacts" to "communication",
        "com.google.android.contacts" to "communication",
        "com.android.messaging" to "communication",
        "com.google.android.apps.messaging" to "communication",
        "com.google.android.gm" to "communication",
        "com.google.android.apps.tachyon" to "communication",
        "com.google.android.apps.dynamite" to "communication",
        "com.android.camera" to "photography",
        "com.android.camera2" to "photography",
        "com.google.android.GoogleCamera" to "photography",
        "com.google.android.apps.photos" to "photography",
        "com.android.gallery3d" to "photography",
        "com.google.android.calendar" to "productivity",
        "com.google.android.keep" to "productivity",
        "com.google.android.apps.docs" to "productivity",
        "com.google.android.apps.docs.editors.docs" to "productivity",
        "com.google.android.apps.docs.editors.sheets" to "productivity",
        "com.google.android.apps.docs.editors.slides" to "productivity",
        "com.google.android.apps.tasks" to "productivity",
        "com.google.android.deskclock" to "utilities",
        "com.android.deskclock" to "utilities",
        "com.google.android.calculator" to "utilities",
        "com.android.calculator2" to "utilities",
        "com.google.android.apps.nbu.files" to "utilities",
        "com.android.documentsui" to "utilities",
        "com.google.android.apps.documentsui" to "utilities",
        "com.android.chrome" to "utilities",
        "com.google.android.apps.maps" to "travel",
        "com.google.android.youtube" to "video_players",
        "com.google.android.apps.youtube.music" to "audio_music",
        "com.google.android.apps.podcasts" to "audio_music",
        "com.google.android.apps.magazines" to "news",
        "com.google.android.apps.books" to "education",
        "com.google.android.apps.fitness" to "health",
        "com.google.android.apps.walletnfcrel" to "banking",
        "com.google.android.apps.nbu.paisa.user" to "banking",
        "com.google.android.play.games" to "entertainment"
    )

    private val tokenSplitRegex = Regex("[^a-z0-9]+")

    private val tokenRules: List<Pair<String, Set<String>>> = listOf(
        "banking" to setOf(
            "bank", "banking", "pay", "payment", "upi", "wallet", "finance", "financial",
            "invest", "investing", "stock", "stocks", "trade", "trading", "crypto", "broker",
            "gpay", "phonepe", "paytm", "cred", "razorpay", "paypal", "venmo", "cashapp",
            "zelle", "revolut", "wise", "monzo", "chase", "wellsfargo", "citibank", "bofa",
            "hdfc", "icici", "sbi", "axis", "kotak", "zerodha", "kite", "groww", "upstox",
            "robinhood", "coinbase", "binance", "kraken", "mint", "ynab", "splitwise"
        ),
        "shopping" to setOf(
            "shop", "shopping", "store", "mart", "cart", "commerce", "amazon", "flipkart",
            "myntra", "ajio", "meesho", "ebay", "etsy", "shopify", "walmart", "target",
            "bestbuy", "blinkit", "zepto", "instamart", "bigbasket", "ikea", "nykaa",
            "aliexpress", "temu", "shein", "costco", "homedepot", "lowes", "bestbuy"
        ),
        "food" to setOf(
            "swiggy", "zomato", "doordash", "ubereats", "instacart", "starbucks",
            "mcdonalds", "dominos", "food", "restaurant", "recipe", "recipes", "grubhub",
            "deliveroo", "postmates", "chipotle", "burgerking", "pizzahut", "coffee", "cafe"
        ),
        "communication" to setOf(
            "whatsapp", "telegram", "signal", "viber", "line", "wechat", "discord",
            "slack", "teams", "zoom", "meet", "gmail", "outlook", "mail", "email",
            "spark", "protonmail", "thunderbird", "k9", "dialer", "phone", "contacts",
            "messaging", "messages", "mms", "sms", "chat", "messenger", "skype", "facetime"
        ),
        "travel" to setOf(
            "maps", "map", "navigation", "gps", "uber", "ola", "lyft", "rapido", "grab",
            "bolt", "waze", "transit", "moovit", "irctc", "makemytrip", "goibibo", "airbnb",
            "booking", "expedia", "skyscanner", "kayak", "tripadvisor", "flight", "flights",
            "airline", "metro", "rail", "train", "bus", "taxi", "cab", "parking", "ev", "charge"
        ),
        "health" to setOf(
            "health", "fitness", "fit", "workout", "gym", "strava", "peloton", "myfitnesspal",
            "calm", "headspace", "sleep", "medical", "medicine", "pharma", "pharmacy", "practo",
            "1mg", "apollo", "garmin", "fitbit", "oura", "whoop", "steps", "run", "running",
            "yoga", "meditation", "period", "clue", "flo", "dental", "clinic", "hospital"
        ),
        "productivity" to setOf(
            "notion", "obsidian", "evernote", "onenote", "keep", "notes", "note", "docs",
            "sheets", "slides", "drive", "dropbox", "onedrive", "box", "calendar", "todo",
            "tasks", "ticktick", "todoist", "trello", "asana", "jira", "linear", "clickup",
            "monday", "chatgpt", "openai", "claude", "gemini", "copilot", "perplexity",
            "scanner", "scan", "pdf", "office", "word", "excel", "powerpoint", "acorns",
            "slack", "github", "gitlab", "bitbucket", "figma", "miro"
        ),
        "audio_music" to setOf(
            "spotify", "music", "soundcloud", "ytmusic", "podcast", "podcasts", "audible",
            "shazam", "radio", "deezer", "tidal", "pandora", "applemusic", "bandcamp",
            "equalizer", "eq", "audiobook", "audiobooks", "pocketcasts", "antenna", "mp3"
        ),
        "video_players" to setOf(
            "youtube", "netflix", "primevideo", "hotstar", "disney", "hulu", "max", "hbomax",
            "twitch", "vlc", "mxplayer", "vimeo", "crunchyroll", "plex", "kodi", "jellyfin",
            "newpipe", "video", "player", "stream", "streaming", "tv", "tubi", "pluto"
        ),
        "photography" to setOf(
            "camera", "gallery", "photos", "photo", "lightroom", "snapseed", "vsco", "canva",
            "gcam", "opencamera", "pixlr", "photoshop", "collage", "wallpaper", "wallpapers",
            "unsplash", "backdrops"
        ),
        "news" to setOf(
            "news", "weather", "bbc", "cnn", "nytimes", "inshorts", "flipboard", "medium",
            "reuters", "guardian", "substack", "rss", "feedly", "reddit", "forecast"
        ),
        "education" to setOf(
            "kindle", "duolingo", "coursera", "udemy", "edx", "khan", "goodreads", "wattpad",
            "dictionary", "thesaurus", "anki", "quizlet", "brilliant", "photomath", "wolfram",
            "wikipedia", "library", "ebook", "epub", "reader", "translate"
        ),
        "social" to setOf(
            "instagram", "facebook", "katana", "twitter", "threads", "mastodon", "bluesky",
            "tiktok", "musically", "snapchat", "pinterest", "linkedin", "tumblr", "quora",
            "nextdoor", "bereal", "dating", "tinder", "bumble", "hinge"
        ),
        "entertainment" to setOf(
            "game", "games", "gaming", "steam", "epic", "roblox", "minecraft", "pubg",
            "bgmi", "cod", "valorant", "genshin", "chess", "sudoku", "solitaire", "puzzle",
            "arcade", "retroarch", "dolphin", "ppsspp", "emulation", "xbox", "playstation"
        ),
        "utilities" to setOf(
            "settings", "calculator", "calc", "clock", "alarm", "timer", "files", "filemanager",
            "solidexplorer", "mixplorer", "compass", "flashlight", "torch", "authenticator",
            "auth", "totp", "bitwarden", "1password", "lastpass", "keepass", "keepassdx",
            "vpn", "wireguard", "tailscale", "mullvad", "protonvpn", "terminal", "termux",
            "browser", "chrome", "firefox", "brave", "edge", "duckduckgo", "opera", "vivaldi",
            "kiwi", "kiwi", "launcher", "keyboard", "gboard", "swiftkey", "recorder", "voice",
            "backup", "shizuku", "adb", "magisk", "f-droid", "fdroid", "aurora", "playstore",
            "store", "download", "downloads", "qr", "barcode", "speedtest", "wifi", "bluetooth"
        )
    )

    private val packageSubstringRules: List<Pair<String, List<String>>> = listOf(
        "banking" to listOf("nbu.paisa", "wallet", "finance", "bank"),
        "audio_music" to listOf("apple.android.music", "youtube.music", "music"),
        "video_players" to listOf("primevideo", "youtube", "netflix", "mxplayer", "crunchyroll"),
        "entertainment" to listOf("play.games", "supercell", "king.", "zynga", "miniclip"),
        "utilities" to listOf("mini-launcher", "minimal.launcher", "chromium", "mozilla.firefox", "filemanager")
    )

    fun suggestCategoryId(
        packageName: String,
        label: String,
        androidCategory: Int,
        availableCategoryIds: Set<String>,
        sdkInt: Int = if (Build.VERSION.SDK_INT > 0) Build.VERSION.SDK_INT else Build.VERSION_CODES.TIRAMISU
    ): String? {
        val normalizedPkg = packageName.substringBefore("#work_").lowercase()
        exactPackageOverrides[normalizedPkg]?.let { overrideId ->
            if (overrideId in availableCategoryIds) return overrideId
        }

        val combined = "$normalizedPkg ${label.lowercase()}"
        val tokens = combined.split(tokenSplitRegex).filter { it.isNotEmpty() }.toSet()

        for ((categoryId, keywords) in tokenRules) {
            if (categoryId in availableCategoryIds && keywords.any { it in tokens }) {
                return categoryId
            }
        }

        for ((categoryId, patterns) in packageSubstringRules) {
            if (categoryId in availableCategoryIds && patterns.any { combined.contains(it) }) {
                return categoryId
            }
        }

        val allowAndroidCategory =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ||
                (Build.VERSION.SDK_INT == 0 && sdkInt >= Build.VERSION_CODES.O)
        val allowAccessibilityCategory =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ||
                (Build.VERSION.SDK_INT == 0 && sdkInt >= Build.VERSION_CODES.S)

        val fallbackId = if (allowAndroidCategory) {
            when (androidCategory) {
                ApplicationInfo.CATEGORY_GAME -> "entertainment"
                ApplicationInfo.CATEGORY_AUDIO -> "audio_music"
                ApplicationInfo.CATEGORY_VIDEO -> "video_players"
                ApplicationInfo.CATEGORY_IMAGE -> "photography"
                ApplicationInfo.CATEGORY_SOCIAL -> "social"
                ApplicationInfo.CATEGORY_NEWS -> "news"
                ApplicationInfo.CATEGORY_MAPS -> "travel"
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> "productivity"
                else -> if (allowAccessibilityCategory &&
                    androidCategory == ApplicationInfo.CATEGORY_ACCESSIBILITY
                ) {
                    "utilities"
                } else {
                    null
                }
            }
        } else {
            null
        }

        return if (fallbackId != null && fallbackId in availableCategoryIds) fallbackId else null
    }
}
