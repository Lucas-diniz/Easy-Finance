package io.easy.finance.domain.usecase

import io.easy.finance.data.local.dao.StatusOverrideDao
import io.easy.finance.data.local.entity.StatusOverrideEntity
import io.easy.finance.domain.entity.Status
import java.util.UUID
import javax.inject.Inject

class SalvarStatusOverrideUseCase
    @Inject
    constructor(
        private val statusOverrideDao: StatusOverrideDao,
    ) {
        /**
         * Salva uma sobrescrita de status para uma movimentação recorrente em um mês específico.
         * Usado quando o usuário quer mudar o status de apenas um mês de uma recorrente.
         */
        suspend operator fun invoke(
            movimentacaoRecorrenteId: String,
            mes: Int,
            ano: Int,
            novoStatus: Status,
        ) {
            val override =
                StatusOverrideEntity(
                    id = UUID.randomUUID().toString(),
                    movimentacaoRecorrenteId = movimentacaoRecorrenteId,
                    mes = mes,
                    ano = ano,
                    novoStatus = novoStatus,
                )

            statusOverrideDao.insert(override)
        }
    }
