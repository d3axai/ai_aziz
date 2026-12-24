package com.aziz.ai

import com.aziz.ai.domain.Conversation
import com.aziz.ai.domain.Preferences
import org.junit.Assert.*
import org.junit.Test

class ConversationTest {
    @Test fun defaultsToArabicDark() {
        assertFalse(Preferences().english)
        assertFalse(Preferences().light)
    }

    @Test fun ignoresBlankCommands() {
        val chat = Conversation("   ")
        assertSame(chat, chat.submit())
    }

    @Test fun submitsOnlyUserTextAndClearsDraft() {
        val chat = Conversation("  اختبار  ").submit()
        assertEquals(listOf("اختبار"), chat.messages)
        assertEquals("", chat.draft)
        assertEquals(listOf("اختبار", "Hello"), chat.copy(draft = "Hello").submit().messages)
    }

    @Test fun boundsSessionHistory() {
        val chat = (0..100).fold(Conversation()) { c, i -> c.copy(draft = i.toString()).submit() }
        assertEquals((1..100).map { it.toString() }, chat.messages)
    }
}
