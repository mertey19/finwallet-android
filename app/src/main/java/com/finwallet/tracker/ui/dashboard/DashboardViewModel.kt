package com.finwallet.tracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.Expense
import com.finwallet.tracker.domain.model.PeriodSummary
import com.finwallet.tracker.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val currencyCode: String = "USD",
    val monthSummary: PeriodSummary? = null,
    val previousMonthSummary: PeriodSummary? = null,
    val recent: List<Expense> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                userPreferences.settings,
                repository.observeRecentExpenses(8),
            ) { settings, recent ->
                Pair(settings, recent)
            }.collect { (settings, recent) ->
                val today = LocalDate.now()
                val monthStart = today.with(TemporalAdjusters.firstDayOfMonth())
                val (currentMonth, previousMonth) = repository.previousMonthComparison(
                    monthStart,
                    settings.currencyCode,
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currencyCode = settings.currencyCode,
                        monthSummary = currentMonth,
                        previousMonthSummary = previousMonth,
                        recent = recent,
                        error = null,
                    )
                }
            }
        }
    }
}
