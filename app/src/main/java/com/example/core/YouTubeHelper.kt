package com.example.core

import android.net.Uri

object YouTubeHelper {

    fun extractYouTubeVideoId(url: String?): String? {
        val raw = url?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return null
        val host = uri.host?.lowercase().orEmpty()

        if (host.contains("youtu.be")) {
            val id = uri.pathSegments.firstOrNull { it.isNotBlank() }
            if (isValidVideoId(id)) return id
        }

        if (host.contains("youtube.com") || host.contains("youtube-nocookie.com")) {
            uri.getQueryParameter("v")?.takeIf { isValidVideoId(it) }?.let { return it }
            val segments = uri.pathSegments
            val markerIndex = segments.indexOfFirst {
                it.equals("embed", true) ||
                    it.equals("shorts", true) ||
                    it.equals("live", true) ||
                    it.equals("v", true)
            }
            if (markerIndex >= 0 && markerIndex + 1 < segments.size) {
                val id = segments[markerIndex + 1]
                if (isValidVideoId(id)) return id
            }
        }

        val regex = Regex("""(?:v=|youtu\.be/|embed/|shorts/|live/)([A-Za-z0-9_-]{11})""")
        return regex.find(raw)?.groupValues?.getOrNull(1)?.takeIf { isValidVideoId(it) }
    }

    fun thumbnailUrl(videoUrl: String?): String? {
        val id = extractYouTubeVideoId(videoUrl) ?: return null
        return "https://img.youtube.com/vi/$id/hqdefault.jpg"
    }

    fun resolveVideoBannerKey(videoUrl: String?, fallbackImageKey: String): String {
        return thumbnailUrl(videoUrl) ?: fallbackImageKey
    }

    private fun isValidVideoId(id: String?): Boolean {
        return !id.isNullOrBlank() && id.matches(Regex("^[A-Za-z0-9_-]{6,20}$"))
    }
}
