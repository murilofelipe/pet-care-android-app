package com.murilo.petcare.ui.upcoming

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import com.murilo.petcare.ui.common.ErrorDialog
import com.murilo.petcare.ui.common.Labels
import com.murilo.petcare.ui.common.toBrDate
import java.time.LocalDate

/** Próximas vacinas/retornos de todos os pets do tutor, do mais urgente ao mais distante. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(
    onBack: () -> Unit,
    onOpenPet: (String) -> Unit,
    viewModel: UpcomingViewModel = hiltViewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val hoje = LocalDate.now()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Próximas doses") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {
            if (items.isEmpty() && !refreshing) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "Nenhuma dose ou retorno agendado.\nInforme a \"Próxima dose\" ao registrar uma vacina.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(items, key = { it.recordId }) { item ->
                        UpcomingCard(item, hoje, onClick = { onOpenPet(item.petId) })
                    }
                }
            }
        }
    }

    ErrorDialog(message = error, onDismiss = viewModel::clearError)
}

@Composable
private fun UpcomingCard(item: UpcomingHealthDto, hoje: LocalDate, onClick: () -> Unit) {
    val prazo = rotuloPrazo(item.nextDueDate, hoje)
    val vencida = classificar(item.nextDueDate, hoje) == Urgencia.VENCIDA
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.petName ?: "Pet", style = MaterialTheme.typography.titleMedium)
            Text(
                "${Labels.healthType(item.type)} • ${item.description}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                item.nextDueDate.toBrDate(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // O destaque é o texto; a cor só reforça
            if (prazo != null) {
                Text(
                    prazo,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (vencida) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
