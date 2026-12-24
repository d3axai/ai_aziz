package com.aziz.ai

import com.aziz.ai.domain.*
import org.junit.Assert.*
import org.junit.Test

class ConversationTest {
    @Test fun ignoresBlankCommands() {
        assertFalse(Conversation("  ").canSend)
        assertFalse(Conversation("x".repeat(4001)).canSend)
    }

    @Test fun failureNeverCreatesAnAnswer() {
        val pending = Conversation(" سؤال ").submit()
        assertFalse(pending.copy(draft = "other").canSend)
        val result = pending.receive(Reply(Status.Credit))
        assertEquals(listOf(Message("سؤال")), result.messages)
        assertEquals(Status.Credit, result.status)
    }

    @Test fun rejectsMissingContent() {
        val result = Conversation("test").submit().receive(Reply(Status.Idle))
        assertEquals(Status.Failure, result.status)
        assertEquals(1, result.messages.size)
    }
}
