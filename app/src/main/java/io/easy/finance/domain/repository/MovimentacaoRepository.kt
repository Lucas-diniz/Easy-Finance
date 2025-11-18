package io.easy.finance.domain.repository

import io.easy.finance.domain.entity.Movimentacao
import kotlinx.coroutines.flow.Flow

interface MovimentacaoRepository {
    suspend fun insert(movimentacao: Movimentacao)

    suspend fun update(movimentacao: Movimentacao)

    fun getAllMovimentacoes(): Flow<List<Movimentacao>>

    suspend fun getMovimentacaoById(movimentacaoId: String): Movimentacao?

    fun getMovimentacoesByConta(contaId: String): Flow<List<Movimentacao>>

    fun getMovimentacoesPagasByConta(contaId: String): Flow<List<Movimentacao>>

    suspend fun deleteById(movimentacaoId: String)
}
