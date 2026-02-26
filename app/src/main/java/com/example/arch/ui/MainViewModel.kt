package com.example.arch.ui

import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlin.random.Random

class MainViewModel : ViewModel() {

    var backgroundColor by mutableStateOf(Color(0xFF101820))
        private set

    fun onChangeBackgroundClicked() {
        backgroundColor = generateRandomColor()
        Log.d("onChangeBackgroundClicked", "onChangeBackgroundClicked: inside $backgroundColor")
    }

    private fun generateRandomColor(): Color {
        val randomHex = Random.nextLong(until = 0xffffffff)
        return Color(randomHex)
    }
}