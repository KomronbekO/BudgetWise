package com.example.budgetwise.data.repository

import com.example.budgetwise.data.remote.FirebaseAuthSource
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

/**
 * Repository for authentication.
 */
class AuthRepository(private val source: FirebaseAuthSource = FirebaseAuthSource()) {

    val currentUser: FirebaseUser? get() = source.currentUser
    val isSignedIn: Boolean get() = currentUser != null

    fun authState(): Flow<FirebaseUser?> = source.authState()

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> =
        runCatching { source.signIn(email.trim(), password) }

    suspend fun signUp(email: String, password: String, displayName: String): Result<FirebaseUser> =
        runCatching { source.signUp(email.trim(), password, displayName.trim()) }

    fun signOut() = source.signOut()
}
