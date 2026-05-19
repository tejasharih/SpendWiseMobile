package com.tejas.spendwise.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tejas.spendwise.domain.Money
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.spendWiseDataStore by preferencesDataStore(name = "spendwise_settings")

data class UserPreferences(
    val monthlySavingsTarget: Money,
    val weeklyReviewReminderEnabled: Boolean,
    val hideSensitiveAmounts: Boolean,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val MonthlySavingsTargetCents = longPreferencesKey("monthly_savings_target_cents")
        val WeeklyReviewReminderEnabled = booleanPreferencesKey("weekly_review_reminder_enabled")
        val HideSensitiveAmounts = booleanPreferencesKey("hide_sensitive_amounts")
    }

    val preferences: Flow<UserPreferences> = context.spendWiseDataStore.data.map { values ->
        UserPreferences(
            monthlySavingsTarget = Money(values[Keys.MonthlySavingsTargetCents] ?: 35_000),
            weeklyReviewReminderEnabled = values[Keys.WeeklyReviewReminderEnabled] ?: true,
            hideSensitiveAmounts = values[Keys.HideSensitiveAmounts] ?: false,
        )
    }

    suspend fun setMonthlySavingsTarget(target: Money) {
        context.spendWiseDataStore.edit { values ->
            values[Keys.MonthlySavingsTargetCents] = target.cents
        }
    }

    suspend fun setWeeklyReviewReminderEnabled(enabled: Boolean) {
        context.spendWiseDataStore.edit { values ->
            values[Keys.WeeklyReviewReminderEnabled] = enabled
        }
    }

    suspend fun setHideSensitiveAmounts(enabled: Boolean) {
        context.spendWiseDataStore.edit { values ->
            values[Keys.HideSensitiveAmounts] = enabled
        }
    }
}
