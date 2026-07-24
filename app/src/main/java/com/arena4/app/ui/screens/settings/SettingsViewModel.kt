package com.arena4.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arena4.app.data.local.ConversationDao
import com.arena4.app.data.local.MessageDao
import com.arena4.app.data.local.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isDarkTheme: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: PreferencesManager,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = SettingsUiState(
            isDarkTheme = prefs.isDarkTheme
        )
    }

    fun isLoggedIn(): Boolean = prefs.isLoggedIn

    fun toggleDarkTheme() {
        val newValue = !prefs.isDarkTheme
        prefs.isDarkTheme = newValue
        _uiState.value = _uiState.value.copy(isDarkTheme = newValue)
    }

    fun clearAllData() {
        viewModelScope.launch {
            messageDao.deleteAllMessages()
            conversationDao.deleteAllConversations()
        }
    }

    fun logout() {
        prefs.clearAll()
    }
}
