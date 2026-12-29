package com.finwallet.tracker.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.Category
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PaymentType
import com.finwallet.tracker.domain.repository.ExpenseRepository
import com.finwallet.tracker.domain.validation.ExpenseValidator
import com.finwallet.tracker.ui.util.MoneyFormat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ExpenseDetailUiState(
    val categories: List<Category> = emptyList(),
    val expense: Expense? = null,
    val amountInput: String = "",
    val amountMinor: Long? = null,
    val categoryId: Long? = null,
    val note: String = "",
    val merchant: String = "",
    val date: LocalDate = LocalDate.now(),
    val paymentType: PaymentType = PaymentType.CARD,
    val currencyCode: String = "USD",
    val validation: ExpenseValidator.ValidationResult = ExpenseValidator.ValidationResult(),
    val isSaving: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ExpenseDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ExpenseRepository,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val expenseId: Long = savedStateHandle.readExpenseId()

    private val _uiState = MutableStateFlow(ExpenseDetailUiState())
    val uiState: StateFlow<ExpenseDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                userPreferences.settings,
                repository.observeCategories(),
                repository.observeExpense(expenseId),
            ) { settings, categories, exp ->
                Triple(settings, categories, exp)
            }.collect { (settings, categories, exp) ->
                if (exp == null) {
                    _uiState.update { it.copy(expense = null, error = "Expense not found") }
                    return@collect
                }
                val amountStr = (exp.amountMinor / 100.0).toString()
                _uiState.update {
                    it.copy(
                        categories = categories,
                        expense = exp,
                        amountInput = amountStr,
                        amountMinor = exp.amountMinor,
                        categoryId = exp.categoryId,
                        note = exp.note.orEmpty(),
                        merchant = exp.merchant.orEmpty(),
                        date = exp.date,
                        paymentType = exp.paymentType,
                        currencyCode = settings.currencyCode,
                        error = null,
                    )
                }
            }
        }
    }

    fun onAmountChange(raw: String) {
        val minor = MoneyFormat.parseUserInputToMinor(raw)
        _uiState.update { it.copy(amountInput = raw, amountMinor = minor) }
    }

    fun onCategorySelected(id: Long) {
        _uiState.update { it.copy(categoryId = id) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onMerchantChange(merchant: String) {
        _uiState.update { it.copy(merchant = merchant) }
    }

    fun onDateChange(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
    }

    fun onPaymentTypeChange(type: PaymentType) {
        _uiState.update { it.copy(paymentType = type) }
    }

    fun save() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val base = currentState.expense ?: return@launch
            val validation = ExpenseValidator.validate(
                amountMinor = currentState.amountMinor,
                categoryId = currentState.categoryId,
                date = currentState.date,
                merchant = currentState.merchant,
                requireMerchant = false,
            )
            _uiState.update { it.copy(validation = validation) }
            if (!validation.isValid) return@launch

            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val updated = base.copy(
                    amountMinor = currentState.amountMinor!!,
                    categoryId = currentState.categoryId!!,
                    note = currentState.note.ifBlank { null },
                    merchant = currentState.merchant.ifBlank { null },
                    date = currentState.date,
                    paymentType = currentState.paymentType,
                )
                repository.upsertExpense(updated)
                _uiState.update { it.copy(isSaving = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, error = e.message ?: "Update failed")
                }
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            try {
                repository.deleteExpense(expenseId)
                _uiState.update { it.copy(isDeleted = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}

private fun SavedStateHandle.readExpenseId(): Long {
    get<Long>("expenseId")?.let { return it }
    get<String>("expenseId")?.toLongOrNull()?.let { return it }
    get<Int>("expenseId")?.toLong()?.let { return it }
    error("Missing expenseId in SavedStateHandle keys=${this.keys().joinToString()}")
}
