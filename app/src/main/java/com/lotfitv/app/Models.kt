
package com.lotfi.tv

data class ChannelItem(
    val name: String,
    val category: String,
    val streamUrl: String
)

object ContentFilter {

    private val blockedKeywords = listOf(
        "xxx",
        "porn",
        "adult",
        "18+",
        "sex",
        "erotic",
        "casino",
        "bet",
        "gambling",
        "poker",
        "music",
        "mtv",
        "rotana clip",
        "songs",
        "أغاني",
        "موسيقى",
        "إباحي",
        "قمار"
    )

    fun isAllowed(channel: ChannelItem): Boolean {

        val text = "${channel.name} ${channel.category}"
            .lowercase()

        return blockedKeywords.none { keyword ->
            text.contains(keyword)
        }
    }
}
