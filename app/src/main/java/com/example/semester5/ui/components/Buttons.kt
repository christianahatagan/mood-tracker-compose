package com.example.semester5.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color


@Composable
fun HoverButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    baseColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()

    val targetColor =
        when {
            pressed -> baseColor.darken(0.12f)
            hovered -> baseColor.darken(0.06f)
            else    -> baseColor
        }

    val animated = animateColorAsState(targetColor, label = "hoverBtnColor")

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.hoverable(interaction),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = animated.value,
            contentColor   = contentColor,
            disabledContainerColor = baseColor.copy(alpha = 0.4f),
            disabledContentColor   = contentColor.copy(alpha = 0.8f)
        ),
        interactionSource = interaction
    ) {
        Text(text)
    }
}

private fun Color.darken(amount: Float): Color {
    val f = (1f - amount).coerceIn(0f, 1f)
    return Color(red * f, green * f, blue * f, alpha)
}
