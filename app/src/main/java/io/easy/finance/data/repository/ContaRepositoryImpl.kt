package io.easy.finance.data.repository

import io.easy.finance.data.local.LocalDataSource
import io.easy.finance.data.local.entity.toDomain
import io.easy.finance.data.local.entity.toEntity
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.repository.ContaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ContaRepositoryImpl
    @Inject
    constructor(
        private val localDataSource: LocalDataSource,
    ) : ContaRepository {
        override suspend fun cadastrarConta(conta: Conta) {
            localDataSource.insertConta(conta.toEntity())
        }

        override fun obterTodasContas(): Flow<List<Conta>> {
            return localDataSource.getAllContas()
                .map { entities -> entities.map { it.toDomain() } }
        }

        override suspend fun obterContaPorId(contaId: String): Conta? {
            return localDataSource.getContaById(contaId)?.toDomain()
        }

        override suspend fun deletarConta(contaId: String) {
            localDataSource.deleteContaById(contaId)
        }
    }
