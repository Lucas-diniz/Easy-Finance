package io.easy.finance.ui.screen.detail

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetalheMesScreen(
    mes: Int,
    ano: Int,
    onNavigateToMovimentacao: () -> Unit,
    onNavigateToEditMovimentacao: (String) -> Unit,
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
        Month.of(mes)
            .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
            .replaceFirstChar { it.uppercase() }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToMovimentacao,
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
                                    onEditarMovimentacao = { onNavigateToEditMovimentacao(it.id) },
                                    onDeletarMovimentacao = { viewModel.mostrarDialogConfirmarDeletar(it) },
                                )
                            1 ->
                                ListaMovimentacoesPorTipo(
                                    titulo = "Saídas",
                                    movimentacoes = uiState.movimentacaosSaida,
                                    tipo = Tipo.SAIDA,
                                    onEditarMovimentacao = { onNavigateToEditMovimentacao(it.id) },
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
                        text = String.format("R$ %.2f", total / 100.0),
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
                    SwipeToDismissBoxValue.EndToStart -> {
                        // Swipe da direita para esquerda -> Deletar
                        onDelete()
                        false // Retorna false para resetar o estado
                    }
                    SwipeToDismissBoxValue.StartToEnd -> false
                    SwipeToDismissBoxValue.Settled -> false
                }
            },
            positionalThreshold = { it * 0.25f },
        )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            val backgroundColor =
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }

            val icon =
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                    else -> null
                }

            val alignment =
                when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    else -> Alignment.Center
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
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        },
    ) {
        MovimentacaoItemSimples(
            movimentacao = movimentacao,
            onClick = onEdit,
        )
    }
}

@Composable
fun MovimentacaoItemSimples(
    movimentacao: Movimentacao,
    onClick: () -> Unit = {},
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick,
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
                text = String.format("R$ %.2f", movimentacao.valor / 100.0),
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
                            text = String.format("Valor: R$ %.2f", movimentacao.valor / 100.0),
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
                            ButtonDefaults.buttonColors(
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
