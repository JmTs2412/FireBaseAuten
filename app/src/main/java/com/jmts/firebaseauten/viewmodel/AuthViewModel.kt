package com.jmts.firebaseauten.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.jmts.firebaseauten.data.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    // Estado persistente del usuario
    val isLoggedIn = repository.isLoggedInFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), null
    )
    val userName = repository.userNameFlow.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ""
    )

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.login(email, pass)
            if (result.isSuccess) onSuccess()
            else onError(result.exceptionOrNull()?.message ?: "Error al iniciar sesión")
        }
    }

    fun register(email: String, pass: String, name: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.register(email, pass, name)
            if (result.isSuccess) onSuccess()
            else onError(result.exceptionOrNull()?.message ?: "Error al registrar")
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onSuccess()
        }
    }
}

// Factory simple para inyectar el Repository sin Dagger/Hilt
class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(repository) as T
    }
}
