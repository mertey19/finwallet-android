package com.finwallet.tracker.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.ocr.OcrDraftStore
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

data class AddExpenseUiState(
    val categories: List<Category> = emptyList(),
    val amountInput: String = "",
    val amountMinor: Long? = null,
    val categoryId: Long? = null,
    val note: String = "",
    val merchant: String = "",
    val date: LocalDate = LocalDate.now(),
    val paymentType: PaymentType = PaymentType.CARD,
    val currencyCode: String = "USD",
    val ocrRawText: String? = null,
    val validation: ExpenseValidator.ValidationResult = ExpenseValidator.ValidationResult(),
    val isSaving: Boolean = false,
    val saveComplete: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val userPreferences: UserPreferences,
    private val ocrDraftStore: OcrDraftStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val draft = ocrDraftStore.consume()
            var draftApplied = false
            combine(
                userPreferences.settings,
                repository.observeCategories(),
            ) { settings, categories ->
                val defaultCat = categories.firstOrNull { it.name == "Other" }
                    ?: categories.firstOrNull()
                _uiState.update { current ->
                    var next = current.copy(
                        categories = categories,
                        currencyCode = settings.currencyCode,
                        categoryId = current.categoryId ?: defaultCat?.id,
                    )
                    if (!draftApplied && draft != null) {
                        draftApplied = true
                        val amtStr = draft.amountMinor?.let { m -> (m / 100.0).toString() } ?: ""
                        val taxNote = draft.taxMinor?.let { taxMinor ->
                            "Parsed tax: ${taxMinor / 100.0}"
                        }
                        val combinedNote = listOfNotNull(taxNote, current.note.ifBlank { null })
                            .joinToString("\n")
                        next = next.copy(
                            amountInput = amtStr,
                            amountMinor = draft.amountMinor ?: next.amountMinor,
                            merchant = draft.merchant ?: next.merchant,
                            date = draft.date ?: next.date,
                            note = combinedNote,
                            ocrRawText = draft.ocrRaw,
                        )
                    }
                    next
                }
            }.collect { }
        }
    }

    fun onAmountChange(raw: String) {
        val minor = MoneyFormat.parseUserInputToMinor(raw)
        _uiState.update {
            it.copy(amountInput = raw, amountMinor = minor)
        }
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

    fun applyDraft(
        amountMinor: Long?,
        merchant: String?,
        date: LocalDate?,
        note: String?,
        ocrRaw: String?,
    ) {
        _uiState.update { s ->
            val amtStr = amountMinor?.let { (it / 100.0).toString() } ?: s.amountInput
            s.copy(
                amountInput = amtStr,
                amountMinor = amountMinor ?: s.amountMinor,
                merchant = merchant ?: s.merchant,
                date = date ?: s.date,
                note = note ?: s.note,
            )
        }
    }

    fun save() {
        viewModelScope.launch {
            val s = _uiState.value
            val validation = ExpenseValidator.validate(
                amountMinor = s.amountMinor,
                categoryId = s.categoryId,
                date = s.date,
                merchant = s.merchant,
                requireMerchant = false,
            )
            _uiState.update { it.copy(validation = validation) }
            if (!validation.isValid) return@launch

            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val expense = Expense(
                    id = 0L,
                    amountMinor = s.amountMinor!!,
                    currencyCode = s.currencyCode,
                    categoryId = s.categoryId!!,
                    categoryName = "",
                    note = s.note.ifBlank { null },
                    merchant = s.merchant.ifBlank { null },
                    date = s.date,
                    paymentType = s.paymentType,
                    ocrRawText = s.ocrRawText,
                    createdAt = 0L,
                )
                repository.upsertExpense(expense)
                _uiState.update { it.copy(isSaving = false, saveComplete = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, error = e.message ?: "Could not save expense")
                }
            }
        }
    }

    fun consumeSaveComplete() {
        _uiState.update { it.copy(saveComplete = false) }
    }
}
