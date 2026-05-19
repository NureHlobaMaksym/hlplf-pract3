package com.example.hlplf_pract3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hlplf_pract3.domain.checkGuess
import com.example.hlplf_pract3.domain.createSecretNumber
import com.example.hlplf_pract3.domain.filterIntegerInput
import com.example.hlplf_pract3.domain.validateGuessCode
import com.example.hlplf_pract3.ui.components.MessageCard
import com.example.hlplf_pract3.ui.components.ScreenColumn
import com.example.hlplf_pract3.ui.components.SectionCard

private enum class CellFeedback {
    Empty,
    Correct,
    Present,
    Absent
}

@Composable
fun GuessNumberScreen(
    onMessage: (String) -> Unit
) {
    var secretNumber by rememberSaveable { mutableStateOf(createSecretNumber()) }
    var d1 by rememberSaveable { mutableStateOf("") }
    var d2 by rememberSaveable { mutableStateOf("") }
    var d3 by rememberSaveable { mutableStateOf("") }
    var d4 by rememberSaveable { mutableStateOf("") }
    var attemptsCount by rememberSaveable { mutableStateOf(0) }
    var statusText by rememberSaveable { mutableStateOf(" ") }
    var gameWon by rememberSaveable { mutableStateOf(false) }
    var cellFeedback by remember { mutableStateOf(List(4) { CellFeedback.Empty }) }

    val focus1 = remember { FocusRequester() }
    val focus2 = remember { FocusRequester() }
    val focus3 = remember { FocusRequester() }
    val focus4 = remember { FocusRequester() }

    fun currentGuess(): String = "$d1$d2$d3$d4"

    fun resetGame() {
        secretNumber = createSecretNumber()
        d1 = ""
        d2 = ""
        d3 = ""
        d4 = ""
        attemptsCount = 0
        statusText = " "
        gameWon = false
        cellFeedback = List(4) { CellFeedback.Empty }
    }

    LaunchedEffect(secretNumber) {
        focus1.requestFocus()
    }

    ScreenColumn {
        SectionCard(title = "Вгадай число") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp, alignment = androidx.compose.ui.Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                DigitCell(
                    value = d1,
                    focusRequester = focus1,
                    previousFocus = null,
                    nextFocus = focus2,
                    feedback = cellFeedback[0],
                    onValueChange = { d1 = it }
                )
                DigitCell(
                    value = d2,
                    focusRequester = focus2,
                    previousFocus = focus1,
                    nextFocus = focus3,
                    feedback = cellFeedback[1],
                    onValueChange = { d2 = it }
                )
                DigitCell(
                    value = d3,
                    focusRequester = focus3,
                    previousFocus = focus2,
                    nextFocus = focus4,
                    feedback = cellFeedback[2],
                    onValueChange = { d3 = it }
                )
                DigitCell(
                    value = d4,
                    focusRequester = focus4,
                    previousFocus = focus3,
                    nextFocus = null,
                    feedback = cellFeedback[3],
                    onValueChange = { d4 = it }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val guess = currentGuess()
                    val validationError = validateGuessCode(guess)
                    if (validationError != null) {
                        statusText = validationError
                        return@Button
                    }

                    val result = checkGuess(secretNumber, guess)
                    attemptsCount += 1
                    cellFeedback = guess.mapIndexed { index, char ->
                        when {
                            char == secretNumber[index] -> CellFeedback.Correct
                            char in secretNumber -> CellFeedback.Present
                            else -> CellFeedback.Absent
                        }
                    }

                    if (guess == secretNumber) {
                        gameWon = true
                        statusText = "Вітаю, ви вгадали число за $attemptsCount спроб."
                        onMessage("Число відгадано")
                    } else {
                        statusText = "Спроба №$attemptsCount: на місці ${result.exactMatches}, присутніх цифр ${result.presentDigits}."
                    }
                },
                enabled = !gameWon,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Перевірити")
            }

            OutlinedButton(
                onClick = { resetGame() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Нова гра")
            }
        }

        if (statusText.isNotBlank()) {
            MessageCard(
                title = "Статус гри",
                message = statusText,
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        }

        MessageCard(
            title = "Лічильник спроб",
            message = "Зроблено спроб: $attemptsCount",
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun DigitCell(
    value: String,
    focusRequester: FocusRequester,
    previousFocus: FocusRequester?,
    nextFocus: FocusRequester?,
    feedback: CellFeedback,
    onValueChange: (String) -> Unit
) {
    val containerColor = when (feedback) {
        CellFeedback.Empty -> MaterialTheme.colorScheme.surface
        CellFeedback.Correct -> MaterialTheme.colorScheme.secondaryContainer
        CellFeedback.Present -> MaterialTheme.colorScheme.tertiaryContainer
        CellFeedback.Absent -> MaterialTheme.colorScheme.errorContainer
    }

    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val filtered = filterIntegerInput(input, 1)
            if (filtered.isEmpty()) {
                onValueChange("")
                previousFocus?.requestFocus()
            } else {
                onValueChange(filtered)
                nextFocus?.requestFocus()
            }
        },
        modifier = Modifier
            .width(74.dp)
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && value.isEmpty()) {
                    previousFocus?.requestFocus()
                    true
                } else {
                    false
                }
            },
        singleLine = true,
        textStyle = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            textAlign = TextAlign.Center
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            focusedBorderColor = when (feedback) {
                CellFeedback.Correct -> MaterialTheme.colorScheme.primary
                CellFeedback.Present -> MaterialTheme.colorScheme.tertiary
                CellFeedback.Absent -> MaterialTheme.colorScheme.error
                CellFeedback.Empty -> MaterialTheme.colorScheme.outline
            },
            unfocusedBorderColor = when (feedback) {
                CellFeedback.Correct -> MaterialTheme.colorScheme.primary
                CellFeedback.Present -> MaterialTheme.colorScheme.tertiary
                CellFeedback.Absent -> MaterialTheme.colorScheme.error
                CellFeedback.Empty -> MaterialTheme.colorScheme.outline
            }
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
    )
}
