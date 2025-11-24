package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

class ExpandirMovimentacoesRecorrentesUseCase
    @Inject
    constructor() {
        /**
         * Expande movimentações recorrentes para aparecer em todos os meses
         * desde a data de cadastro até a data fim (ou indefinidamente).
         *
         * @param movimentacoes Lista original de movimentações do banco
         * @param mesInicio Mês inicial para expansão (inclusive)
         * @param mesFim Mês final para expansão (inclusive)
         * @return Lista com movimentações originais não-recorrentes + instâncias virtuais das recorrentes
         */
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mesInicio: YearMonth,
            mesFim: YearMonth,
        ): List<Movimentacao> {
            val resultado = mutableListOf<Movimentacao>()

            movimentacoes.forEach { mov ->
                if (mov.recorrente) {
                    // Movimentação recorrente - expandir para múltiplos meses
                    val dataRegistro = YearMonth.from(mov.data)
                    val dataLimite = mov.dataFim?.let { YearMonth.from(it) }

                    // Gerar instâncias para cada mês desde o registro até o fim (ou mesFim)
                    var mesCorrente = dataRegistro

                    // O limite é o menor entre: dataFim da movimentação ou mesFim do parâmetro
                    val limite =
                        if (dataLimite != null && dataLimite < mesFim) {
                            dataLimite
                        } else {
                            mesFim
                        }

                    while (mesCorrente <= limite) {
                        if (mesCorrente >= mesInicio) {
                            // Criar instância virtual para este mês
                            // ID composto: originalId_ano_mes (para garantir unicidade)
                            val movimentacaoVirtual =
                                mov.copy(
                                    id = "${mov.id}_${mesCorrente.year}_${mesCorrente.monthValue}",
                                    data =
                                        LocalDate.of(
                                            mesCorrente.year,
                                            mesCorrente.monthValue,
                                            // Ajustar dia se necessário (ex: 31 de janeiro -> 28 de fevereiro)
                                            mov.data.dayOfMonth.coerceAtMost(mesCorrente.lengthOfMonth()),
                                        ),
                                )
                            resultado.add(movimentacaoVirtual)
                        }
                        mesCorrente = mesCorrente.plusMonths(1)
                    }
                } else {
                    // Movimentação não-recorrente - adicionar como está
                    resultado.add(mov)
                }
            }

            return resultado
        }

        /**
         * Verifica se um ID de movimentação é virtual (gerado pela expansão)
         */
        fun isVirtual(movimentacaoId: String): Boolean {
            return movimentacaoId.contains("_")
        }

        /**
         * Extrai o ID original de uma movimentação virtual
         */
        fun extrairIdOriginal(movimentacaoId: String): String {
            return if (isVirtual(movimentacaoId)) {
                movimentacaoId.substringBefore("_")
            } else {
                movimentacaoId
            }
        }
    }
