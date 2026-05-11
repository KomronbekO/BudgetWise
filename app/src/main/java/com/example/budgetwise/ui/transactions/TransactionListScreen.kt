package com.example.budgetwise.ui.transactions

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.budgetwise.data.model.UiState
import com.example.budgetwise.ui.components.EmptyState
import com.example.budgetwise.ui.components.ErrorState
import com.example.budgetwise.ui.components.LoadingState
import com.example.budgetwise.ui.components.TransactionRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(
    onAddClicked: () -> Unit,
    onScanClicked: () -> Unit,
    onItemClicked: (id: String) -> Unit,
    viewModel: TransactionViewModel = viewModel()
) {
    val state by viewModel.transactions.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Expenses") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClicked,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add") }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (val s = state) {
                is UiState.Loading -> LoadingState()
                is UiState.Error -> ErrorState(s.message)
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState("No expenses yet", "Tap + to add your first expense or scan a receipt")
                    } else {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(s.data, key = { it.id }) { txn ->
                                TransactionRow(
                                    transaction = txn,
                                    onClick = { onItemClicked(txn.id) }
                                )
                                Divider()
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = onScanClicked,
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.BottomStart)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Scan receipt")
            }
        }
    }
}
