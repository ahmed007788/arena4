package com.arena4.app.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arena4.app.data.local.PreferencesManager
import com.arena4.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginUiState {
    object Loading : LoginUiState()
    object NeedsAuth : LoginUiState()
    object Success : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Loading)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        if (authRepository.isLoggedIn()) {
            _uiState.value = LoginUiState.Success
        } else {
            _uiState.value = LoginUiState.NeedsAuth
        }
    }

    fun completeSignUp(token: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                prefs.authToken = token
                prefs.isLoggedIn = true
                _uiState.value = LoginUiState.Success
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: "Sign up failed")
            }
        }
    }

    fun fallbackSignUp() {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            // Create a guest session
            prefs.isLoggedIn = true
            _uiState.value = LoginUiState.Success
        }
    }

    fun skipAuth() {
        prefs.isLoggedIn = true
        _uiState.value = LoginUiState.Success
    }

    fun retry() {
        _uiState.value = LoginUiState.NeedsAuth
    }
}
