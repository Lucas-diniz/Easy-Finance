package io.easy.finance.domain.repository

import io.easy.finance.domain.entity.Conta
import kotlinx.coroutines.flow.Flow

interface ContaRepository {
    suspend fun cadastrarConta(conta: Conta)

    fun obterTodasContas(): Flow<List<Conta>>

    suspend fun obterContaPorId(contaId: String): Conta?

    suspend fun deletarConta(contaId: String)
}
