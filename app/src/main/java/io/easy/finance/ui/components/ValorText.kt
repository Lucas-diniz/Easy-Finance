package io.easy.finance.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import io.easy.finance.domain.entity.Tipo

@Composable
fun ValorText(
    valor: Long,
    tipo: Tipo? = null,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    modifier: Modifier = Modifier,
) {
    val color =
        when (tipo) {
            Tipo.ENTRADA -> MaterialTheme.colorScheme.primary
            Tipo.SAIDA -> MaterialTheme.colorScheme.error
            null -> Color.Unspecified
        }

    Text(
        text = String.format("R$ %.2f", valor / 100.0),
        style = style,
        color = color,
        modifier = modifier,
    )
}

@Composable
fun ValorDiferencaText(
    valor: Long,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    modifier: Modifier = Modifier,
) {
    val color =
        if (valor >= 0) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.error
        }

    Text(
        text = String.format("R$ %.2f", valor / 100.0),
        style = style,
        color = color,
        modifier = modifier,
    )
}
