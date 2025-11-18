package io.easy.finance.data.local

import io.easy.finance.data.local.dao.ContaDao
import io.easy.finance.data.local.dao.MovimentacaoDao
import io.easy.finance.data.local.entity.ContaEntity
import io.easy.finance.data.local.entity.MovimentacaoEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalDataSource
    @Inject
    constructor(
        database: AppDatabase,
    ) {
        private val contaDao: ContaDao = database.contaDao()
        private val movimentacaoDao: MovimentacaoDao = database.movimentacaoDao()

        suspend fun insertConta(conta: ContaEntity) {
            contaDao.insert(conta)
        }

        fun getAllContas(): Flow<List<ContaEntity>> {
            return contaDao.getAllContas()
        }

        suspend fun getContaById(contaId: String): ContaEntity? {
            return contaDao.getContaById(contaId)
        }

        suspend fun deleteContaById(contaId: String) {
            contaDao.deleteById(contaId)
        }

        suspend fun deleteAllContas() {
            contaDao.deleteAll()
        }

        suspend fun insertMovimentacao(movimentacao: MovimentacaoEntity) {
            movimentacaoDao.insert(movimentacao)
        }

        suspend fun updateMovimentacao(movimentacao: MovimentacaoEntity) {
            movimentacaoDao.update(movimentacao)
        }

        fun getAllMovimentacoes(): Flow<List<MovimentacaoEntity>> {
            return movimentacaoDao.getAllMovimentacoes()
        }

        suspend fun getMovimentacaoById(movimentacaoId: String): MovimentacaoEntity? {
            return movimentacaoDao.getMovimentacaoById(movimentacaoId)
        }

        fun getMovimentacoesByConta(contaId: String): Flow<List<MovimentacaoEntity>> {
            return movimentacaoDao.getMovimentacoesByConta(contaId)
        }

        suspend fun deleteMovimentacaoById(movimentacaoId: String) {
            movimentacaoDao.deleteById(movimentacaoId)
        }

        suspend fun deleteAllMovimentacoes() {
            movimentacaoDao.deleteAll()
        }
    }
