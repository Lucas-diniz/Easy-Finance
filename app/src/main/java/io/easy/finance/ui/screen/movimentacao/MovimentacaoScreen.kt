package io.easy.finance.ui.screen.movimentacao

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MovimentacaoScreen(
    viewModel: MovimentacaoViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparErro()
        }
    }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparSucesso()
            onNavigateBack()
        }
    }

    val isEditMode = uiState.movimentacaoEmEdicao != null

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
                text = if (isEditMode) "Editar Movimentação" else "Movimentações",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            FormularioMovimentacao(
                contas = uiState.contas,
                movimentacaoEmEdicao = uiState.movimentacaoEmEdicao,
                onSalvar = { tag, conta, tipo, status, descricao, valor, data, recorrente, dataFim ->
                    viewModel.salvarMovimentacao(tag, conta, tipo, status, descricao, valor, data, recorrente, dataFim)
                },
                isLoading = uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Movimentações Cadastradas",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            if (uiState.isLoading && uiState.movimentacoes.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            } else if (uiState.movimentacoes.isEmpty()) {
                Text(
                    text = "Nenhuma movimentação cadastrada",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                ListaMovimentacoes(movimentacoes = uiState.movimentacoes)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioMovimentacao(
    contas: List<Conta>,
    movimentacaoEmEdicao: Movimentacao?,
    onSalvar: (String, Conta, Tipo, Status, String, Long, LocalDate, Boolean, LocalDate?) -> Unit,
    isLoading: Boolean,
) {
    val isEditMode = movimentacaoEmEdicao != null

    var tag by rememberSaveable { mutableStateOf(movimentacaoEmEdicao?.tag ?: "") }
    var contaSelecionada by remember { mutableStateOf<Conta?>(movimentacaoEmEdicao?.conta ?: contas.firstOrNull()) }
    var tipoSelecionado by remember { mutableStateOf(movimentacaoEmEdicao?.tipo ?: Tipo.SAIDA) }
    var statusSelecionado by remember { mutableStateOf(movimentacaoEmEdicao?.status ?: Status.PENDENTE) }
    var descricao by rememberSaveable { mutableStateOf(movimentacaoEmEdicao?.descricao ?: "") }
    var valorText by rememberSaveable { mutableStateOf(movimentacaoEmEdicao?.valor?.toString() ?: "") }
    var dataText by rememberSaveable {
        mutableStateOf(
            movimentacaoEmEdicao?.data?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                ?: LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        )
    }
    var recorrente by rememberSaveable { mutableStateOf(movimentacaoEmEdicao?.recorrente ?: false) }
    var dataFimText by rememberSaveable {
        mutableStateOf(
            movimentacaoEmEdicao?.dataFim?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: ""
        )
    }

    var contaExpandida by remember { mutableStateOf(false) }
    var tipoExpandido by remember { mutableStateOf(false) }
    var statusExpandido by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
        ) {
            Text(
                text = if (isEditMode) "Editar Movimentação" else "Nova Movimentação",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            OutlinedTextField(
                value = tag,
                onValueChange = { tag = it },
                label = { Text("Tag") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (contas.isEmpty()) {
                Text(
                    text = "Atenção: Nenhuma conta cadastrada. Cadastre uma conta primeiro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }

            ExposedDropdownMenuBox(
                expanded = contaExpandida,
                onExpandedChange = { contaExpandida = !contaExpandida && !isLoading && contas.isNotEmpty() },
            ) {
                OutlinedTextField(
                    value = contaSelecionada?.nome ?: if (contas.isEmpty()) "Nenhuma conta disponível" else "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Conta") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = contaExpandida) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    enabled = !isLoading && contas.isNotEmpty(),
                    isError = contas.isEmpty(),
                )
                ExposedDropdownMenu(
                    expanded = contaExpandida,
                    onDismissRequest = { contaExpandida = false },
                ) {
                    contas.forEach { conta ->
                        DropdownMenuItem(
                            text = { Text(conta.nome) },
                            onClick = {
                                contaSelecionada = conta
                                contaExpandida = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = tipoExpandido,
                onExpandedChange = { tipoExpandido = !tipoExpandido && !isLoading },
            ) {
                OutlinedTextField(
                    value = tipoSelecionado.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tipoExpandido) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    enabled = !isLoading,
                )
                ExposedDropdownMenu(
                    expanded = tipoExpandido,
                    onDismissRequest = { tipoExpandido = false },
                ) {
                    Tipo.entries.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo.name) },
                            onClick = {
                                tipoSelecionado = tipo
                                tipoExpandido = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = statusExpandido,
                onExpandedChange = { statusExpandido = !statusExpandido && !isLoading },
            ) {
                OutlinedTextField(
                    value = statusSelecionado.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpandido) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    enabled = !isLoading,
                )
                ExposedDropdownMenu(
                    expanded = statusExpandido,
                    onDismissRequest = { statusExpandido = false },
                ) {
                    Status.entries.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status.name) },
                            onClick = {
                                statusSelecionado = status
                                statusExpandido = false
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = descricao,
                onValueChange = { descricao = it },
                label = { Text("Descrição") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = valorText,
                onValueChange = { valorText = it },
                label = { Text("Valor (em centavos)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = dataText,
                onValueChange = { dataText = it },
                label = { Text("Data (dd/MM/yyyy)") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = recorrente,
                        onCheckedChange = {
                            recorrente = it
                            if (!it) {
                                dataFimText = ""
                            }
                        },
                        enabled = !isLoading,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Movimentação Recorrente",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Repetir mensalmente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                        )
                    }
                }
            }

            if (recorrente) {
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = dataFimText,
                    onValueChange = { dataFimText = it },
                    label = { Text("Data Fim (opcional - dd/MM/yyyy)") },
                    placeholder = { Text("Deixe em branco para indefinido") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val valor = valorText.toLongOrNull() ?: 0L
                    val data =
                        try {
                            LocalDate.parse(dataText, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        } catch (e: Exception) {
                            LocalDate.now()
                        }

                    val dataFim =
                        if (recorrente && dataFimText.isNotBlank()) {
                            try {
                                LocalDate.parse(dataFimText, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                            } catch (e: Exception) {
                                null
                            }
                        } else {
                            null
                        }

                    if (tag.isNotBlank() && contaSelecionada != null && descricao.isNotBlank()) {
                        onSalvar(
                            tag,
                            contaSelecionada!!,
                            tipoSelecionado,
                            statusSelecionado,
                            descricao,
                            valor,
                            data,
                            recorrente,
                            dataFim,
                        )
                        // Limpar campos apenas no modo de criação
                        if (!isEditMode) {
                            tag = ""
                            contaSelecionada = contas.firstOrNull()
                            descricao = ""
                            valorText = ""
                            dataText = ""
                            recorrente = false
                            dataFimText = ""
                        }
                    }
                },
                modifier = Modifier.align(Alignment.End),
                enabled = tag.isNotBlank() && contaSelecionada != null &&
                    descricao.isNotBlank() && !isLoading && contas.isNotEmpty(),
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(if (isEditMode) "Atualizar" else "Salvar")
                }
            }
        }
    }
}

@Composable
fun ListaMovimentacoes(movimentacoes: List<Movimentacao>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(movimentacoes) { movimentacao ->
            MovimentacaoItem(movimentacao = movimentacao)
        }
    }
}

@Composable
fun MovimentacaoItem(movimentacao: Movimentacao) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movimentacao.descricao,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Tag: ${movimentacao.tag}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Conta: ${movimentacao.conta.nome}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = "Data: ${movimentacao.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (movimentacao.recorrente) {
                        Text(
                            text = "🔁 Recorrente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = String.format("R$ %.2f", movimentacao.valor / 100.0),
                        style = MaterialTheme.typography.titleMedium,
                        color =
                            if (movimentacao.tipo == Tipo.ENTRADA) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                    )
                    Text(
                        text = movimentacao.tipo.name,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = movimentacao.status.name,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
