package com.example.arch

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.arch.ui.CounterContract
import com.example.arch.ui.CounterViewModel
import com.example.arch.ui.theme.ArchTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ArchTheme {
                val viewModel: CounterViewModel = viewModel()

                val context = LocalContext.current

                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    viewModel.sideEffects.collect { effect ->
                        when (effect) {
                            is CounterContract.SideEffect.ShowToast -> {
                                Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                CounterScreen(
                    uiState = uiState,
                    onAction = viewModel::onAction
                )
            }
        }
    }
}

@Composable
private fun CounterScreen(
    uiState: CounterContract.UiState,
    onAction: (CounterContract.UiAction) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF5F7FF), Color(0xFFE8EEFF))
                )
            )
            .padding(20.dp)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = Color(0xFF2563EB),
                modifier = Modifier.align(Alignment.Center)
            )
            return
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            uiState.errorMessage?.let { error ->
                Text(text = error, color = Color(0xFFB91C1C))
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2563EB),
                        contentColor = Color.White
                    ),
                    onClick = { onAction(CounterContract.UiAction.OnRetryClicked) }
                ) {
                    Text("Retry")
                }
                return
            }

            Text(
                text = "Count: ${uiState.count}",
                color = Color(0xFF0F172A),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626),
                        contentColor = Color.White
                    ),
                    onClick = { onAction(CounterContract.UiAction.OnDecrementClicked) }
                ) { Text("-") }
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF16A34A),
                        contentColor = Color.White
                    ),
                    onClick = { onAction(CounterContract.UiAction.OnIncrementClicked) }
                ) { Text("+") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF9A3412)
                ),
                onClick = { onAction(CounterContract.UiAction.OnResetClicked) }
            ) {
                Text("Reset")
            }
        }
    }
}
