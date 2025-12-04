package io.easy.finance.domain.usecase.movimentacao.recorente

import io.easy.finance.data.local.dao.MovimentacaoRecorenteDao
import io.easy.finance.data.local.entity.MovimentacaoRecorente
import io.easy.finance.domain.entity.Status
import java.util.UUID
import javax.inject.Inject

class SalvarMovimentacaoRecorenteStatusUseCase
@Inject
constructor(
    private val movimentacaoRecorenteDao: MovimentacaoRecorenteDao,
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
        val override = MovimentacaoRecorente(
            id = UUID.randomUUID().toString(),
            movimentacaoRecorrenteId = movimentacaoRecorrenteId,
            mes = mes,
            ano = ano,
            novoStatus = novoStatus,
        )

        movimentacaoRecorenteDao.insert(override)
    }
}