package io.easy.finance.ui.screen.home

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.usecase.MovimentacaoMensal
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToDetalheMes: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToConta: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.limparErro()
        }
    }

    val movimentacoesMensais by remember {
        derivedStateOf { viewModel.calcularMovimentacoesMensais() }
    }

    val previsoesMensais by remember {
        derivedStateOf { viewModel.calcularPrevisaoMensal() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToConta,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Cadastrar Conta",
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
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {

                if (uiState.contas.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Nenhuma conta cadastrada",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    CarouselContas(
                        contas = uiState.contas,
                        saldosCalculados = uiState.saldosCalculados,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Carousel de Movimentações Mensais
                Text(
                    text = "Movimentações Mensais",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                if (movimentacoesMensais.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Nenhuma movimentação cadastrada",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    CarouselMovimentacoesMensais(
                        movimentacoesMensais = movimentacoesMensais,
                        onClickCard = onNavigateToDetalheMes,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Carousel de Previsão Mensal
                Text(
                    text = "Previsão Mensal",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                if (previsoesMensais.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Nenhuma movimentação cadastrada",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    CarouselPrevisaoMensal(
                        previsoesMensais = previsoesMensais,
                        onClickCard = onNavigateToDetalheMes,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CarouselContas(
    contas: List<Conta>,
    saldosCalculados: Map<String, Long>,
) {
    val pagerState = rememberPagerState(pageCount = { contas.size })

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val conta = contas[page]
            val saldoCalculado = saldosCalculados[conta.id] ?: conta.saldo
            ContaCard(conta = conta, saldoCalculado = saldoCalculado)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Indicadores de página
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(contas.size) { index ->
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

@Composable
fun ContaCard(
    conta: Conta,
    saldoCalculado: Long,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = conta.nome,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = String.format("R$ %.2f", saldoCalculado / 100.0),
                style = MaterialTheme.typography.displaySmall,
                color =
                    if (saldoCalculado >= 0) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ID: ${conta.id.take(8)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CarouselMovimentacoesMensais(
    movimentacoesMensais: List<MovimentacaoMensal>,
    onClickCard: (Int, Int) -> Unit,
) {
    val mesAtualIndex =
        movimentacoesMensais.indexOfFirst {
            val mesAtual = YearMonth.now()
            it.mes == mesAtual.monthValue && it.ano == mesAtual.year
        }.coerceAtLeast(0)

    val pagerState =
        rememberPagerState(
            initialPage = mesAtualIndex,
            pageCount = { movimentacoesMensais.size },
        )

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            MovimentacaoMensalCard(
                movimentacao = movimentacoesMensais[page],
                onClick = { onClickCard(movimentacoesMensais[page].mes, movimentacoesMensais[page].ano) },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Indicadores de página
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(movimentacoesMensais.size) { index ->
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

@Composable
fun MovimentacaoMensalCard(
    movimentacao: MovimentacaoMensal,
    onClick: () -> Unit = {},
) {
    val mesNome =
        Month.of(movimentacao.mes)
            .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
            .replaceFirstChar { it.uppercase() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onClick,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
        ) {
            Text(
                text = "$mesNome ${movimentacao.ano}",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Entrada
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Entradas",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = String.format("R$ %.2f", movimentacao.totalEntrada / 100.0),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Saída
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Saídas",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = String.format("R$ %.2f", movimentacao.totalSaida / 100.0),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Divisor
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Diferença
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Diferença",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = String.format("R$ %.2f", movimentacao.diferenca / 100.0),
                    style = MaterialTheme.typography.titleLarge,
                    color =
                        if (movimentacao.diferenca >= 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CarouselPrevisaoMensal(
    previsoesMensais: List<MovimentacaoMensal>,
    onClickCard: (Int, Int) -> Unit,
) {
    val mesAtualIndex =
        previsoesMensais.indexOfFirst {
            val mesAtual = YearMonth.now()
            it.mes == mesAtual.monthValue && it.ano == mesAtual.year
        }.coerceAtLeast(0)

    val pagerState =
        rememberPagerState(
            initialPage = mesAtualIndex,
            pageCount = { previsoesMensais.size },
        )

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            PrevisaoMensalCard(
                movimentacao = previsoesMensais[page],
                onClick = { onClickCard(previsoesMensais[page].mes, previsoesMensais[page].ano) },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Indicadores de página
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(previsoesMensais.size) { index ->
                val color =
                    if (pagerState.currentPage == index) {
                        MaterialTheme.colorScheme.secondary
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

@Composable
fun PrevisaoMensalCard(
    movimentacao: MovimentacaoMensal,
    onClick: () -> Unit = {},
) {
    val mesNome =
        Month.of(movimentacao.mes)
            .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
            .replaceFirstChar { it.uppercase() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            ),
        onClick = onClick,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
        ) {
            Text(
                text = "$mesNome ${movimentacao.ano}",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Incluindo pendentes",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Entrada
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Entradas Totais",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = String.format("R$ %.2f", movimentacao.totalEntrada / 100.0),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Saída
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Saídas Totais",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = String.format("R$ %.2f", movimentacao.totalSaida / 100.0),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Divisor
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f)),
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Diferença
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Previsão",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = String.format("R$ %.2f", movimentacao.diferenca / 100.0),
                    style = MaterialTheme.typography.titleLarge,
                    color =
                        if (movimentacao.diferenca >= 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                )
            }
        }
    }
}
