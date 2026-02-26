package com.example.arch.ui

object CounterContract {

    data class UiState(
        val isLoading: Boolean = true,
        val count: Int = 0,
        val errorMessage: String? = null
    )

    sealed interface UiAction {
        data object OnRetryClicked : UiAction
        data object OnIncrementClicked : UiAction
        data object OnDecrementClicked : UiAction
        data object OnResetClicked : UiAction
    }

    sealed interface SideEffect {
        data class ShowToast(val message: String) : SideEffect
    }
}
