package com.boneclaw.core.domain.model

data class ChatMessage(
    val id: String,
    val content: String,
    val sender: MessageSender,
    val timestamp: Long,
    val recommendations: List<ProductSummary> = emptyList(),
    val isStreaming: Boolean = false
)

enum class MessageSender {
    USER,
    AI
}
