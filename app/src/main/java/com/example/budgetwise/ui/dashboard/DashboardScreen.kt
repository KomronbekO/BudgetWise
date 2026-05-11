package com.example.budgetwise.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.budgetwise.data.model.Category
import com.example.budgetwise.data.model.UiState
import com.example.budgetwise.di.ServiceLocator
import com.example.budgetwise.ui.components.ColoredDot
import com.example.budgetwise.ui.components.DonutChart
import com.example.budgetwise.ui.components.DonutSlice
import com.example.budgetwise.ui.components.EmptyState
import com.example.budgetwise.ui.components.ErrorState
import com.example.budgetwise.ui.components.LoadingState
import com.example.budgetwise.ui.components.TransactionRow
import com.example.budgetwise.util.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onItemClicked: (id: String) -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val currency by ServiceLocator.userPreferences.currency.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("Dashboard") }) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = state) {
                is UiState.Loading -> LoadingState()
                is UiState.Error -> ErrorState(s.message)
                is UiState.Success -> DashboardContent(s.data, currency, onItemClicked)
            }
        }
    }
}

@Composable
private fun DashboardContent(
    data: DashboardData,
    currency: String,
    onItemClicked: (id: String) -> Unit
) {
    if (data.monthTotal == 0.0) {
        EmptyState("No expenses this month", "Add an expense to see your dashboard.")
        return
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                "Total this month",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                CurrencyFormatter.format(data.monthTotal, currency),
                style = MaterialTheme.typography.displaySmall
            )
        }

        if (data.byCategory.isNotEmpty()) {
            val slices = data.byCategory.map { bucket ->
                val cat = Category.byName(bucket.category)
                DonutSlice(bucket.total, cat.color, bucket.category)
            }
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                DonutChart(
                    slices = slices,
                    centerLabel = "${data.byCategory.size} cats"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                data.byCategory.forEach { bucket ->
                    val cat = Category.byName(bucket.category)
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ColoredDot(cat.color)
                        Text(bucket.category, Modifier.weight(1f))
                        Text(CurrencyFormatter.format(bucket.total, currency))
                    }
                }
            }
        }

        if (data.topExpenses.isNotEmpty()) {
            Text("Top expenses", style = MaterialTheme.typography.titleMedium)
            data.topExpenses.forEach { txn ->
                TransactionRow(transaction = txn, onClick = { onItemClicked(txn.id) })
                Divider()
            }
        }
    }
}
