package com.example.arch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class CounterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CounterContract.UiState())
    val uiState: StateFlow<CounterContract.UiState> = _uiState.asStateFlow()

    private val _sideEffects =
        MutableSharedFlow<CounterContract.SideEffect>(replay = 0, extraBufferCapacity = 1)
    val sideEffects: SharedFlow<CounterContract.SideEffect> = _sideEffects.asSharedFlow()

    init {
        loadFromServer()
    }

    fun onAction(action: CounterContract.UiAction) {
        when (action) {
            CounterContract.UiAction.OnRetryClicked -> loadFromServer()

            CounterContract.UiAction.OnIncrementClicked -> {
                _uiState.update { previous ->
                    val newCount = previous.count + 1
                    previous.copy(count = newCount)
                }
                emitToast("Incremented ✅")
            }

            CounterContract.UiAction.OnDecrementClicked -> {
                _uiState.update { previous ->
                    val newCount = (previous.count - 1).coerceAtLeast(0)
                    previous.copy(count = newCount)
                }
                emitToast("Decremented ✅")
            }

            CounterContract.UiAction.OnResetClicked -> {
                _uiState.update { previous ->
                    previous.copy(count = 0)
                }
                emitToast("Reset to 0")
            }
        }
    }

    private fun loadFromServer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            // Simulate a network call
            delay(1200)

            // Simulate success/failure (80% success)
            val isSuccess = Random.nextInt(0, 10) < 8

            if (isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        count = 3,
                        errorMessage = null
                    )
                }
                emitToast("Loaded from server ✅")
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Network error. Please retry."
                    )
                }
                emitToast("Load failed ❌")
            }
        }
    }

    private fun emitToast(message: String) {
        _sideEffects.tryEmit(CounterContract.SideEffect.ShowToast(message))
        // If you prefer “never drop”, use:
        // viewModelScope.launch { _sideEffects.emit(SideEffect.ShowToast(message)) }
    }
}
