package io.easy.finance.domain.entity

import java.time.LocalDate
import java.time.YearMonth

data class Movimentacao(
    val id: String,
    val tag: String,
    val conta: Conta,
    val tipo: Tipo,
    val status: Status,
    val descricao: String,
    val valor: Long,
    val data: LocalDate,
    val recorrente: Boolean = false,
    val dataFim: LocalDate? = null,
) {
    val mesAno: YearMonth
        get() = YearMonth.of(data.year, data.month)

    fun isPago(): Boolean = status == Status.PAGO

    fun isEntrada(): Boolean = tipo == Tipo.ENTRADA

    fun isSaida(): Boolean = tipo == Tipo.SAIDA

    fun isVirtualId(): Boolean = id.contains("_")

    fun extractOriginalId(): String = if (isVirtualId()) id.substringBefore("_") else id

    fun expandirParaMes(yearMonth: YearMonth): Movimentacao =
        copy(
            id = "${extractOriginalId()}_${yearMonth.year}_${yearMonth.monthValue}",
            data =
                LocalDate.of(
                    yearMonth.year,
                    yearMonth.monthValue,
                    data.dayOfMonth.coerceAtMost(yearMonth.lengthOfMonth()),
                ),
        )

    fun isAtivaNoMes(yearMonth: YearMonth): Boolean {
        if (!recorrente) {
            return mesAno == yearMonth
        }

        val mesRegistro = mesAno
        val mesLimite = dataFim?.let { YearMonth.from(it) }

        return yearMonth >= mesRegistro && (mesLimite == null || yearMonth <= mesLimite)
    }

    fun formatarValor(): String = String.format("R$ %.2f", valor / 100.0)
}
