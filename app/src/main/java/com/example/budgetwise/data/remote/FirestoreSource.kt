package com.example.budgetwise.data.remote

import com.example.budgetwise.data.model.Transaction
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Direct Firestore wrapper for the transactions subcollection.
 * Path: users/{uid}/transactions/{txnId}.
 */
class FirestoreSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private fun txCollection(uid: String) =
        firestore.collection("users").document(uid).collection("transactions")

    fun observeTransactions(uid: String): Flow<List<Transaction>> = callbackFlow {
        val registration = txCollection(uid)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val list = snapshot?.toObjects(Transaction::class.java).orEmpty()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun addTransaction(uid: String, transaction: Transaction): String {
        val doc = txCollection(uid).add(transaction.copy(updatedAt = Timestamp.now())).await()
        return doc.id
    }

    suspend fun updateTransaction(uid: String, transaction: Transaction) {
        require(transaction.id.isNotBlank()) { "Transaction must have id for update" }
        txCollection(uid)
            .document(transaction.id)
            .set(transaction.copy(updatedAt = Timestamp.now()))
            .await()
    }

    suspend fun deleteTransaction(uid: String, id: String) {
        require(id.isNotBlank()) { "Transaction id required for delete" }
        txCollection(uid).document(id).delete().await()
    }
}
