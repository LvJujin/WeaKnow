package me.ljj.weaknow.domain.response

data class NowWeatherWarningResponse(
    val metadata: WarningMetadata,
    val alerts: List<Alert> = emptyList()
)

data class WarningMetadata(
    val tag: String,
    val zeroResult: Boolean,
    val attributions: List<String>
)

data class Alert(
    val id: String,
    val senderName: String? = null,
    val issuedTime: String,
    val messageType: MessageType,
    val eventType: EventType,
    val urgency: String? = null,
    val severity: String,
    val certainty: String? = null,
    val icon: String,
    val color: WarningColor,
    val effectiveTime: String? = null,
    val onsetTime: String? = null,
    val expiredTime: String,
    val headline: String,
    val description: String,
    val criteria: String? = null,
    val instruction: String? = null,
    val responseTypes: List<String> = emptyList()
)

data class MessageType(
    val code: String,
    val supersedes: List<String> = emptyList()
) {
    init {
        require(code in MessageTypeCode.entries.map { it.value }) { "非法的MessageType.code值：$code"}
    }
}

data class EventType(
    val name: String,
    val code: String
)

data class WarningColor(
    val code: String,
    val red: Int,
    val green: Int,
    val blue: Int,
    val alpha: Int
)

enum class MessageTypeCode(val value: String) {
    ALERT("alert"),
    UPDATE("update"),
    CANCEL("cancel")
}