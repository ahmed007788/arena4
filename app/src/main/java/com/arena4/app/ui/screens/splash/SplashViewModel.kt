package com.arena4.app.ui.screens.splash

import com.arena4.app.data.local.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val prefs: PreferencesManager
) : ViewModel() {

    fun isLoggedIn(): Boolean = prefs.isLoggedIn
}
