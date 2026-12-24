package com.aziz.ai.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aziz.ai.domain.*
import com.aziz.ai.navigation.Page
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException

data class ScreenState(
    val page: Page = Page.Home,
    val conversation: Conversation = Conversation(),
    val preferences: Preferences? = null,
    val storageError: Boolean = false
)

class MainViewModel(private val repository: SettingsRepository, private val gateway: ChatGateway) : ViewModel() {
    private val current = MutableStateFlow(ScreenState())
    val state = current.asStateFlow()

    init {
        safely {
            repository.preferences.collect { prefs ->
                current.update { it.copy(preferences = prefs, storageError = false) }
            }
        }
    }

    private fun safely(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: IOException) {
                current.update { it.copy(preferences = it.preferences ?: Preferences(), storageError = true) }
            }
        }
    }

    fun language(english: Boolean) = safely { repository.setLanguage(english) }
    fun appearance(light: Boolean) = safely { repository.setLight(light) }
    fun navigate(page: Page) = current.update { it.copy(page = page) }
    fun edit(text: String) = current.update { it.copy(conversation = it.conversation.copy(draft = text)) }
    fun send() {
        val chat = current.value.conversation
        if (!chat.canSend) return
        current.update { it.copy(page = Page.Chat, conversation = chat.submit()) }
        viewModelScope.launch {
            val reply = gateway.ask(chat.draft.trim())
            current.update { it.copy(conversation = it.conversation.receive(reply)) }
        }
    }
}
