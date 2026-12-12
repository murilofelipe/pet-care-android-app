package com.murilo.petcare.ui.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Campo de dinheiro com máscara: o usuário digita só números e o texto vira "1.234,56".
 * [digits] é o estado cru (só dígitos, em centavos); use [moneyDigitsToAmount] para obter o valor.
 */
@Composable
fun MoneyField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    // TextFieldValue para manter o cursor no fim (com String ele pode voltar ao início).
    val text = formatMoneyDigits(digits)
    OutlinedTextField(
        value = TextFieldValue(text, TextRange(text.length)),
        onValueChange = { onDigitsChange(moneyDigits(it.text)) },
        label = { Text(label) },
        prefix = { Text("R$ ") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}
