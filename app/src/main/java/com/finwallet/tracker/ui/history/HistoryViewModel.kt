package com.finwallet.tracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.Category
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PaymentType
import com.finwallet.tracker.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import javax.inject.Inject

data class HistoryFilter(
    val from: LocalDate,
    val to: LocalDate,
    val categoryId: Long?,
    val paymentType: PaymentType?,
)

data class HistoryUiState(
    val filter: HistoryFilter,
    val currencyCode: String = "USD",
    val categories: List<Category> = emptyList(),
    val items: List<Expense> = emptyList(),
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    userPreferences: UserPreferences,
) : ViewModel() {

    private val today = LocalDate.now()
    private val defaultFrom = today.withDayOfMonth(1)

    private val filter = MutableStateFlow(
        HistoryFilter(
            from = defaultFrom,
            to = today,
            categoryId = null,
            paymentType = null,
        ),
    )

    val uiState: StateFlow<HistoryUiState> = combine(
        userPreferences.settings,
        filter,
        repository.observeCategories(),
    ) { settings, f, categories ->
        Triple(settings, f, categories)
    }
        .flatMapLatest { (settings, f, categories) ->
            repository.observeFilteredExpenses(
                from = f.from,
                to = f.to,
                categoryId = f.categoryId,
                paymentType = f.paymentType,
            ).map { expenses ->
                HistoryUiState(
                    filter = f,
                    currencyCode = settings.currencyCode,
                    categories = categories,
                    items = expenses,
                )
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HistoryUiState(
                filter = HistoryFilter(defaultFrom, today, null, null),
            ),
        )

    fun setRange(from: LocalDate, to: LocalDate) {
        filter.update { it.copy(from = from, to = to) }
    }

    fun setCategory(id: Long?) {
        filter.update { it.copy(categoryId = id) }
    }

    fun setPaymentType(type: PaymentType?) {
        filter.update { it.copy(paymentType = type) }
    }
}
