package com.murilo.petcare.ui.pets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.murilo.petcare.data.local.HealthRecordEntity
import com.murilo.petcare.data.remote.dto.HealthRecordRequest
import com.murilo.petcare.ui.common.DateField
import com.murilo.petcare.ui.common.MoneyField
import com.murilo.petcare.ui.common.amountToMoneyDigits
import com.murilo.petcare.ui.common.isValidIsoDateOrBlank
import com.murilo.petcare.ui.common.moneyDigitsToAmount
import java.time.LocalDate

/**
 * Formulário de registro de saúde.
 * type = "VACINA": descrição + data + próxima dose + lote + aplicado por.
 * type = "MEDICACAO": nome + dosagem + frequência + início + fim.
 */
@Composable
fun HealthRecordDialog(
    type: String,
    initial: HealthRecordEntity? = null,
    onDismiss: () -> Unit,
    onSave: (HealthRecordRequest) -> Unit,
) {
    val isVaccine = type == "VACINA"

    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var date by remember { mutableStateOf(initial?.date ?: LocalDate.now().toString()) }
    var nextDueDate by remember { mutableStateOf(initial?.nextDueDate.orEmpty()) }
    var vaccineBatch by remember { mutableStateOf(initial?.vaccineBatch.orEmpty()) }
    var appliedBy by remember { mutableStateOf(initial?.appliedBy.orEmpty()) }
    var dosage by remember { mutableStateOf(initial?.dosage.orEmpty()) }
    var frequency by remember { mutableStateOf(initial?.frequency.orEmpty()) }
    var endDate by remember { mutableStateOf(initial?.endDate.orEmpty()) }
    var cost by remember { mutableStateOf(initial?.cost?.let { amountToMoneyDigits(it) }.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when {
                    initial != null -> if (isVaccine) "Editar vacina" else "Editar medicação"
                    isVaccine -> "Registrar vacina"
                    else -> "Registrar medicação"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isVaccine) "Tipo de vacina *" else "Nome da medicação *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DateField(
                    value = date,
                    onValueChange = { date = it },
                    label = if (isVaccine) "Data de aplicação *" else "Início *",
                    modifier = Modifier.fillMaxWidth(),
                )

                if (isVaccine) {
                    DateField(
                        value = nextDueDate,
                        onValueChange = { nextDueDate = it },
                        label = "Próxima dose",
                        clearable = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = vaccineBatch,
                        onValueChange = { vaccineBatch = it },
                        label = { Text("Lote") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = appliedBy,
                        onValueChange = { appliedBy = it },
                        label = { Text("Local/veterinário responsável") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("Dosagem (ex.: 5 mg)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = frequency,
                        onValueChange = { frequency = it },
                        label = { Text("Frequência (ex.: a cada 12h)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DateField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = "Fim do tratamento",
                        clearable = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                MoneyField(
                    digits = cost,
                    onDigitsChange = { cost = it },
                    label = "Custo",
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observações") },
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error != null) {
                    Text(
                        error.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                error = when {
                    description.isBlank() -> "Informe a descrição"
                    date.isBlank() || !date.isValidIsoDateOrBlank() -> "Data inválida (use aaaa-mm-dd)"
                    !nextDueDate.isValidIsoDateOrBlank() -> "Próxima dose inválida (use aaaa-mm-dd)"
                    !endDate.isValidIsoDateOrBlank() -> "Data fim inválida (use aaaa-mm-dd)"
                    else -> null
                }
                if (error == null) {
                    onSave(
                        HealthRecordRequest(
                            type = type,
                            description = description.trim(),
                            date = date.trim(),
                            nextDueDate = nextDueDate.trim().ifBlank { null },
                            cost = moneyDigitsToAmount(cost),
                            notes = notes.trim().ifBlank { null },
                            vaccineBatch = vaccineBatch.trim().ifBlank { null },
                            appliedBy = appliedBy.trim().ifBlank { null },
                            dosage = dosage.trim().ifBlank { null },
                            frequency = frequency.trim().ifBlank { null },
                            endDate = endDate.trim().ifBlank { null },
                        )
                    )
                }
            }) { Text("Salvar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}