package com.example.budgetwise.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Firestore-backed expense record. Stored at
 * users/{uid}/transactions/{txnId} so every document is implicitly
 * scoped to the signed-in user.
 */
data class Transaction(
    @DocumentId val id: String = "",
    val amount: Double = 0.0,
    val currency: String = "GBP",
    val category: String = "Other",
    val description: String = "",
    val date: Timestamp = Timestamp.now(),
    val receiptUrl: String? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)
