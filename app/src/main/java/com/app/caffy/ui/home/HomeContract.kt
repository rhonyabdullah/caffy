package com.app.caffy.ui.home

import com.app.caffy.data.local.database.CaffeineType
import com.app.caffy.data.local.database.IntakeEntry
import com.app.caffy.ui.base.UiEffect
import com.app.caffy.ui.base.UiIntent
import com.app.caffy.ui.base.UiState

data class HomeState(
    val isLoading: Boolean = false,
    val dailyLimit: Int = 400,
    val todayTotal: Int = 0,
    val history: List<IntakeEntryWithIcon> = emptyList(),
    val caffeineTypes: List<CaffeineType> = emptyList(),
    val error: String? = null
) : UiState

data class IntakeEntryWithIcon(
    val entry: IntakeEntry,
    val typeName: String,
    val typeIcon: String
)

sealed class HomeIntent : UiIntent {
    data object LoadData : HomeIntent()
    data class AddIntake(val caffeineType: CaffeineType) : HomeIntent()
    data class DeleteIntake(val entry: IntakeEntry) : HomeIntent()
    data object NavigateToSettings : HomeIntent()
}

sealed class HomeEffect : UiEffect {
    data class ShowToast(val message: String) : HomeEffect()
    data object NavigateToSettings : HomeEffect()
}
