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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.hlplf_pract3.domain.filterDecimalInput
import com.example.hlplf_pract3.domain.formatDecimal
import com.example.hlplf_pract3.domain.formatCalculationResult
import com.example.hlplf_pract3.domain.formatPowerOverflow
import com.example.hlplf_pract3.domain.buildHistoryFileText
import com.example.hlplf_pract3.domain.parseDecimalInput
import com.example.hlplf_pract3.domain.savePrivateTextFile
import com.example.hlplf_pract3.ui.components.MessageCard
import com.example.hlplf_pract3.ui.components.ScreenColumn
import com.example.hlplf_pract3.ui.components.SectionCard
import kotlin.math.pow

private enum class CalculatorOperation(
    val label: String,
    val symbol: String
) {
    ADD("Додавання", "+"),
    SUBTRACT("Віднімання", "-"),
    MULTIPLY("Множення", "×"),
    DIVIDE("Ділення", "÷"),
    POWER("Степінь", "^"),
    REMAINDER("Остача", "%")
}

@Composable
fun CalculatorScreen(
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var firstNumber by rememberSaveable { mutableStateOf("") }
    var secondNumber by rememberSaveable { mutableStateOf("") }
    var selectedOperation by rememberSaveable { mutableStateOf(CalculatorOperation.ADD) }
    var resultText by rememberSaveable { mutableStateOf("Оберіть операцію і введіть два числа.") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }
    val history = remember { mutableStateListOf<String>() }
    val fileName = "calculator_history.txt"

    ScreenColumn {
        SectionCard(title = "Калькулятор") {
            NumberField(
                value = firstNumber,
                label = "Перше число",
                onValueChange = {
                    firstNumber = filterDecimalInput(it, 12)
                    errorText = null
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            NumberField(
                value = secondNumber,
                label = "Друге число",
                onValueChange = {
                    secondNumber = filterDecimalInput(it, 12)
                    errorText = null
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalculatorOperation.entries.forEach { operation ->
                    FilterChip(
                        selected = selectedOperation == operation,
                        onClick = { selectedOperation = operation },
                        label = { Text(operation.label) }
                    )
                }
            }

            Button(
                onClick = {
                    val first = parseDecimalInput(firstNumber)
                    val second = parseDecimalInput(secondNumber)
                    when {
                        first == null || second == null -> {
                            errorText = "Введіть обидва числа у правильному форматі."
                        }
                        selectedOperation == CalculatorOperation.DIVIDE && second == 0.0 -> {
                            errorText = "Ділення на нуль заборонене."
                        }
                        selectedOperation == CalculatorOperation.REMAINDER && second == 0.0 -> {
                            errorText = "Остача від ділення на нуль не визначається."
                        }
                        else -> {
                            val result = calculate(first, second, selectedOperation)
                            when {
                                result == null -> {
                                    errorText = "Не вдалося отримати коректний результат."
                                }
                                !result.isFinite() -> {
                                    val line = if (selectedOperation == CalculatorOperation.POWER) {
                                        "${formatDecimal(first)} ${selectedOperation.symbol} ${formatDecimal(second)} = ${formatPowerOverflow(first, second, result)}"
                                    } else {
                                        "${formatDecimal(first)} ${selectedOperation.symbol} ${formatDecimal(second)} = Нескінченність"
                                    }
                                    resultText = line
                                    history.add(0, line)
                                    errorText = null
                                }
                                else -> {
                                    val expression =
                                        "${formatDecimal(first)} ${selectedOperation.symbol} ${formatDecimal(second)}"
                                    val line = "$expression = ${formatCalculationResult(result)}"
                                    resultText = line
                                    history.add(0, line)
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

            OutlinedButton(
                onClick = {
                    firstNumber = ""
                    secondNumber = ""
                    selectedOperation = CalculatorOperation.ADD
                    resultText = "Оберіть операцію і введіть два числа."
                    errorText = null
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Скинути")
            }

            OutlinedButton(
                onClick = {
                    context.savePrivateTextFile(fileName, buildHistoryFileText(history.reversed()))
                    onMessage("Історію збережено у файл $fileName")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Зберегти у файл")
            }
        }

        MessageCard(
            title = "Поточний результат",
            message = errorText ?: resultText,
            containerColor = if (errorText == null) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    }
}

@Composable
private fun NumberField(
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
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}

private fun calculate(first: Double, second: Double, operation: CalculatorOperation): Double? {
    return when (operation) {
        CalculatorOperation.ADD -> first + second
        CalculatorOperation.SUBTRACT -> first - second
        CalculatorOperation.MULTIPLY -> first * second
        CalculatorOperation.DIVIDE -> first / second
        CalculatorOperation.POWER -> first.pow(second)
        CalculatorOperation.REMAINDER -> first % second
    }
}
