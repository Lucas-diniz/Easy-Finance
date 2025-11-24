package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import java.time.YearMonth
import javax.inject.Inject

class FiltrarMovimentacoesPorMesUseCase
    @Inject
    constructor(
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mes: Int,
            ano: Int,
        ): List<Movimentacao> {
            // Expandir movimentações recorrentes para o mês solicitado
            val mesAlvo = YearMonth.of(ano, mes)
            val movimentacoesExpandidas = expandirRecorrentes(movimentacoes, mesAlvo, mesAlvo)

            return movimentacoesExpandidas.filter {
                it.data.monthValue == mes && it.data.year == ano
            }
        }
    }
