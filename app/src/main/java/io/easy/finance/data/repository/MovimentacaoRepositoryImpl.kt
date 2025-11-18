package io.easy.finance.data.repository

import io.easy.finance.data.local.LocalDataSource
import io.easy.finance.data.local.entity.toDomain
import io.easy.finance.data.local.entity.toEntity
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovimentacaoRepositoryImpl
    @Inject
    constructor(
        private val localDataSource: LocalDataSource,
    ) : MovimentacaoRepository {
        override suspend fun insert(movimentacao: Movimentacao) {
            localDataSource.insertMovimentacao(movimentacao.toEntity())
        }

        override suspend fun update(movimentacao: Movimentacao) {
            localDataSource.updateMovimentacao(movimentacao.toEntity())
        }

        override fun getAllMovimentacoes(): Flow<List<Movimentacao>> {
            return localDataSource.getAllMovimentacoes()
                .map { entities ->
                    entities.mapNotNull { entity ->
                        val conta = localDataSource.getContaById(entity.contaId)
                        conta?.let { entity.toDomain(it.toDomain()) }
                    }
                }
        }

        override suspend fun getMovimentacaoById(movimentacaoId: String): Movimentacao? {
            val entity = localDataSource.getMovimentacaoById(movimentacaoId) ?: return null
            val conta = localDataSource.getContaById(entity.contaId) ?: return null
            return entity.toDomain(conta.toDomain())
        }

        override fun getMovimentacoesByConta(contaId: String): Flow<List<Movimentacao>> {
            return localDataSource.getMovimentacoesByConta(contaId)
                .map { entities ->
                    entities.mapNotNull { entity ->
                        val conta = localDataSource.getContaById(entity.contaId)
                        conta?.let { entity.toDomain(it.toDomain()) }
                    }
                }
        }

        override fun getMovimentacoesPagasByConta(contaId: String): Flow<List<Movimentacao>> {
            return localDataSource.getMovimentacoesPagasByConta(contaId)
                .map { entities ->
                    entities.mapNotNull { entity ->
                        val conta = localDataSource.getContaById(entity.contaId)
                        conta?.let { entity.toDomain(it.toDomain()) }
                    }
                }
        }

        override suspend fun deleteById(movimentacaoId: String) {
            localDataSource.deleteMovimentacaoById(movimentacaoId)
        }
    }
