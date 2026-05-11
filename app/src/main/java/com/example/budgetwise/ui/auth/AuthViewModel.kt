package com.example.budgetwise.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.budgetwise.data.repository.AuthRepository
import com.example.budgetwise.di.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthFormState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isSubmitting: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val repo: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    private val _form = MutableStateFlow(AuthFormState())
    val form: StateFlow<AuthFormState> = _form.asStateFlow()

    val isSignedIn: StateFlow<Boolean> = repo.authState()
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repo.isSignedIn)

    fun onEmailChange(value: String) { _form.value = _form.value.copy(email = value, error = null) }
    fun onPasswordChange(value: String) { _form.value = _form.value.copy(password = value, error = null) }
    fun onDisplayNameChange(value: String) { _form.value = _form.value.copy(displayName = value, error = null) }

    fun signIn() {
        val state = _form.value
        if (!validate(state, requireDisplayName = false)) return
        viewModelScope.launch {
            _form.value = state.copy(isSubmitting = true, error = null)
            repo.signIn(state.email, state.password)
                .onFailure { _form.value = _form.value.copy(isSubmitting = false, error = friendly(it)) }
                .onSuccess { _form.value = AuthFormState() }
        }
    }

    fun signUp() {
        val state = _form.value
        if (!validate(state, requireDisplayName = true)) return
        viewModelScope.launch {
            _form.value = state.copy(isSubmitting = true, error = null)
            repo.signUp(state.email, state.password, state.displayName)
                .onFailure { _form.value = _form.value.copy(isSubmitting = false, error = friendly(it)) }
                .onSuccess { _form.value = AuthFormState() }
        }
    }

    fun signOut() = repo.signOut()

    private fun validate(state: AuthFormState, requireDisplayName: Boolean): Boolean {
        if (!state.email.contains('@')) { _form.value = state.copy(error = "Enter a valid email"); return false }
        if (state.password.length < 6) { _form.value = state.copy(error = "Password must be at least 6 characters"); return false }
        if (requireDisplayName && state.displayName.isBlank()) {
            _form.value = state.copy(error = "Display name required"); return false
        }
        return true
    }

    private fun friendly(t: Throwable): String = when {
        t.message?.contains("password", ignoreCase = true) == true -> "Invalid email or password"
        t.message?.contains("email", ignoreCase = true) == true -> "Invalid email address"
        t.message?.contains("network", ignoreCase = true) == true -> "Network error. Check your connection."
        else -> "Could not sign in. Please try again."
    }
}
