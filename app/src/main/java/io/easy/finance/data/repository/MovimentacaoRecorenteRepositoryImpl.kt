package io.easy.finance.data.repository

import io.easy.finance.data.local.LocalDataSource
import io.easy.finance.data.local.entity.toDomain
import io.easy.finance.data.local.entity.toEntity
import io.easy.finance.domain.entity.MovimentacaoRecorente
import io.easy.finance.domain.repository.MovimentacaoRecorenteRepository
import javax.inject.Inject

class MovimentacaoRecorenteRepositoryImpl
    @Inject
    constructor(
        private val localDataSource: LocalDataSource,
    ) : MovimentacaoRecorenteRepository {
        override suspend fun salvarMovimentacao(movimentacaoRecorente: MovimentacaoRecorente) {
            localDataSource.insertMovimentacaoRecorente(movimentacaoRecorente.toEntity())
        }

        override suspend fun obterMovimentacao(
            movimentacaoId: String,
            mes: Int,
            ano: Int,
        ): MovimentacaoRecorente? {
            return localDataSource.getMovimentacaoRecorente(movimentacaoId, mes, ano)?.toDomain()
        }

        override suspend fun deletarMovimentacao(id: String) {
            localDataSource.deleteMovimentacaoRecorente(id)
        }

        override suspend fun deletarPorMovimentacao(movimentacaoId: String) {
            localDataSource.deleteMovimentacaoRecorenteByMovimentacaoId(movimentacaoId)
        }
    }
