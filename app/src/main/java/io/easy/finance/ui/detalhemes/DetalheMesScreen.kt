package io.easy.finance.ui.detalhemes

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetalheMesScreen(
    mes: Int,
    ano: Int,
    viewModel: DetalheMesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparErro()
        }
    }

    val mesNome =
        java.time.Month.of(mes)
            .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
            .replaceFirstChar { it.uppercase() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.mostrarDialogNovaMovimentacao() },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Adicionar Movimentação",
                )
            }
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
        ) {
            Text(
                text = "$mesNome $ano",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val pagerState = rememberPagerState(pageCount = { 2 })

                // Carousel de Entradas/Saídas
                Column {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth(),
                    ) { page ->
                        when (page) {
                            0 ->
                                ListaMovimentacoesPorTipo(
                                    titulo = "Entradas",
                                    movimentacoes = uiState.movimentacoesEntrada,
                                    tipo = Tipo.ENTRADA,
                                    onEditarMovimentacao = { viewModel.mostrarDialogEditarMovimentacao(it) },
                                    onDeletarMovimentacao = { viewModel.mostrarDialogConfirmarDeletar(it) },
                                )
                            1 ->
                                ListaMovimentacoesPorTipo(
                                    titulo = "Saídas",
                                    movimentacoes = uiState.movimentacaosSaida,
                                    tipo = Tipo.SAIDA,
                                    onEditarMovimentacao = { viewModel.mostrarDialogEditarMovimentacao(it) },
                                    onDeletarMovimentacao = { viewModel.mostrarDialogConfirmarDeletar(it) },
                                )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Indicadores de página
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        repeat(2) { index ->
                            val color =
                                if (pagerState.currentPage == index) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                }
                            Box(
                                modifier =
                                    Modifier
                                        .padding(4.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color),
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog para nova movimentação
    if (uiState.mostrarDialogNovaMovimentacao) {
        DialogNovaMovimentacao(
            contas = uiState.contas,
            mesAtual = mes,
            anoAtual = ano,
            onDismiss = { viewModel.esconderDialogNovaMovimentacao() },
            onSalvar = { tag, conta, tipo, status, descricao, valor, data ->
                viewModel.salvarMovimentacao(tag, conta, tipo, status, descricao, valor, data)
            },
            isLoading = uiState.isLoading,
        )
    }

    // Dialog para editar movimentação
    uiState.movimentacaoSelecionada?.let { movimentacao ->
        if (uiState.mostrarDialogEditarMovimentacao) {
            DialogEditarMovimentacao(
                movimentacao = movimentacao,
                contas = uiState.contas,
                onDismiss = { viewModel.esconderDialogEditarMovimentacao() },
                onSalvar = { tag, conta, tipo, status, descricao, valor, data ->
                    viewModel.atualizarMovimentacao(
                        movimentacao,
                        tag,
                        conta,
                        tipo,
                        status,
                        descricao,
                        valor,
                        data,
                    )
                },
                isLoading = uiState.isLoading,
            )
        }
    }

    // Dialog para confirmar deleção
    uiState.movimentacaoParaDeletar?.let { movimentacao ->
        if (uiState.mostrarDialogConfirmarDeletar) {
            DialogConfirmarDeletar(
                movimentacao = movimentacao,
                onDismiss = { viewModel.esconderDialogConfirmarDeletar() },
                onConfirmar = { viewModel.deletarMovimentacao() },
                isLoading = uiState.isLoading,
            )
        }
    }
}

@Composable
fun ListaMovimentacoesPorTipo(
    titulo: String,
    movimentacoes: List<Movimentacao>,
    tipo: Tipo,
    onEditarMovimentacao: (Movimentacao) -> Unit,
    onDeletarMovimentacao: (Movimentacao) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        if (movimentacoes.isEmpty()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Nenhuma ${titulo.lowercase()} cadastrada",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            val total = movimentacoes.sumOf { it.valor }
            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            if (tipo == Tipo.ENTRADA) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.errorContainer
                            },
                    ),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "R$ ${String.format("%.2f", total / 100.0)}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = movimentacoes,
                    key = { it.id },
                ) { movimentacao ->
                    MovimentacaoItemComSwipe(
                        movimentacao = movimentacao,
                        onEdit = { onEditarMovimentacao(movimentacao) },
                        onDelete = { onDeletarMovimentacao(movimentacao) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimentacaoItemComSwipe(
    movimentacao: Movimentacao,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val dismissState =
        rememberSwipeToDismissBoxState(
            confirmValueChange = { dismissValue ->
                when (dismissValue) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        // Swipe da esquerda para direita -> Editar
                        onEdit()
                        false // Retorna false para resetar o estado
                    }
                    SwipeToDismissBoxValue.EndToStart -> {
                        // Swipe da direita para esquerda -> Deletar
                        onDelete()
                        false // Retorna false para resetar o estado
                    }
                    SwipeToDismissBoxValue.Settled -> false
                }
            },
            positionalThreshold = { it * 0.25f },
        )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val backgroundColor =
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    SwipeToDismissBoxValue.Settled -> MaterialTheme.colorScheme.surface
                }

            val icon =
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Edit
                    SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                    SwipeToDismissBoxValue.Settled -> null
                }

            val alignment =
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    SwipeToDismissBoxValue.Settled -> Alignment.Center
                }

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(backgroundColor)
                        .padding(horizontal = 20.dp),
                contentAlignment = alignment,
            ) {
                icon?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint =
                            when (dismissState.targetValue) {
                                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.onPrimaryContainer
                                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.onErrorContainer
                                SwipeToDismissBoxValue.Settled -> MaterialTheme.colorScheme.onSurface
                            },
                    )
                }
            }
        },
    ) {
        MovimentacaoItemSimples(movimentacao = movimentacao)
    }
}

