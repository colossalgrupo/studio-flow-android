package com.colossalgrupo.studioflow.ui.client

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.domain.model.Establishment
import com.colossalgrupo.studioflow.domain.repository.EstablishmentRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClientHomeViewModel(
    repository: EstablishmentRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val establishments: StateFlow<List<Establishment>> = repository.establishments

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
