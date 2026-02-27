package com.example.arch.ui

object CounterContract {

    data class UiState(
        val isLoading: Boolean = true,
        val count: Int = 0,
        val errorMessage: String? = null
    )

    sealed class UiAction {
        object OnRetryClicked : UiAction()
        object OnIncrementClicked : UiAction()
        object OnDecrementClicked : UiAction()
        object OnResetClicked : UiAction()
    }

    sealed class SideEffect {
        data class ShowToast(val message: String) : SideEffect()
    }
}
