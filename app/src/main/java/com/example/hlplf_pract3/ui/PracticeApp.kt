package com.example.hlplf_pract3.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import com.example.hlplf_pract3.ui.screens.CalculatorScreen
import com.example.hlplf_pract3.ui.screens.DifferenceScreen
import com.example.hlplf_pract3.ui.screens.GuessNumberScreen
import com.example.hlplf_pract3.ui.screens.MenuScreen
import com.example.hlplf_pract3.ui.screens.RomanCalculatorScreen
import kotlinx.coroutines.launch

@Composable
fun PracticeApp() {
    var currentScreen by rememberSaveable { mutableStateOf(AppDestination.MENU) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = currentScreen != AppDestination.MENU) {
        currentScreen = AppDestination.MENU
    }

    Scaffold(
        topBar = {
            PracticeTopBar(
                destination = currentScreen,
                onBack = { currentScreen = AppDestination.MENU }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screenTransition"
            ) { destination ->
                when (destination) {
                    AppDestination.MENU -> MenuScreen(
                        onOpenScreen = { currentScreen = it }
                    )
                    AppDestination.DIFFERENCE -> DifferenceScreen()
                    AppDestination.GUESS_NUMBER -> GuessNumberScreen(
                        onMessage = { message ->
                            coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                        }
                    )
                    AppDestination.CALCULATOR -> CalculatorScreen(
                        onMessage = { message ->
                            coroutineScope.launch { snackbarHostState.showSnackbar(message) }
                        }
                    )
                    AppDestination.ROMAN_CALCULATOR -> RomanCalculatorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PracticeTopBar(
    destination: AppDestination,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (destination.subtitle.isNotBlank()) {
                    Text(
                        text = destination.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        navigationIcon = {
            if (destination != AppDestination.MENU) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад"
                    )
                }
            }
        }
    )
}
