package com.example.budgetwise.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.budgetwise.data.model.Transaction
import com.example.budgetwise.data.model.UiState
import com.example.budgetwise.data.repository.TransactionRepository
import com.example.budgetwise.di.ServiceLocator
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Single ViewModel for the Transactions feature: list + add/edit form + delete.
 */
class TransactionViewModel(
    private val repo: TransactionRepository = ServiceLocator.transactionRepository
) : ViewModel() {

    val transactions: StateFlow<UiState<List<Transaction>>> = repo.observeAll()
        .map<List<Transaction>, UiState<List<Transaction>>> { UiState.Success(it) }
        .onStart { emit(UiState.Loading) }
        .catch { emit(UiState.Error(it.message ?: "Unable to load expenses")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private val _form = MutableStateFlow(TransactionFormState())
    val form: StateFlow<TransactionFormState> = _form.asStateFlow()

    fun loadForEdit(transaction: Transaction) {
        _form.value = TransactionFormState(
            id = transaction.id,
            amount = transaction.amount.toString(),
            category = transaction.category,
            description = transaction.description,
            date = transaction.date,
            isEditing = true
        )
    }

    fun startNewWithPrefill(amount: Double?, date: Timestamp?) {
        _form.value = TransactionFormState(
            amount = amount?.let { "%.2f".format(it) } ?: "",
            date = date ?: Timestamp.now()
        )
    }

    fun resetForm() { _form.value = TransactionFormState() }

    fun onAmountChange(value: String) { _form.value = _form.value.copy(amount = value, error = null) }
    fun onCategoryChange(value: String) { _form.value = _form.value.copy(category = value, error = null) }
    fun onDescriptionChange(value: String) { _form.value = _form.value.copy(description = value, error = null) }
    fun onDateChange(value: Timestamp) { _form.value = _form.value.copy(date = value, error = null) }

    suspend fun save(): Boolean {
        val state = _form.value
        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            _form.value = state.copy(error = "Amount must be greater than 0"); return false
        }
        if (amount >= 1_000_000_000.0) {
            _form.value = state.copy(error = "Amount is too large"); return false
        }
        if (state.description.length > 100) {
            _form.value = state.copy(error = "Description too long (max 100)"); return false
        }
        _form.value = state.copy(isSubmitting = true, error = null)

        val txn = Transaction(
            id = state.id,
            amount = amount,
            currency = ServiceLocator.userPreferences.currency.value,
            category = state.category.ifBlank { "Other" },
            description = state.description.trim(),
            date = state.date
        )
        val result =
            if (state.isEditing) repo.update(txn).map { Unit }
            else repo.add(txn).map { Unit }

        return result.fold(
            onSuccess = { _form.value = TransactionFormState(); true },
            onFailure = {
                _form.value = _form.value.copy(isSubmitting = false, error = it.message ?: "Could not save")
                false
            }
        )
    }

    fun delete(transaction: Transaction) {
        viewModelScope.launch { repo.delete(transaction.id) }
    }
}

data class TransactionFormState(
    val id: String = "",
    val amount: String = "",
    val category: String = "Other",
    val description: String = "",
    val date: Timestamp = Timestamp.now(),
    val isEditing: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null
)
