package com.arena4.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arena4.app.data.local.ConversationDao
import com.arena4.app.data.model.ArenaModel
import com.arena4.app.data.model.ConversationEntity
import com.arena4.app.data.repository.ModelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val models: List<ArenaModel> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val modelRepository: ModelRepository,
    private val conversationDao: ConversationDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val conversations: Flow<List<ConversationEntity>> = conversationDao.getAllConversations()

    init {
        loadModels()
    }

    private fun loadModels() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = modelRepository.getModels()
            result.fold(
                onSuccess = { models ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        models = models
                    )
                },
                onFailure = { error ->
                    _uiState.value = HomeUiState(
                        isLoading = false,
                        error = error.message
                    )
                }
            )
        }
    }
}
