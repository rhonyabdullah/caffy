package com.app.caffy.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.app.caffy.CaffyApplication
import com.app.caffy.data.local.database.CaffeineType
import com.app.caffy.data.repository.CaffeineRepository
import com.app.caffy.ui.base.BaseViewModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: CaffeineRepository
) : BaseViewModel<SettingsState, SettingsIntent, SettingsEffect>(SettingsState()) {

    init {
        handleIntent(SettingsIntent.LoadSettings)
    }

    override fun handleIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.LoadSettings -> loadSettings()
            is SettingsIntent.UpdateDailyLimit -> updateDailyLimit(intent.limit)
            is SettingsIntent.AddCaffeineType -> addCaffeineType(intent.name, intent.amountMg, intent.icon)
            is SettingsIntent.DeleteCaffeineType -> deleteCaffeineType(intent.caffeineType)
        }
    }

    private fun loadSettings() {
        setState { copy(isLoading = true) }
        
        combine(
            repository.dailyCaffeineLimit,
            repository.getAllCaffeineTypes()
        ) { limit, types ->
            Pair(limit, types)
        }.onEach { (limit, types) ->
            setState {
                copy(
                    isLoading = false,
                    dailyLimit = limit,
                    caffeineTypes = types,
                    error = null
                )
            }
        }.catch { e ->
            setState { copy(isLoading = false, error = e.message) }
            setEffect { SettingsEffect.ShowToast("Failed to load settings: ${e.message}") }
        }.launchIn(viewModelScope)
    }

    private fun updateDailyLimit(limit: Int) {
        viewModelScope.launch {
            try {
                repository.setDailyCaffeineLimit(limit)
                // UI update happens via flow collection in loadSettings
            } catch (e: Exception) {
                setEffect { SettingsEffect.ShowToast("Failed to update limit: ${e.message}") }
            }
        }
    }

    private fun addCaffeineType(name: String, amountMg: Int, icon: String) {
        viewModelScope.launch {
            try {
                repository.insertCaffeineType(
                    CaffeineType(name = name, amountMg = amountMg, icon = icon)
                )
                setEffect { SettingsEffect.ShowToast("Added $name") }
            } catch (e: Exception) {
                setEffect { SettingsEffect.ShowToast("Failed to add type: ${e.message}") }
            }
        }
    }

    private fun deleteCaffeineType(caffeineType: CaffeineType) {
        viewModelScope.launch {
            try {
                repository.deleteCaffeineType(caffeineType)
                setEffect { SettingsEffect.ShowToast("Deleted ${caffeineType.name}") }
            } catch (e: Exception) {
                setEffect { SettingsEffect.ShowToast("Failed to delete type: ${e.message}") }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CaffyApplication)
                val repository = application.container.caffeineRepository
                SettingsViewModel(repository)
            }
        }
    }
}
