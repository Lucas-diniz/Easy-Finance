package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Tipo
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
                val conta = contas.find { it.id == contaId }
                val saldoInicial = conta?.saldo ?: 0L

                val entradas =
                    movimentacoes
                        .filter { it.tipo == Tipo.ENTRADA }
                        .sumOf { it.valor }

                val saidas =
                    movimentacoes
                        .filter { it.tipo == Tipo.SAIDA }
                        .sumOf { it.valor }

                saldoInicial + entradas - saidas
            }
    }
