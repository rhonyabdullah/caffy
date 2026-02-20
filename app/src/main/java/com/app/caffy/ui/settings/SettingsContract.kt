package com.app.caffy.ui.settings

import com.app.caffy.data.local.database.CaffeineType
import com.app.caffy.ui.base.UiEffect
import com.app.caffy.ui.base.UiIntent
import com.app.caffy.ui.base.UiState

data class SettingsState(
    val isLoading: Boolean = false,
    val dailyLimit: Int = 400,
    val caffeineTypes: List<CaffeineType> = emptyList(),
    val error: String? = null
) : UiState

sealed class SettingsIntent : UiIntent {
    data object LoadSettings : SettingsIntent()
    data class UpdateDailyLimit(val limit: Int) : SettingsIntent()
    data class AddCaffeineType(val name: String, val amountMg: Int, val icon: String) : SettingsIntent()
    data class DeleteCaffeineType(val caffeineType: CaffeineType) : SettingsIntent()
}

sealed class SettingsEffect : UiEffect {
    data class ShowToast(val message: String) : SettingsEffect()
}
