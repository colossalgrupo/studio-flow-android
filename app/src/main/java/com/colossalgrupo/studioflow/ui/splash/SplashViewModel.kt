package com.colossalgrupo.studioflow.ui.splash

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.domain.repository.SessionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SPLASH_DURATION_MS = 1200L

class SplashViewModel(authRepository: AuthRepository) : ViewModel() {

    var session by mutableStateOf<SessionState?>(null)
        private set

    init {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MS)
            session = authRepository.checkSession()
        }
    }
}
