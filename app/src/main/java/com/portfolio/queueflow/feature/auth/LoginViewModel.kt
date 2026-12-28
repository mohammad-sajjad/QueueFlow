package com.portfolio.queueflow.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.portfolio.queueflow.domain.auth.AuthRepository
import com.portfolio.queueflow.domain.auth.SignInResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LoginError { REQUIRED, INVALID }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val busy: Boolean = false,
    val error: LoginError? = null,
)

sealed interface LoginUiAction {
    data class EmailChanged(val value: String) : LoginUiAction
    data class PasswordChanged(val value: String) : LoginUiAction
    data object TogglePassword : LoginUiAction
    data object Submit : LoginUiAction
}

sealed interface LoginUiEffect {
    data object SignedIn : LoginUiEffect
}

@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val mutable = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = mutable
    private val effectsChannel = Channel<LoginUiEffect>(Channel.BUFFERED)
    val effects = effectsChannel.receiveAsFlow()

    fun onAction(action: LoginUiAction) {
        when (action) {
            is LoginUiAction.EmailChanged -> mutable.update { it.copy(email = action.value, error = null) }
            is LoginUiAction.PasswordChanged -> mutable.update { it.copy(password = action.value, error = null) }
            LoginUiAction.TogglePassword -> mutable.update { it.copy(passwordVisible = !it.passwordVisible) }
            LoginUiAction.Submit -> submit()
        }
    }

    private fun submit() {
        val current = mutable.value
        if (current.busy) return
        if (current.email.isBlank() || current.password.isBlank()) {
            mutable.update { it.copy(error = LoginError.REQUIRED) }
            return
        }
        viewModelScope.launch {
            mutable.update { it.copy(busy = true, error = null) }
            val result = runCatching { repository.signIn(current.email, current.password) }
                .getOrDefault(SignInResult.InvalidCredentials)
            when (result) {
                is SignInResult.Success -> effectsChannel.send(LoginUiEffect.SignedIn)
                SignInResult.InvalidCredentials -> mutable.update { it.copy(error = LoginError.INVALID) }
            }
            mutable.update { it.copy(busy = false) }
        }
    }
}
