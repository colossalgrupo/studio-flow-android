package com.colossalgrupo.studioflow.pro.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.pro.data.ProRepository
import com.colossalgrupo.studioflow.pro.data.remote.PerfilDto
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: ProRepository) : ViewModel() {

    var profile by mutableStateOf<PerfilDto?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        errorMessage = null
        viewModelScope.launch {
            repository.perfil().fold({ profile = it }, { errorMessage = it.message })
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.sair()
            onDone()
        }
    }
}
