package id.pulzzstore.asistenjp.core

import android.graphics.Rect

data class MatchResult(
    val matched: Boolean,
    val productKey: String,
    val matchedPhone: String,
    val matchedMarkers: List<String>,
    val contentHash: String,
    val reason: String
)

data class KnownAdminRecord(
    val key: String,
    val displayName: String,
    val products: Set<String>,
    val lastSeenMs: Long,
    val totalForwards: Int
)

enum class WaScreenType {
    CHAT_LIST,
    CHAT_ROOM,
    FORWARD_PICKER,
    ALERT_LIMIT_DIALOG,
    UNKNOWN
}

data class ChatListItem(
    val displayName: String,
    val normalizedKey: String,
    val subtitle: String,
    val isArchiveRow: Boolean,
    val isLikelyGroup: Boolean,
    val bounds: Rect
)

data class BubbleCandidate(
    val text: String,
    val match: MatchResult,
    val bubbleBounds: Rect,
    val isOutgoingRightAligned: Boolean
)
