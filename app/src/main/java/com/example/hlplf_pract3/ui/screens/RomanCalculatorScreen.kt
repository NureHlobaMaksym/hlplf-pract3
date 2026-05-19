package com.example.hlplf_pract3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hlplf_pract3.domain.RomanNumerals
import com.example.hlplf_pract3.domain.filterRomanInput
import com.example.hlplf_pract3.ui.components.MessageCard
import com.example.hlplf_pract3.ui.components.ScreenColumn
import com.example.hlplf_pract3.ui.components.SectionCard

private enum class RomanOperation(
    val label: String,
    val symbol: String
) {
    ADD("Додавання", "+"),
    SUBTRACT("Віднімання", "-"),
    MULTIPLY("Множення", "×"),
    DIVIDE("Ділення", "÷")
}

@Composable
fun RomanCalculatorScreen() {
    var firstRoman by rememberSaveable { mutableStateOf("") }
    var secondRoman by rememberSaveable { mutableStateOf("") }
    var selectedOperation by rememberSaveable { mutableStateOf(RomanOperation.ADD) }
    var resultText by rememberSaveable { mutableStateOf("Введіть римські числа для обчислення.") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    ScreenColumn {
        SectionCard(title = "Калькулятор римських чисел") {
            RomanField(
                value = firstRoman,
                label = "Перше число",
                onValueChange = {
                    firstRoman = filterRomanInput(it, 12)
                    errorText = null
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            RomanField(
                value = secondRoman,
                label = "Друге число",
                onValueChange = {
                    secondRoman = filterRomanInput(it, 12)
                    errorText = null
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RomanOperation.entries.forEach { operation ->
                    FilterChip(
                        selected = selectedOperation == operation,
                        onClick = { selectedOperation = operation },
                        label = { Text(operation.label) }
                    )
                }
            }
            Button(
                onClick = {
                    val first = RomanNumerals.toInt(firstRoman)
                    val second = RomanNumerals.toInt(secondRoman)
                    when {
                        first == null || second == null -> {
                            errorText = "Одне або обидва числа некоректні."
                        }
                        else -> {
                            val result = calculateRoman(first, second, selectedOperation)
                            when {
                                result == null -> errorText = when (selectedOperation) {
                                    RomanOperation.DIVIDE -> "Ділення має бути точним без дробового результату."
                                    else -> "Не вдалося виконати цю операцію."
                                }
                                result <= 0 -> errorText = "Результат має бути додатним римським числом."
                                result > 3999 -> errorText = "Застосунок підтримує максимум MMMCMXCIX."
                                else -> {
                                    resultText = "${firstRoman.ifBlank { "?" }} ${selectedOperation.symbol} ${secondRoman.ifBlank { "?" }} = ${RomanNumerals.toRoman(result)}"
                                    errorText = null
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Обчислити")
            }
        }

        MessageCard(
            title = "Результат",
            message = resultText,
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )

        errorText?.let {
            MessageCard(
                title = "Помилка",
                message = it,
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        }
    }
}

@Composable
private fun RomanField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
    )
}

private fun calculateRoman(first: Int, second: Int, operation: RomanOperation): Int? {
    return when (operation) {
        RomanOperation.ADD -> first + second
        RomanOperation.SUBTRACT -> first - second
        RomanOperation.MULTIPLY -> first * second
        RomanOperation.DIVIDE -> if (second == 0 || first % second != 0) null else first / second
    }
}
