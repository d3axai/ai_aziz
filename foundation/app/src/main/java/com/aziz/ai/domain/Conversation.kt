package com.aziz.ai.domain

data class Conversation(val draft: String = "", val messages: List<String> = emptyList()) {
    fun submit(): Conversation {
        val command = draft.trim()
        if (command.isEmpty()) return this
        return Conversation(messages = (messages + command).takeLast(100))
    }
}
