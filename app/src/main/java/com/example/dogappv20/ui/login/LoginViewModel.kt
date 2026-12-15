package com.example.dogappv20.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogappv20.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val registering: Boolean = false,
    val authenticated: Boolean = false,
    val error: String? = null
) {
    val enabled get() = email.isNotBlank() && password.isNotEmpty() && !loading && !authenticated
}

@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(LoginState())
    val state = mutableState.asStateFlow()

    fun changeEmail(value: String) {
        mutableState.update { it.copy(email = value.take(40), error = null) }
    }

    fun changePassword(value: String) {
        mutableState.update { it.copy(password = value.filter { char -> char in '0'..'9' }.take(6), error = null) }
    }

    fun consumeError() {
        mutableState.update { it.copy(error = null) }
    }

    fun submit(register: Boolean) {
        val input = state.value
        if (!input.enabled) return
        mutableState.update { it.copy(loading = true, registering = register, error = null) }
        viewModelScope.launch {
            try {
                if (register) repository.register(input.email.trim(), input.password)
                else repository.login(input.email.trim(), input.password)
                mutableState.value = LoginState(authenticated = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = if (register) "Error en el registro" else "Login incorrecto"
                mutableState.update { it.copy(loading = false, registering = false, error = message) }
            }
        }
    }
}
