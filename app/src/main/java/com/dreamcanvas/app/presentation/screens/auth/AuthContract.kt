package com.dreamcanvas.app.presentation.screens.auth

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
    val message: String? = null
) {
    companion object {
        val Idle = AuthUiState()
    }
}

sealed class AuthEvent {
    data class EmailChanged(val email: String) : AuthEvent()
    data class PasswordChanged(val password: String) : AuthEvent()
    object SignIn : AuthEvent()
    object SignUp : AuthEvent()
    object SignInWithGoogle : AuthEvent() // Added Google Sign-In
    object SignInAnonymous : AuthEvent()
}
