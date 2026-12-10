package io.github.ghsssss.ithomeadkill.hook

import io.github.ghsssss.ithomeadkill.settings.ModuleSettings
import io.github.ghsssss.ithomeadkill.settings.Toggle
import java.net.URI

enum class CardKind { AD, PINNED }

object CardRules {
    private val redPacketPath = Regex(
        "/data/(?:user/[0-9]+|data)/com\\.ruanmei\\.ithome/files/news_html_template/fragment/hongbao\\.html",
    )

    fun shouldHide(
        settings: ModuleSettings?,
        hasAdSignature: Boolean,
        hasWebContainer: Boolean,
        markers: List<Pair<String, String>>,
        webUrls: List<String> = emptyList(),
    ): Boolean {
        fun enabled(toggle: Toggle) = settings?.enabled(toggle) == true
        // Confirmed web promotions belong only to their own toggle, even when
        // their ad badge also matches the generic advertisement classifier.
        if (isConfirmedWebPromo(hasWebContainer, markers, webUrls)) return enabled(Toggle.WEB_PROMOS)
        return (hasAdSignature && enabled(Toggle.AD_CARDS)) || when (classify(markers)) {
            CardKind.AD -> enabled(Toggle.AD_CARDS)
            CardKind.PINNED -> enabled(Toggle.PINNED_CARDS)
            null -> false
        }
    }

    fun isConfirmedWebPromo(
        hasWebContainer: Boolean,
        markers: List<Pair<String, String>>,
        webUrls: List<String> = emptyList(),
    ): Boolean =
        hasWebContainer && (markers.any { (id, text) -> id == "tv_small_tags" && text.trim() == "广告" } ||
            webUrls.any(::isRedPacketTemplate))

    private fun isRedPacketTemplate(url: String): Boolean = runCatching {
        val uri = URI(url)
        // The dedicated local feed template has no native advertisement badge.
        // Do not match article text, arbitrary hongbao URLs, or login-guide cards.
        uri.scheme == "file" && uri.rawAuthority == null &&
            uri.rawPath?.let(redPacketPath::matches) == true
    }.getOrDefault(false)

    fun classify(markers: List<Pair<String, String>>): CardKind? {
        // Decide once for the whole card. A later normal title must not undo
        // the decision made by an advertisement badge on the same recycled row.
        if (markers.any { (id, text) -> id == "tv_small_tags" && text.trim() == "广告" }) {
            return CardKind.AD
        }
        if (markers.any { (id, text) -> id == "tv_small_tags" && text.trim() == "置顶" }) {
            return CardKind.PINNED
        }
        return null
    }
}
