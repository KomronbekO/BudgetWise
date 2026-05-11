package com.example.budgetwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.budgetwise.ui.navigation.AppNavGraph
import com.example.budgetwise.ui.theme.BudgetWiseTheme

/**
 * Single-Activity entry point. Hosts the whole Compose tree behind the
 * BudgetWiseTheme; everything else is handled by the navigation graph.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BudgetWiseTheme {
                AppNavGraph()
            }
        }
    }
}
