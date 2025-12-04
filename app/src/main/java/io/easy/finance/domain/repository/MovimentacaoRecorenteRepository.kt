package io.easy.finance.domain.repository

import io.easy.finance.domain.entity.MovimentacaoRecorente

interface MovimentacaoRecorenteRepository {
    suspend fun salvarOverride(override: MovimentacaoRecorente)

    suspend fun obterOverride(
        movimentacaoId: String,
        mes: Int,
        ano: Int,
    ): MovimentacaoRecorente?

    suspend fun deletarOverride(id: String)

    suspend fun deletarOverridesPorMovimentacao(movimentacaoId: String)
}
