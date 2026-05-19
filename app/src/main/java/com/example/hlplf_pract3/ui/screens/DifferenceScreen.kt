package com.example.hlplf_pract3.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.hlplf_pract3.domain.filterDecimalInput
import com.example.hlplf_pract3.domain.formatDecimal
import com.example.hlplf_pract3.domain.parseDecimalInput
import com.example.hlplf_pract3.ui.components.MessageCard
import com.example.hlplf_pract3.ui.components.ScreenColumn
import com.example.hlplf_pract3.ui.components.SectionCard

@Composable
fun DifferenceScreen() {
    var firstNumber by rememberSaveable { mutableStateOf("") }
    var secondNumber by rememberSaveable { mutableStateOf("") }
    var resultText by rememberSaveable { mutableStateOf("Введіть два числа, щоб побачити різницю.") }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    ScreenColumn {
        SectionCard(title = "Калькулятор чисел") {
            NumberField(
                value = firstNumber,
                label = "Перше число",
                onValueChange = {
                    firstNumber = filterDecimalInput(it)
                    errorText = null
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
            NumberField(
                value = secondNumber,
                label = "Друге число",
                onValueChange = {
                    secondNumber = filterDecimalInput(it)
                    errorText = null
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        val first = parseDecimalInput(firstNumber)
                        val second = parseDecimalInput(secondNumber)
                        when {
                            first == null || second == null -> errorText = "Введіть два коректні числа."
                            else -> {
                                val result = first - second
                                resultText = "${formatDecimal(first)} - ${formatDecimal(second)} = ${formatDecimal(result)}"
                                errorText = null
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
                        resultText = "Введіть два числа, щоб побачити різницю."
                        errorText = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Очистити")
                }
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
