package io.easy.finance.domain.entity

import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class MovimentacaoMensal(
    val mes: Int,
    val ano: Int,
    val totalEntrada: Long,
    val totalSaida: Long,
) {
    val diferenca: Long
        get() = totalEntrada - totalSaida

    val yearMonth: YearMonth
        get() = YearMonth.of(ano, mes)

    fun getNomeCompleto(): String {
        val mesNome =
            Month.of(mes)
                .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
                .replaceFirstChar { it.uppercase() }
        return "$mesNome $ano"
    }

    fun formatarEntrada(): String = String.format("R$ %.2f", totalEntrada / 100.0)

    fun formatarSaida(): String = String.format("R$ %.2f", totalSaida / 100.0)

    fun formatarDiferenca(): String = String.format("R$ %.2f", diferenca / 100.0)

    companion object {
        fun calcularDe(
            movimentacoes: List<Movimentacao>,
            yearMonth: YearMonth,
            incluirPendentes: Boolean = false,
        ): MovimentacaoMensal {
            val movimentacoesDoMes =
                if (incluirPendentes) {
                    movimentacoes
                } else {
                    movimentacoes.filter { it.isPago() }
                }

            val totalEntrada =
                movimentacoesDoMes
                    .filter { it.isEntrada() }
                    .sumOf { it.valor }

            val totalSaida =
                movimentacoesDoMes
                    .filter { it.isSaida() }
                    .sumOf { it.valor }

            return MovimentacaoMensal(
                mes = yearMonth.monthValue,
                ano = yearMonth.year,
                totalEntrada = totalEntrada,
                totalSaida = totalSaida,
            )
        }
    }
}
