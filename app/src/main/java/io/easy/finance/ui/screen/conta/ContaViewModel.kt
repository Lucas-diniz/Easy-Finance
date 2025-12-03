package io.easy.finance.ui.screen.conta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.usecase.conta.CadastrarConta
import io.easy.finance.domain.usecase.conta.CalcularSaldoConta
import io.easy.finance.domain.usecase.conta.ObterContas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ContaViewModel
    @Inject
    constructor(
        private val cadastrarConta: CadastrarConta,
        private val obterContas: ObterContas,
        private val calcularSaldoConta: CalcularSaldoConta,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(ContaUiState())
        val uiState: StateFlow<ContaUiState> = _uiState.asStateFlow()

        init {
            carregarContas()
        }

        private fun carregarContas() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                obterContas()
                    .catch { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.message ?: "Erro ao carregar contas",
                            )
                        }
                    }
                    .collect { contas ->
                        _uiState.update {
                            it.copy(
                                contas = contas,
                                isLoading = false,
                                errorMessage = null,
                            )
                        }

                        calcularSaldosDeTodasContas(contas.map { it.id })
                    }
            }
        }

        private fun calcularSaldosDeTodasContas(contaIds: List<String>) {
            viewModelScope.launch {
                val flows =
                    contaIds.map { contaId ->
                        calcularSaldoConta(contaId)
                    }

                combine(flows) { saldos ->
                    contaIds.zip(saldos).toMap()
                }.catch { error ->
                    _uiState.update {
                        it.copy(
                            errorMessage = error.message ?: "Erro ao calcular saldos",
                        )
                    }
                }.collect { saldosMap ->
                    _uiState.update {
                        it.copy(saldosCalculados = saldosMap)
                    }
                }
            }
        }

        fun salvarConta(
            nome: String,
            saldo: Long,
        ) {
            viewModelScope.launch {
                try {
                    _uiState.update { it.copy(isLoading = true) }

                    val novaConta =
                        Conta(
                            id = UUID.randomUUID().toString(),
                            nome = nome,
                            saldo = saldo,
                        )

                    cadastrarConta(novaConta)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Erro ao salvar conta",
                        )
                    }
                }
            }
        }

        fun limparErro() {
            _uiState.update { it.copy(errorMessage = null) }
        }
    }
