package io.easy.finance.domain.entity

data class Conta(
    val id: String,
    val nome: String,
    val saldo: Long,
) {
    fun calcularSaldoComMovimentacoes(movimentacoes: List<Movimentacao>): Long {
        val entradas =
            movimentacoes
                .filter { it.isEntrada() && it.isPago() }
                .sumOf { it.valor }

        val saidas =
            movimentacoes
                .filter { it.isSaida() && it.isPago() }
                .sumOf { it.valor }

        return saldo + entradas - saidas
    }

    fun formatarSaldo(): String = String.format("R$ %.2f", saldo / 100.0)
}
