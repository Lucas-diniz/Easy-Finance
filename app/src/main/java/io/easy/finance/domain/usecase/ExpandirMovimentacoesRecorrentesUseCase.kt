package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import java.time.YearMonth
import javax.inject.Inject

class ExpandirMovimentacoesRecorrentesUseCase
    @Inject
    constructor() {
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mesInicio: YearMonth,
            mesFim: YearMonth,
        ): List<Movimentacao> {
            val resultado = mutableListOf<Movimentacao>()

            movimentacoes.forEach { mov ->
                if (mov.recorrente) {
                    val dataRegistro = mov.mesAno
                    val dataLimite = mov.dataFim?.let { YearMonth.from(it) }
                    var mesCorrente = dataRegistro

                    val limite = if (dataLimite != null && dataLimite < mesFim) dataLimite else mesFim

                    while (mesCorrente <= limite) {
                        if (mesCorrente >= mesInicio) {
                            resultado.add(mov.expandirParaMes(mesCorrente))
                        }
                        mesCorrente = mesCorrente.plusMonths(1)
                    }
                } else {
                    resultado.add(mov)
                }
            }

            return resultado
        }

        fun isVirtual(movimentacaoId: String): Boolean = movimentacaoId.contains("_")

        fun extrairIdOriginal(movimentacaoId: String): String =
            if (isVirtual(movimentacaoId)) movimentacaoId.substringBefore("_") else movimentacaoId
    }
