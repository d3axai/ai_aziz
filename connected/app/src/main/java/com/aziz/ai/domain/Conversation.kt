package com.aziz.ai.domain

data class Message(val text: String, val fromModel: Boolean = false)

enum class Status { Idle, Waiting, Unavailable, Limit, Credit, Failure }

data class Reply(val status: Status, val answer: String? = null)

fun interface ChatGateway {
    suspend fun ask(text: String): Reply
}

data class Conversation(
    val draft: String = "",
    val messages: List<Message> = emptyList(),
    val status: Status = Status.Idle
) {
    val canSend get() = draft.isNotBlank() && draft.length <= 4000 && status != Status.Waiting

    fun submit(): Conversation {
        if (!canSend) return this
        return Conversation(messages = (messages + Message(draft.trim())).takeLast(100), status = Status.Waiting)
    }

    fun receive(reply: Reply): Conversation {
        val text = reply.answer
        if (reply.status != Status.Idle || text.isNullOrBlank()) {
            return copy(status = if (reply.status == Status.Idle) Status.Failure else reply.status)
        }
        return copy(messages = (messages + Message(text, true)).takeLast(100), status = Status.Idle)
    }
}
