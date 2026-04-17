package com.finwallet.tracker.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.Category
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

data class CategorySlice(
    val category: Category,
    val totalMinor: Long,
)

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val currencyCode: String = "USD",
    val rangeLabel: String = "",
    val from: LocalDate = LocalDate.now(),
    val to: LocalDate = LocalDate.now(),
    val monthSummary: PeriodSummary? = null,
    val previousMonthSummary: PeriodSummary? = null,
    val categorySlices: List<CategorySlice> = emptyList(),
    val dailySeries: List<Pair<LocalDate, Long>> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val userPreferences: UserPreferences,
) : ViewModel() {

    private val range = MutableStateFlow(defaultMonthRange())

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                userPreferences.settings,
                range,
                repository.observeCategories(),
            ) { settings, r, categories ->
                Triple(settings, r, categories)
            }.collect { (settings, r, categories) ->
                try {
                    val totals = repository.categoryTotalsBetween(r.first, r.second)
                    val daily = repository.dailyTotalsBetween(r.first, r.second)
                    val monthStart = r.first.with(TemporalAdjusters.firstDayOfMonth())
                    val (cur, prev) = repository.previousMonthComparison(
                        monthStart,
                        settings.currencyCode,
                    )
                    val slices = categories.mapNotNull { cat ->
                        val total = totals[cat.id] ?: return@mapNotNull null
                        if (total <= 0L) return@mapNotNull null
                        CategorySlice(cat, total)
                    }.sortedByDescending { it.totalMinor }

                    _uiState.value = AnalyticsUiState(
                        isLoading = false,
                        currencyCode = settings.currencyCode,
                        rangeLabel = "${r.first} → ${r.second}",
                        from = r.first,
                        to = r.second,
                        monthSummary = cur,
                        previousMonthSummary = prev,
                        categorySlices = slices,
                        dailySeries = daily,
                        error = null,
                    )
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message)
                    }
                }
            }
        }
    }

    fun setMonth(dateInMonth: LocalDate) {
        range.value = Pair(
            dateInMonth.with(TemporalAdjusters.firstDayOfMonth()),
            dateInMonth.with(TemporalAdjusters.lastDayOfMonth()),
        )
    }
}

private fun defaultMonthRange(): Pair<LocalDate, LocalDate> {
    val today = LocalDate.now()
    return Pair(
        today.with(TemporalAdjusters.firstDayOfMonth()),
        today.with(TemporalAdjusters.lastDayOfMonth()),
    )
}
