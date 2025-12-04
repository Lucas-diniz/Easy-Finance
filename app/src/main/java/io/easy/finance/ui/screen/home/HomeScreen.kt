package io.easy.finance.ui.screen.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.MovimentacaoMensal
import io.easy.finance.ui.components.EmptyState
import io.easy.finance.ui.components.LoadingIndicator
import io.easy.finance.ui.components.MovimentacaoMensalCard
import io.easy.finance.ui.components.PagerIndicators
import io.easy.finance.ui.components.PrevisaoMensalCard
import java.time.YearMonth

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToDetalheMes: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToConta: () -> Unit = {},
    onNavigateToMovimentacao: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh data whenever screen is resumed
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.carregarDados()
        }
    }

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
                onClick = onNavigateToMovimentacao,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Cadastrar Movimentação",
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
                LoadingIndicator()
            } else {
                if (uiState.contas.isEmpty()) {
                    EmptyState(message = "Nenhuma conta cadastrada")
                } else {
                    CarouselContas(
                        contas = uiState.contas,
                        saldosCalculados = uiState.saldosCalculados,
                        onClickConta = onNavigateToConta,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Movimentações Mensais",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                if (movimentacoesMensais.isEmpty()) {
                    EmptyState(message = "Nenhuma movimentação cadastrada")
                } else {
                    CarouselMovimentacoesMensais(
                        movimentacoesMensais = movimentacoesMensais,
                        onClickCard = onNavigateToDetalheMes,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Previsão Mensal",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp),
                )

                if (previsoesMensais.isEmpty()) {
                    EmptyState(message = "Nenhuma movimentação cadastrada")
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
    onClickConta: () -> Unit = {},
) {
    val pagerState = rememberPagerState(pageCount = { contas.size })

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val conta = contas[page]
            val saldoCalculado = saldosCalculados[conta.id] ?: conta.saldo
            ContaCard(
                conta = conta,
                saldoCalculado = saldoCalculado,
                onClick = onClickConta,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PagerIndicators(pagerState = pagerState)
    }
}

@Composable
fun ContaCard(
    conta: Conta,
    saldoCalculado: Long,
    onClick: () -> Unit = {},
) {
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
                movimentacaoMensal = movimentacoesMensais[page],
                onClick = { onClickCard(movimentacoesMensais[page].mes, movimentacoesMensais[page].ano) },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PagerIndicators(pagerState = pagerState)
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
                movimentacaoMensal = previsoesMensais[page],
                onClick = { onClickCard(previsoesMensais[page].mes, previsoesMensais[page].ano) },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PagerIndicators(
            pagerState = pagerState,
            activeColor = MaterialTheme.colorScheme.secondary,
        )
    }
}
