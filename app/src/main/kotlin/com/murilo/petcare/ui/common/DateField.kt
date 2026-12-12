package com.murilo.petcare.ui.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * Campo de data somente leitura: mostra dd/MM/aaaa e abre o DatePicker do Material 3.
 * [value] e [onValueChange] usam data ISO (aaaa-mm-dd), como os DTOs; "" = sem data.
 * [clearable] mostra o botão de limpar (datas opcionais).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    clearable: Boolean = false,
) {
    var open by remember { mutableStateOf(false) }

    // O TextField readOnly consome o toque; o "pressed" do interactionSource é o gancho para abrir.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    LaunchedEffect(pressed) { if (pressed) open = true }

    OutlinedTextField(
        value = value.toBrDate(),
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        label = { Text(label) },
        interactionSource = interaction,
        trailingIcon = {
            if (clearable && value.isNotBlank()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Limpar data")
                }
            } else {
                IconButton(onClick = { open = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = "Escolher data")
                }
            }
        },
        modifier = modifier,
    )

    if (open) {
        val state = rememberDatePickerState(initialSelectedDateMillis = isoToPickerMillis(value))
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedDateMillis != null,
                    onClick = {
                        state.selectedDateMillis?.let { onValueChange(pickerMillisToIso(it)) }
                        open = false
                    },
                ) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text("Cancelar") } },
        ) {
            DatePicker(state = state)
        }
    }
}
