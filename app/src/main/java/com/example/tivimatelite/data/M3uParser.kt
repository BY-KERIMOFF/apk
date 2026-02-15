package com.example.tivimatelite.data

import com.example.tivimatelite.model.Channel

object M3uParser {

    fun parse(content: String): List<Channel> {
        val lines = content.lines()
        val channels = mutableListOf<Channel>()

        var currentName: String? = null
        var currentLogo: String? = null
        var currentGroup: String? = null

        lines.forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    currentName = line.substringAfterLast(',').ifBlank { "Unknown Channel" }
                    currentLogo = extractAttribute(line, "tvg-logo")
                    currentGroup = extractAttribute(line, "group-title")
                }

                line.isNotEmpty() && !line.startsWith("#") -> {
                    if (currentName != null) {
                        channels += Channel(
                            name = currentName ?: "Unknown Channel",
                            url = line,
                            logo = currentLogo,
                            group = currentGroup
                        )
                    }
                    currentName = null
                    currentLogo = null
                    currentGroup = null
                }
            }
        }

        return channels
    }

    private fun extractAttribute(extInfLine: String, key: String): String? {
        val regex = Regex("""$key=\"([^\"]+)\""", RegexOption.IGNORE_CASE)
        return regex.find(extInfLine)?.groupValues?.getOrNull(1)
    }
}
