package com.finwallet.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.finwallet.tracker.data.preferences.UserPreferences
import com.finwallet.tracker.domain.model.AppSettings
import com.finwallet.tracker.domain.model.ThemeMode
import com.finwallet.tracker.ui.navigation.FinNavHost
import com.finwallet.tracker.ui.theme.FinWalletTheme
import com.finwallet.tracker.work.ReminderScheduler
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by userPreferences.settings.collectAsStateWithLifecycle(
                initialValue = AppSettings(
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
            LaunchedEffect(settings) {
                reminderScheduler.sync(settings)
            }
            FinWalletTheme(themeMode = settings.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    FinNavHost()
                }
            }
        }
    }
}
