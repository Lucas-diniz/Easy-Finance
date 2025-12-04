package io.easy.finance.domain.usecase.movimentacao.recorente

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRecorenteRepository
import java.time.YearMonth
import javax.inject.Inject

class ExpandirMovimentacoesRecorrentesUseCase
    @Inject
    constructor(
        private val repository: MovimentacaoRecorenteRepository,
    ) {
        suspend operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mesInicio: YearMonth,
            mesFim: YearMonth,
        ): List<Movimentacao> {
            return mutableListOf<Movimentacao>().apply {
                movimentacoes.forEach { mov ->
                    if (mov.recorrente) {
                        var mesDeCadastro = mov.mesAno
                        val dataFim = mov.dataFim?.let { YearMonth.from(it) }

                        val limite = if (dataFim != null && dataFim < mesFim) dataFim else mesFim

                        while (mesDeCadastro <= limite) {
                            if (mesDeCadastro >= mesInicio) {
                                val movMesNovo = mov.expandirParaMes(mesDeCadastro)

                                val override = repository.obterMovimentacao(
                                    movMesNovo.extractOriginalId(),
                                    movMesNovo.data.monthValue,
                                    movMesNovo.data.year,
                                )

                                val movimentacaoFinal = override?.let {
                                    movMesNovo.copy(status = it.novoStatus)
                                } ?: movMesNovo

                                this.add(movimentacaoFinal)
                            }
                            mesDeCadastro = mesDeCadastro.plusMonths(1)
                        }
                    } else {
                        this.add(mov)
                    }
                }
            }
        }

        fun isVirtual(movimentacaoId: String): Boolean = movimentacaoId.contains("_")

        fun extrairIdOriginal(movimentacaoId: String): String =
            if (isVirtual(movimentacaoId)) movimentacaoId.substringBefore("_") else movimentacaoId
    }