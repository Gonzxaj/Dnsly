package app.dnsly.data.history

/** Values stored in [HistoryEntry.kind]; the UI maps them to its own event kinds. */
object HistoryKind {
    const val SERVER_DOWN = "server_down"
    const val SERVER_BACK = "server_back"
    const val ENTER_AREA = "enter_area"
    const val LEAVE_AREA = "leave_area"
    const val VPN_ERROR = "vpn_error"
}

data class HistoryRecord(val kind: String, val detail: String)
