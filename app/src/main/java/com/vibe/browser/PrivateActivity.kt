private fun openPage(value: String) {
    val query = value.trim()
    if (query.isEmpty()) return

    val encoded = URLEncoder.encode(query, "UTF-8")

    val engine = getSharedPreferences(
        "vibe_browser_settings",
        MODE_PRIVATE
    ).getString("search_engine", "Google") ?: "Google"

    val searchUrl = when (engine) {
        "Bing" -> "https://www.bing.com/search?q=$encoded"
        "DuckDuckGo" -> "https://duckduckgo.com/?q=$encoded"
        "Yahoo" -> "https://search.yahoo.com/search?p=$encoded"
        "Brave Search" -> "https://search.brave.com/search?q=$encoded"
        "Ecosia" -> "https://www.ecosia.org/search?q=$encoded"
        else -> "https://www.google.com/search?q=$encoded"
    }

    val url = when {
        query.startsWith("https://", true) ||
        query.startsWith("http://", true) -> query

        query.contains(" ") || !query.contains(".") -> searchUrl

        else -> "https://$query"
    }

    web.loadUrl(url)
    web.requestFocus()
}
