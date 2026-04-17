package com.finwallet.tracker.ui.dashboard

import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.AppSettings
import com.finwallet.tracker.domain.model.PeriodSummary
import com.finwallet.tracker.domain.model.ThemeMode
import com.finwallet.tracker.domain.repository.ExpenseRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `emits ready state with summaries`() = runTest(dispatcher) {
        val prefs = mockk<UserPreferences>()
        val repo = mockk<ExpenseRepository>()
        every { prefs.settings } returns MutableStateFlow(
            AppSettings(
                currencyCode = "USD",
                themeMode = ThemeMode.SYSTEM,
                notificationsEnabled = true,
                weeklyReviewEnabled = true,
                dailyLogReminderEnabled = false,
                weeklyReviewHour = 9,
                dailyLogHour = 20,
                preferUsDateFormat = false,
                strictReceiptParsing = false,
            ),
        )
        every { repo.observeRecentExpenses(8) } returns flowOf(emptyList())
        coEvery {
            repo.previousMonthComparison(any(), any())
        } returns Pair(
            PeriodSummary(LocalDate.now(), LocalDate.now(), 1000L, "USD", 2),
            PeriodSummary(LocalDate.now(), LocalDate.now(), 800L, "USD", 1),
        )

        val vm = DashboardViewModel(repo, prefs)
        advanceUntilIdle()
        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1000L, state.monthSummary?.totalMinor)
        assertEquals(800L, state.previousMonthSummary?.totalMinor)
    }
}
