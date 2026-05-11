package com.example.budgetwise

import android.app.Application
import com.example.budgetwise.di.ServiceLocator
import com.google.firebase.FirebaseApp

/**
 * Application class. Initialises Firebase and the ServiceLocator
 * (which needs an application Context for SharedPreferences).
 */
class BudgetWiseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        ServiceLocator.init(this)
    }
}
