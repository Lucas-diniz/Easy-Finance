package io.easy.finance.ui.screen.editarmovimentacao

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import java.time.format.DateTimeFormatter

@Composable
fun EditarMovimentacaoScreen(
    viewModel: EditarMovimentacaoViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Error handling
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparErro()
        }
    }

    // Success handling with navigation
    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparSucesso()
            onNavigateBack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
        ) {
            Text(
                text = "Editar Movimentação",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp),
            )

            if (uiState.isLoading && uiState.movimentacao == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                uiState.movimentacao?.let { movimentacao ->
                    FormularioEditarMovimentacao(
                        movimentacao = movimentacao,
                        contas = uiState.contas,
                        onSalvar = { conta, tipo, status ->
                            viewModel.atualizarMovimentacao(conta, tipo, status)
                        },
                        isLoading = uiState.isLoading,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioEditarMovimentacao(
    movimentacao: Movimentacao,
    contas: List<Conta>,
    onSalvar: (Conta, Tipo, Status) -> Unit,
    isLoading: Boolean,
) {
    val scrollState = rememberScrollState()

    var contaSelecionada by remember { mutableStateOf(movimentacao.conta) }
    var tipoSelecionado by remember { mutableStateOf(movimentacao.tipo) }
    var statusSelecionado by remember { mutableStateOf(movimentacao.status) }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(vertical = 8.dp),
    ) {
        // Read-only information cards
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                Text(
                    text = "Informações da Movimentação",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                InfoRow(label = "Tag", value = movimentacao.tag)
                InfoRow(label = "Descrição", value = movimentacao.descricao)
                InfoRow(
                    label = "Valor",
                    value = String.format("R$ %.2f", movimentacao.valor / 100.0),
                )
                InfoRow(
                    label = "Data",
                    value = movimentacao.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                )
                InfoRow(
                    label = "Recorrente",
                    value = if (movimentacao.recorrente) "Sim" else "Não",
                )
                if (movimentacao.recorrente && movimentacao.dataFim != null) {
                    InfoRow(
                        label = "Data Fim",
                        value = movimentacao.dataFim.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Campos Editáveis",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        // Conta dropdown
        var expandedConta by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedConta,
            onExpandedChange = { expandedConta = !expandedConta },
        ) {
            OutlinedTextField(
                value = contaSelecionada?.nome ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Conta *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedConta) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                enabled = !isLoading && contas.isNotEmpty(),
            )
            ExposedDropdownMenu(
                expanded = expandedConta,
                onDismissRequest = { expandedConta = false },
            ) {
                contas.forEach { conta ->
                    DropdownMenuItem(
                        text = { Text(conta.nome) },
                        onClick = {
                            contaSelecionada = conta
                            expandedConta = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tipo dropdown
        var expandedTipo by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedTipo,
            onExpandedChange = { expandedTipo = !expandedTipo },
        ) {
            OutlinedTextField(
                value = tipoSelecionado.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tipo *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTipo) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                enabled = !isLoading,
            )
            ExposedDropdownMenu(
                expanded = expandedTipo,
                onDismissRequest = { expandedTipo = false },
            ) {
                Tipo.entries.forEach { tipo ->
                    DropdownMenuItem(
                        text = { Text(tipo.name) },
                        onClick = {
                            tipoSelecionado = tipo
                            expandedTipo = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Status dropdown
        var expandedStatus by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expandedStatus,
            onExpandedChange = { expandedStatus = !expandedStatus },
        ) {
            OutlinedTextField(
                value = statusSelecionado.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Status *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                enabled = !isLoading,
            )
            ExposedDropdownMenu(
                expanded = expandedStatus,
                onDismissRequest = { expandedStatus = false },
            ) {
                Status.entries.forEach { status ->
                    DropdownMenuItem(
                        text = { Text(status.name) },
                        onClick = {
                            statusSelecionado = status
                            expandedStatus = false
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Update button
        Button(
            onClick = {
                contaSelecionada?.let { conta ->
                    onSalvar(conta, tipoSelecionado, statusSelecionado)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && contaSelecionada != null,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(if (isLoading) "Atualizando..." else "Atualizar")
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(2f),
        )
    }
}
