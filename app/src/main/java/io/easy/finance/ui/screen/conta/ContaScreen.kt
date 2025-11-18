package io.easy.finance.ui.screen.conta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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

@Composable
fun ContaScreen(viewModel: ContaViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparErro()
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
                text = "Hello Android!",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            FormularioConta(
                onSalvar = { nome, saldo ->
                    viewModel.salvarConta(nome, saldo)
                },
                isLoading = uiState.isLoading,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Contas Cadastradas",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            if (uiState.isLoading && uiState.contas.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            } else if (uiState.contas.isEmpty()) {
                Text(
                    text = "Nenhuma conta cadastrada",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            } else {
                ListaContas(
                    contas = uiState.contas,
                    saldosCalculados = uiState.saldosCalculados,
                )
            }
        }
    }
}

@Composable
fun FormularioConta(
    onSalvar: (String, Long) -> Unit,
    isLoading: Boolean,
) {
    var nome by rememberSaveable { mutableStateOf("") }
    var saldoText by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
        ) {
            Text(
                text = "Nova Conta",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                label = { Text("Nome da Conta") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = saldoText,
                onValueChange = { saldoText = it },
                label = { Text("Saldo (em centavos)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val saldo = saldoText.toLongOrNull() ?: 0L
                    if (nome.isNotBlank()) {
                        onSalvar(nome, saldo)
                        nome = ""
                        saldoText = ""
                    }
                },
                modifier = Modifier.align(Alignment.End),
                enabled = nome.isNotBlank() && !isLoading,
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text("Salvar")
                }
            }
        }
    }
}

@Composable
fun ListaContas(
    contas: List<Conta>,
    saldosCalculados: Map<String, Long>,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(contas) { conta ->
            val saldoCalculado = saldosCalculados[conta.id] ?: conta.saldo
            ContaItem(conta = conta, saldoCalculado = saldoCalculado)
        }
    }
}

@Composable
fun ContaItem(
    conta: Conta,
    saldoCalculado: Long,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = conta.nome,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "ID: ${conta.id.take(8)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                text = "R$ ${String.format("%.2f", saldoCalculado / 100.0)}",
                style = MaterialTheme.typography.titleMedium,
                color =
                    if (saldoCalculado >= 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
            )
        }
    }
}
