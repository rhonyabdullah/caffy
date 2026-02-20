package com.app.caffy.ui.home

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.app.caffy.CaffyApplication
import com.app.caffy.data.local.database.CaffeineType
import com.app.caffy.data.local.database.IntakeEntry
import com.app.caffy.data.repository.CaffeineRepository
import com.app.caffy.ui.base.BaseViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class HomeViewModel(
    private val repository: CaffeineRepository
) : BaseViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    init {
        handleIntent(HomeIntent.LoadData)
    }

    override fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadData -> loadData()
            is HomeIntent.AddIntake -> addIntake(intent.caffeineType)
            is HomeIntent.DeleteIntake -> deleteIntake(intent.entry)
            is HomeIntent.NavigateToSettings -> setEffect { HomeEffect.NavigateToSettings }
        }
    }

    private fun loadData() {
        setState { copy(isLoading = true) }

        val today = LocalDate.now()
        val startOfDay = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endOfDay = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

        combine(
            repository.dailyCaffeineLimit,
            repository.getIntakeEntriesByDateRange(startOfDay, endOfDay),
            repository.getAllCaffeineTypes()
        ) { limit, intakes, types ->
            val total = intakes.sumOf { it.amountMg }
            val historyWithIcons = intakes.map { entry ->
                val type = types.find { it.id == entry.caffeineTypeId }
                IntakeEntryWithIcon(
                    entry = entry,
                    typeName = type?.name ?: "Unknown",
                    typeIcon = type?.icon ?: ""
                )
            }
            Triple(limit, total, historyWithIcons to types)
        }.onEach { (limit, total, pair) ->
            val (history, types) = pair
            setState {
                copy(
                    isLoading = false,
                    dailyLimit = limit,
                    todayTotal = total,
                    history = history,
                    caffeineTypes = types,
                    error = null
                )
            }
        }.catch { e ->
            setState { copy(isLoading = false, error = e.message) }
            setEffect { HomeEffect.ShowToast("Failed to load data: ${e.message}") }
        }.launchIn(viewModelScope)
    }

    private fun addIntake(caffeineType: CaffeineType) {
        viewModelScope.launch {
            try {
                repository.insertIntakeEntry(
                    IntakeEntry(
                        caffeineTypeId = caffeineType.id,
                        amountMg = caffeineType.amountMg,
                        timestamp = System.currentTimeMillis()
                    )
                )
                setEffect { HomeEffect.ShowToast("Added ${caffeineType.amountMg}mg of ${caffeineType.name}") }
            } catch (e: Exception) {
                setEffect { HomeEffect.ShowToast("Failed to add intake: ${e.message}") }
            }
        }
    }

    private fun deleteIntake(entry: IntakeEntry) {
        viewModelScope.launch {
            try {
                repository.deleteIntakeEntry(entry)
                setEffect { HomeEffect.ShowToast("Deleted entry") }
            } catch (e: Exception) {
                setEffect { HomeEffect.ShowToast("Failed to delete entry: ${e.message}") }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CaffyApplication)
                val repository = application.container.caffeineRepository
                HomeViewModel(repository)
            }
        }
    }
}
