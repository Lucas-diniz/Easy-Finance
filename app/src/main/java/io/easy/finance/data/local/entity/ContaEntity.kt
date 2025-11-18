package io.easy.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.easy.finance.domain.entity.Conta

@Entity(tableName = "contas")
data class ContaEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val saldo: Long,
)

fun ContaEntity.toDomain(): Conta {
    return Conta(
        id = id,
        nome = nome,
        saldo = saldo,
    )
}

fun Conta.toEntity(): ContaEntity {
    return ContaEntity(
        id = id,
        nome = nome,
        saldo = saldo,
    )
}
