package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CustomThemePalette
import com.example.data.ItsAiChatMessage
import com.example.data.ItsAiPresetPalettes
import com.example.data.ItsAiRepository
import com.example.data.ItsAiResult
import com.example.data.ItsAiTab
import com.example.data.LifeMood
import com.example.firebase.GeminiItsAiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ItsAiUiState(
    val activeTab: ItsAiTab = ItsAiTab.LIFE_BOT,
    val selectedMood: LifeMood? = null,
    val chatMessages: List<ItsAiChatMessage> = listOf(
        ItsAiChatMessage(
            id = "welcome",
            isFromUser = false,
            text = "Hi, I'm its.ai — just here to talk with you about life, your day, and what's on your heart. How are you doing today?",
            isPreview = false
        )
    ),
    val chatInput: String = "",
    val isSendingChat: Boolean = false,
    val isStreamingChat: Boolean = false,
    val chatError: String? = null,
    val themePrompt: String = "",
    val isGeneratingTheme: Boolean = false,
    val generatedTheme: CustomThemePalette = ItsAiPresetPalettes.peacefulSage,
    val themeNotice: String? = null,
    val themeError: String? = null,
    val isLiveConnected: Boolean = false
)

class ItsAiViewModel(
    private val repository: ItsAiRepository = GeminiItsAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ItsAiUiState(isLiveConnected = repository.isLiveConnected)
    )
    val uiState: StateFlow<ItsAiUiState> = _uiState.asStateFlow()

    fun selectTab(tab: ItsAiTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateChatInput(text: String) {
        _uiState.update { it.copy(chatInput = text, chatError = null) }
    }

    fun selectMood(mood: LifeMood, username: String) {
        _uiState.update { it.copy(selectedMood = mood) }
        sendChatMessage(overridePrompt = mood.checkInPrompt, username = username)
    }

    fun sendChatMessage(overridePrompt: String? = null, username: String = "") {
        val current = _uiState.value
        val prompt = (overridePrompt ?: current.chatInput).trim()
        if (prompt.isEmpty() || current.isSendingChat) return

        val userMsg = ItsAiChatMessage(
            id = UUID.randomUUID().toString(),
            isFromUser = true,
            text = prompt
        )
        val updatedHistory = current.chatMessages + userMsg
        _uiState.update {
            it.copy(
                chatMessages = updatedHistory,
                chatInput = if (overridePrompt == null) "" else it.chatInput,
                isSendingChat = true,
                isStreamingChat = false,
                chatError = null
            )
        }

        viewModelScope.launch {
            val streamingId = UUID.randomUUID().toString()
            var hasStreamedAny = false

            when (
                val result = repository.sendLifeChatMessage(
                    history = updatedHistory,
                    userMessage = prompt,
                    activeMood = _uiState.value.selectedMood,
                    username = username,
                    onPartialText = { partial ->
                        val cleaned = partial.trimStart()
                        if (cleaned.isNotEmpty()) {
                            _uiState.update { state ->
                                val nextMessages = if (!hasStreamedAny) {
                                    hasStreamedAny = true
                                    state.chatMessages + ItsAiChatMessage(
                                        id = streamingId,
                                        isFromUser = false,
                                        text = cleaned,
                                        isPreview = false
                                    )
                                } else {
                                    state.chatMessages.map { msg ->
                                        if (msg.id == streamingId) msg.copy(text = cleaned) else msg
                                    }
                                }
                                state.copy(
                                    chatMessages = nextMessages,
                                    isStreamingChat = true
                                )
                            }
                        }
                    }
                )
            ) {
                is ItsAiResult.Success -> {
                    _uiState.update { state ->
                        val finalMessages = if (hasStreamedAny) {
                            state.chatMessages.map { msg ->
                                if (msg.id == streamingId) {
                                    msg.copy(
                                        text = result.data.text,
                                        isPreview = result.isPreview,
                                        suggestedTheme = result.data.suggestedTheme
                                    )
                                } else {
                                    msg
                                }
                            }
                        } else {
                            state.chatMessages + ItsAiChatMessage(
                                id = streamingId,
                                isFromUser = false,
                                text = result.data.text,
                                isPreview = result.isPreview,
                                suggestedTheme = result.data.suggestedTheme
                            )
                        }
                        state.copy(
                            chatMessages = finalMessages,
                            isSendingChat = false,
                            isStreamingChat = false,
                            generatedTheme = result.data.suggestedTheme ?: state.generatedTheme
                        )
                    }
                }

                is ItsAiResult.Error -> {
                    _uiState.update { state ->
                        val cleanedMessages = if (hasStreamedAny) {
                            state.chatMessages.filterNot { it.id == streamingId }
                        } else {
                            state.chatMessages
                        }
                        state.copy(
                            chatMessages = cleanedMessages,
                            isSendingChat = false,
                            isStreamingChat = false,
                            chatError = result.message
                        )
                    }
                }
            }
        }
    }

    fun clearChat() {
        _uiState.update {
            it.copy(
                selectedMood = null,
                chatError = null,
                chatInput = "",
                chatMessages = listOf(
                    ItsAiChatMessage(
                        id = UUID.randomUUID().toString(),
                        isFromUser = false,
                        text = "Fresh slate. I'm here just to listen and talk through life with you. What's on your mind today?",
                        isPreview = false
                    )
                )
            )
        }
    }

    fun updateThemePrompt(prompt: String) {
        _uiState.update { it.copy(themePrompt = prompt, themeError = null) }
    }

    fun selectPresetTheme(palette: CustomThemePalette) {
        _uiState.update {
            it.copy(
                generatedTheme = palette,
                themePrompt = palette.name,
                themeError = null,
                themeNotice = "Preset selected — tap Apply Theme to update the whole app."
            )
        }
    }

    fun generateTheme(overridePrompt: String? = null) {
        val current = _uiState.value
        val prompt = (overridePrompt ?: current.themePrompt).trim()
        if (prompt.isEmpty()) {
            _uiState.update { it.copy(themeError = "Describe a mood or color style first.") }
            return
        }
        if (current.isGeneratingTheme) return

        _uiState.update {
            it.copy(
                themePrompt = prompt,
                isGeneratingTheme = true,
                themeError = null,
                themeNotice = null
            )
        }

        viewModelScope.launch {
            when (val result = repository.generateTheme(prompt)) {
                is ItsAiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            generatedTheme = result.data,
                            isGeneratingTheme = false,
                            themeNotice = result.notice
                        )
                    }
                }

                is ItsAiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingTheme = false,
                            themeError = result.message
                        )
                    }
                }
            }
        }
    }
}
