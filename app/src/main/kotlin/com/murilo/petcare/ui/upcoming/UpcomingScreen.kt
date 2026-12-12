package com.murilo.petcare.ui.upcoming

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import com.murilo.petcare.reminders.ReminderNotifier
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
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
        LembretesBanner()
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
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

/** Estado dos lembretes em texto, com o botão para ativá-los (permissão POST_NOTIFICATIONS no Android 13+). */
@Composable
private fun LembretesBanner() {
    val context = LocalContext.current
    var ativos by remember { mutableStateOf(ReminderNotifier.podeNotificar(context)) }
    // Depois de um "não", o sistema deixa de mostrar o pedido: o caminho passa a ser a tela de configurações
    var negado by remember { mutableStateOf(false) }
    val pedirPermissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        ativos = ReminderNotifier.podeNotificar(context)
        negado = !ativos
    }
    // Volta das configurações do aparelho: reavalia
    LifecycleResumeEffect(Unit) {
        ativos = ReminderNotifier.podeNotificar(context)
        onPauseOrDispose {}
    }

    OutlinedCard(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (ativos) {
                Text("Lembretes ligados", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Você é avisado uma vez por vacina ou retorno vencido ou que vence em até 3 dias.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text("Lembretes desligados", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Ative para ser avisado quando uma vacina ou retorno estiver vencido ou perto de vencer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = {
                    if (!negado && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }) { Text(if (negado) "Abrir configurações" else "Ativar lembretes") }
            }
        }
    }
}