@Composable
fun MovimentacaoItemSimples(movimentacao: Movimentacao) {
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
                    text = movimentacao.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = movimentacao.status.name,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        if (movimentacao.status == Status.PAGO) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                )
            }
            Text(
                text = "R$ ${String.format("%.2f", movimentacao.valor / 100.0)}",
                style = MaterialTheme.typography.titleMedium,
                color =
                    if (movimentacao.tipo == Tipo.ENTRADA) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogNovaMovimentacao(
    contas: List<Conta>,
    mesAtual: Int,
    anoAtual: Int,
    onDismiss: () -> Unit,
    onSalvar: (String, Conta, Tipo, Status, String, Long, LocalDate) -> Unit,
    isLoading: Boolean,
) {
    var tag by rememberSaveable { mutableStateOf("") }
    var contaSelecionada by remember { mutableStateOf<Conta?>(null) }
    var tipoSelecionado by remember { mutableStateOf(Tipo.SAIDA) }
    var statusSelecionado by remember { mutableStateOf(Status.PENDENTE) }
    var descricao by rememberSaveable { mutableStateOf("") }
    var valorText by rememberSaveable { mutableStateOf("") }
    var dataText by rememberSaveable { mutableStateOf("") }

    var contaExpandida by remember { mutableStateOf(false) }
    var tipoExpandido by remember { mutableStateOf(false) }
    var statusExpandido by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
            ) {
                Text(
                    text = "Nova Movimentação",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Tag") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                )

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = contaExpandida,
                    onExpandedChange = { contaExpandida = !contaExpandida && !isLoading },
                ) {
                    OutlinedTextField(
                        value = contaSelecionada?.nome ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Conta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = contaExpandida) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        enabled = !isLoading,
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onDismiss,
                        enabled = !isLoading,
                    ) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val valor = valorText.toLongOrNull() ?: 0L
                            val data =
                                try {
                                    LocalDate.parse(dataText, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                } catch (e: Exception) {
                                    LocalDate.of(anoAtual, mesAtual, 1)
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
                                )
                            }
                        },
                        enabled = tag.isNotBlank() && contaSelecionada != null && descricao.isNotBlank() && !isLoading,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Text("Salvar")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogEditarMovimentacao(
    movimentacao: Movimentacao,
    contas: List<Conta>,
    onDismiss: () -> Unit,
    onSalvar: (String, Conta, Tipo, Status, String, Long, LocalDate) -> Unit,
    isLoading: Boolean,
) {
    var tag by rememberSaveable { mutableStateOf(movimentacao.tag) }
    var contaSelecionada by remember { mutableStateOf<Conta?>(movimentacao.conta) }
    var tipoSelecionado by remember { mutableStateOf(movimentacao.tipo) }
    var statusSelecionado by remember { mutableStateOf(movimentacao.status) }
    var descricao by rememberSaveable { mutableStateOf(movimentacao.descricao) }
    var valorText by rememberSaveable { mutableStateOf(movimentacao.valor.toString()) }
    var dataText by rememberSaveable {
        mutableStateOf(movimentacao.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
    }

    var contaExpandida by remember { mutableStateOf(false) }
    var tipoExpandido by remember { mutableStateOf(false) }
    var statusExpandido by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
            ) {
                Text(
                    text = "Editar Movimentação",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Tag") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                )

                Spacer(modifier = Modifier.height(8.dp))

                ExposedDropdownMenuBox(
                    expanded = contaExpandida,
                    onExpandedChange = { contaExpandida = !contaExpandida && !isLoading },
                ) {
                    OutlinedTextField(
                        value = contaSelecionada?.nome ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Conta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = contaExpandida) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        enabled = !isLoading,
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onDismiss,
                        enabled = !isLoading,
                    ) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val valor = valorText.toLongOrNull() ?: 0L
                            val data =
                                try {
                                    LocalDate.parse(dataText, DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                } catch (e: Exception) {
                                    movimentacao.data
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
                                )
                            }
                        },
                        enabled = tag.isNotBlank() && contaSelecionada != null && descricao.isNotBlank() && !isLoading,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Text("Salvar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialogConfirmarDeletar(
    movimentacao: Movimentacao,
    onDismiss: () -> Unit,
    onConfirmar: () -> Unit,
    isLoading: Boolean,
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
            ) {
                Text(
                    text = "Confirmar Exclusão",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 16.dp),
                )

                Text(
                    text = "Tem certeza que deseja deletar esta movimentação?",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                Card(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = movimentacao.descricao,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Tag: ${movimentacao.tag}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "Valor: R$ ${String.format("%.2f", movimentacao.valor / 100.0)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color =
                                if (movimentacao.tipo == Tipo.ENTRADA) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Button(
                        onClick = onDismiss,
                        enabled = !isLoading,
                    ) {
                        Text("Cancelar")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onConfirmar,
                        enabled = !isLoading,
                        colors =
                            androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                            ),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Text("Deletar")
                        }
                    }
                }
            }
        }
    }
}
