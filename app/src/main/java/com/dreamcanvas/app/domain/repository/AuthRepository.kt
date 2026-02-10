package com.dreamcanvas.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isUserLoggedIn: Flow<Boolean>
    val currentUserId: String?

    suspend fun debugLogin() // Fake login for testing logic
    suspend fun signInAnonymously(): Result<Unit>
    suspend fun signInWithEmail(email: String, password: String): Result<Unit>
    suspend fun signUpWithEmail(email: String, password: String): Result<Unit>
    suspend fun signInWithGoogle(): Result<Unit> // Added Google Sign-In
    suspend fun signOut()
}
