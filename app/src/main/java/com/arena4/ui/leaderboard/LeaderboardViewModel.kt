package com.arena4.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arena4.data.model.LeaderboardCategory
import com.arena4.data.model.LeaderboardModel
import com.arena4.data.remote.LeaderboardApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class LeaderboardUiState(
    val isLoading: Boolean = true,
    val models: List<LeaderboardModel> = emptyList(),
    val selectedCategory: LeaderboardCategory = LeaderboardCategory.TEXT,
    val error: String? = null,
    val lastUpdated: String = ""
)

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val api: LeaderboardApi
) : ViewModel() {

    private val _state = MutableStateFlow(LeaderboardUiState())
    val state: StateFlow<LeaderboardUiState> = _state.asStateFlow()

    init {
        loadLeaderboard()
    }

    fun selectCategory(category: LeaderboardCategory) {
        _state.value = _state.value.copy(selectedCategory = category)
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                val response = api.getLeaderboard(today, _state.value.selectedCategory.id)

                _state.value = _state.value.copy(
                    isLoading = false,
                    models = response.models,
                    lastUpdated = response.meta.lastUpdated
                )
            } catch (e: Exception) {
                // Try previous day
                try {
                    val yesterday = LocalDate.now().minusDays(1)
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                    val response = api.getLeaderboard(yesterday, _state.value.selectedCategory.id)

                    _state.value = _state.value.copy(
                        isLoading = false,
                        models = response.models,
                        lastUpdated = response.meta.lastUpdated
                    )
                } catch (e2: Exception) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Failed to load leaderboard: ${e2.message}"
                    )
                }
            }
        }
    }
}
