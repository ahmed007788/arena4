package com.arena4.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arena4.app.data.api.StreamEvent
import com.arena4.app.data.local.ConversationDao
import com.arena4.app.data.local.MessageDao
import com.arena4.app.data.model.*
import com.arena4.app.data.repository.ChatRepository
import com.arena4.app.data.repository.ModelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val isLoading: Boolean = false,
    val selectedModelId: String? = null,
    val selectedModelName: String? = null,
    val currentConversationId: String? = null,
    val mode: String = "direct",
    val availableModels: List<ArenaModel> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val modelRepository: ModelRepository,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    init {
        loadModels()
    }

    private fun loadModels() {
        viewModelScope.launch {
            val result = modelRepository.getModels()
            result.onSuccess { models ->
                _uiState.value = _uiState.value.copy(
                    availableModels = models
                )
            }
        }
    }

    fun selectModel(modelId: String) {
        val model = _uiState.value.availableModels.find { it.publicName == modelId }
        _uiState.value = _uiState.value.copy(
            selectedModelId = modelId,
            selectedModelName = model?.publicName ?: modelId
        )
    }

    fun sendMessage(text: String) {
        val modelId = _uiState.value.selectedModelId ?: return
        val currentConvId = _uiState.value.currentConversationId
        val mode = _uiState.value.mode

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Add user message immediately
            val tempUserMsg = Message(
                id = "temp-${System.currentTimeMillis()}",
                role = MessageRole.USER,
                content = text,
                createdAt = System.currentTimeMillis()
            )
            _messages.value = _messages.value + tempUserMsg

            if (currentConvId == null) {
                // New conversation
                val result = chatRepository.createChatStream(
                    modelId = modelId,
                    content = text,
                    modality = getModality(modelId),
                    onEvent = { event -> handleStreamEvent(event) }
                )

                result.onSuccess { sessionId ->
                    _uiState.value = _uiState.value.copy(
                        currentConversationId = sessionId,
                        isLoading = false
                    )
                }.onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                    // Replace temp message with error
                    val current = _messages.value.toMutableList()
                    if (current.isNotEmpty()) {
                        val last = current.last()
                        current[current.size - 1] = last.copy(isError = true)
                        _messages.value = current
                    }
                }
            } else {
                // Continue conversation
                val result = chatRepository.continueChat(
                    conversationId = currentConvId,
                    modelId = modelId,
                    content = text,
                    modality = getModality(modelId),
                    onEvent = { event -> handleStreamEvent(event) }
                )

                result.onSuccess {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }.onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message
                    )
                }
            }
        }
    }

    private fun handleStreamEvent(event: StreamEvent) {
        when (event) {
            is StreamEvent.Text -> {
                // Update the last assistant message
                val current = _messages.value.toMutableList()
                val lastIndex = current.size - 1
                if (lastIndex >= 0 && current[lastIndex].role == MessageRole.ASSISTANT) {
                    val existing = current[lastIndex]
                    current[lastIndex] = existing.copy(
                        content = existing.content + event.content,
                        isLoading = false
                    )
                    _messages.value = current
                }
            }
            is StreamEvent.Reasoning -> {
                val current = _messages.value.toMutableList()
                val lastIndex = current.size - 1
                if (lastIndex >= 0 && current[lastIndex].role == MessageRole.ASSISTANT) {
                    val existing = current[lastIndex]
                    current[lastIndex] = existing.copy(
                        reasoningContent = (existing.reasoningContent ?: "") + event.content
                    )
                    _messages.value = current
                }
            }
            is StreamEvent.Done -> {
                // Final update
                val current = _messages.value.toMutableList()
                val lastIndex = current.size - 1
                if (lastIndex >= 0 && current[lastIndex].role == MessageRole.ASSISTANT) {
                    current[lastIndex] = current[lastIndex].copy(isLoading = false)
                    _messages.value = current
                }
            }
            is StreamEvent.Image -> {
                val current = _messages.value.toMutableList()
                val lastIndex = current.size - 1
                if (lastIndex >= 0 && current[lastIndex].role == MessageRole.ASSISTANT) {
                    val existing = current[lastIndex]
                    current[lastIndex] = existing.copy(
                        images = existing.images + event.urls
                    )
                    _messages.value = current
                }
            }
            is StreamEvent.Error -> {
                _uiState.value = _uiState.value.copy(error = event.message)
            }
            else -> { /* ignore other events */ }
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
        _uiState.value = _uiState.value.copy(
            currentConversationId = null,
            error = null
        )
    }

    private fun getModality(modelId: String): String {
        val model = _uiState.value.availableModels.find { it.publicName == modelId }
        val caps = model?.capabilities?.outputCapabilities
        return when {
            caps?.image == true -> "image"
            caps?.search == true -> "search"
            else -> "chat"
        }
    }
}
