package com.example.budgetwise.data.repository

import com.example.budgetwise.data.model.Transaction
import com.example.budgetwise.data.remote.FirestoreSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * Repository for transactions. Combines the AuthRepository (to know
 * the current uid) with FirestoreSource.
 */
class TransactionRepository(
    private val firestore: FirestoreSource = FirestoreSource(),
    private val auth: AuthRepository = AuthRepository()
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAll(): Flow<List<Transaction>> =
        auth.authState().flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else firestore.observeTransactions(user.uid)
        }

    suspend fun add(transaction: Transaction): Result<String> = runCatching {
        firestore.addTransaction(requireUid(), transaction)
    }

    suspend fun update(transaction: Transaction): Result<Unit> = runCatching {
        firestore.updateTransaction(requireUid(), transaction)
    }

    suspend fun delete(id: String): Result<Unit> = runCatching {
        firestore.deleteTransaction(requireUid(), id)
    }

    private fun requireUid(): String =
        auth.currentUser?.uid ?: error("Not signed in")
}
