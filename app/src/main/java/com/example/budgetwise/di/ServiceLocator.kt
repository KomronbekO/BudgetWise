package com.example.budgetwise.di

import android.content.Context
import com.example.budgetwise.data.local.UserPreferences
import com.example.budgetwise.data.remote.FirebaseAuthSource
import com.example.budgetwise.data.remote.FirestoreSource
import com.example.budgetwise.data.remote.MlKitOcrSource
import com.example.budgetwise.data.repository.AuthRepository
import com.example.budgetwise.data.repository.TransactionRepository

/**
 * Manual dependency container. Initialised from BudgetWiseApp.onCreate
 * so anything that needs a Context (e.g. SharedPreferences) can be wired
 * lazily without having to plumb the Application down through the UI.
 */
object ServiceLocator {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val firebaseAuthSource by lazy { FirebaseAuthSource() }
    private val firestoreSource by lazy { FirestoreSource() }
    val mlKitOcrSource: MlKitOcrSource by lazy { MlKitOcrSource() }

    val authRepository: AuthRepository by lazy { AuthRepository(firebaseAuthSource) }
    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(firestoreSource, authRepository)
    }

    val userPreferences: UserPreferences by lazy { UserPreferences(appContext) }
}
