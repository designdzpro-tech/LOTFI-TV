private fun fetchM3uPlaylist(urlString: String, silent: Boolean) {
    if (!silent) {
        Toast.makeText(this, "جاري تحميل قائمة القنوات...", Toast.LENGTH_SHORT).show()
    }
    thread {
        try {
            val connection = URL(urlString).openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0")
            val content = connection.inputStream.bufferedReader().use { it.readText() }
            val parsed = parseM3u(content)
            runOnUiThread {
                if (parsed.isNotEmpty()) {
                    allChannels = parsed.filter { runCatching { ContentFilter.isAllowed(it) }.getOrDefault(true) }.toMutableList()
                    showCategory(currentCategory)
                    if (!silent) {
                        Toast.makeText(this, "تم تحميل ${allChannels.size} قناة بنجاح!", Toast.LENGTH_LONG).show()
                    }
                } else if (!silent) {
                    Toast.makeText(this, "لم يتم العثور على قنوات في الرابط", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            runOnUiThread {
                if (!silent) {
                    Toast.makeText(this, "خطأ: ${e.javaClass.simpleName} - ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
