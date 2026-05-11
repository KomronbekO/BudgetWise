package com.example.budgetwise.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Predefined expense categories.
 */
data class Category(
    val name: String,
    val icon: ImageVector,
    val color: Color
) {
    companion object {
        val DEFAULTS: List<Category> = listOf(
            Category("Groceries", Icons.Filled.LocalGroceryStore, Color(0xFF43A047)),
            Category("Eating out", Icons.Filled.Restaurant, Color(0xFFEF6C00)),
            Category("Transport", Icons.Filled.DirectionsBus, Color(0xFF1E88E5)),
            Category("Shopping", Icons.Filled.ShoppingBag, Color(0xFFD81B60)),
            Category("Entertainment", Icons.Filled.Movie, Color(0xFF8E24AA)),
            Category("Education", Icons.Filled.School, Color(0xFF5E35B1)),
            Category("Gaming", Icons.Filled.SportsEsports, Color(0xFF00897B)),
            Category("Other", Icons.Filled.MoreHoriz, Color(0xFF607D8B))
        )

        fun byName(name: String): Category =
            DEFAULTS.firstOrNull { it.name == name } ?: DEFAULTS.last()
    }
}
