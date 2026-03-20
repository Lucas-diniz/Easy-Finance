package io.easy.finance.domain.repository

import io.easy.finance.domain.entity.MovimentacaoRecorente

interface MovimentacaoRecorenteRepository {
    suspend fun salvarMovimentacao(movimentacaoRecorente: MovimentacaoRecorente)

    suspend fun obterMovimentacao(
        movimentacaoId: String,
        mes: Int,
        ano: Int,
    ): MovimentacaoRecorente?

    suspend fun deletarMovimentacao(id: String)

    suspend fun deletarPorMovimentacao(movimentacaoId: String)
}
