package io.easy.finance.domain.usecase.conta

import io.easy.finance.domain.repository.ContaRepository
import io.easy.finance.domain.repository.MovimentacaoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class CalcularSaldoConta
    @Inject
    constructor(
        private val contaRepository: ContaRepository,
        private val movimentacaoRepository: MovimentacaoRepository,
    ) {
        operator fun invoke(contaId: String): Flow<Long> =
            combine(
                contaRepository.obterTodasContas(),
                movimentacaoRepository.getMovimentacoesPagasByConta(contaId),
            ) { contas, movimentacoes ->
                contas.find { it.id == contaId }?.calcularSaldoComMovimentacoes(movimentacoes) ?: 0L
            }
    }
