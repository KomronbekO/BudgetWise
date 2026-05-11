package com.example.budgetwise.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.budgetwise.data.model.Transaction
import com.example.budgetwise.data.model.UiState
import com.example.budgetwise.data.repository.TransactionRepository
import com.example.budgetwise.di.ServiceLocator
import com.example.budgetwise.util.DateFormatter.toLocalDate
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

data class CategoryBucket(val category: String, val total: Double)

data class DashboardData(
    val monthTotal: Double,
    val byCategory: List<CategoryBucket>,
    val topExpenses: List<Transaction>
)

class DashboardViewModel(
    repo: TransactionRepository = ServiceLocator.transactionRepository
) : ViewModel() {

    val state: StateFlow<UiState<DashboardData>> = repo.observeAll()
        .map<List<Transaction>, UiState<DashboardData>> { txns ->
            val currentMonth = YearMonth.now()
            val thisMonth = txns.filter {
                val ld = it.date.toLocalDate()
                YearMonth.of(ld.year, ld.month) == currentMonth
            }
            val total = thisMonth.sumOf { it.amount }
            val byCategory = thisMonth.groupBy { it.category }
                .map { (cat, list) -> CategoryBucket(cat, list.sumOf { it.amount }) }
                .sortedByDescending { it.total }
            val topExpenses = thisMonth.sortedByDescending { it.amount }.take(5)
            UiState.Success(DashboardData(total, byCategory, topExpenses))
        }
        .onStart { emit(UiState.Loading) }
        .catch { emit(UiState.Error(it.message ?: "Unable to load dashboard")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)
}
