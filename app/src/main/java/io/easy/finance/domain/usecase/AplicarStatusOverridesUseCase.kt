package io.easy.finance.domain.usecase

import io.easy.finance.data.local.dao.StatusOverrideDao
import io.easy.finance.domain.entity.Movimentacao
import java.time.YearMonth
import javax.inject.Inject

class AplicarStatusOverridesUseCase
    @Inject
    constructor(
        private val statusOverrideDao: StatusOverrideDao,
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        /**
         * Aplica sobrescritas de status às movimentações recorrentes expandidas.
         * Usado para permitir que cada mês tenha seu próprio status (PAGO/PENDENTE).
         */
        suspend operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mesInicio: YearMonth,
            mesFim: YearMonth,
        ): List<Movimentacao> {
            // Primeiro expandir as recorrentes
            val expandidas = expandirRecorrentes(movimentacoes, mesInicio, mesFim)

            // Buscar todas as sobrescritas de status
            val overridesMap = mutableMapOf<String, MutableMap<YearMonth, io.easy.finance.domain.entity.Status>>()

            // Como não temos um método para buscar todas de uma vez de forma suspensa,
            // vamos processar as movimentações recorrentes
            val resultado =
                expandidas.map { mov ->
                    if (expandirRecorrentes.isVirtual(mov.id)) {
                        // É uma instância virtual de recorrente
                        val idOriginal = expandirRecorrentes.extrairIdOriginal(mov.id)
                        val mes = mov.data.monthValue
                        val ano = mov.data.year

                        // Buscar override para este mês específico
                        val override = statusOverrideDao.getOverride(idOriginal, mes, ano)

                        if (override != null) {
                            // Aplicar o status sobrescrito
                            mov.copy(status = override.novoStatus)
                        } else {
                            // Manter o status original
                            mov
                        }
                    } else {
                        // Movimentação não-recorrente, retornar como está
                        mov
                    }
                }

            return resultado
        }
    }
