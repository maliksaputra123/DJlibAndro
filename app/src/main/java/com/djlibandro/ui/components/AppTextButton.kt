package com.djlibandro.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.djlibandro.ui.theme.MusicRed
import com.djlibandro.ui.theme.NavButton
import com.djlibandro.ui.theme.TextButtonMinHeight
import com.djlibandro.ui.theme.TextTertiary

/**
 * Text or icon button for navigation bars and headers (FIX-6 B1).
 * Borderless/backgroundless, text styled with NavButton (red when enabled, TextTertiary when disabled).
 * Minimum touch target: 48dp width x TextButtonMinHeight (44dp).
 * Includes 14dp spinner slot for scanning/loading state.
 */
@Composable
fun AppTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    textColor: Color = MusicRed,
    textStyle: TextStyle = NavButton,
    content: (@Composable RowScope.() -> Unit)? = null
) {
    val contentColor = if (enabled) textColor else TextTertiary

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = TextButtonMinHeight)
            .clickable(
                role = Role.Button,
                enabled = enabled && !isLoading,
                onClick = onClick,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ),
        contentAlignment = Alignment.Center
    ) {
        if (content != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = MusicRed,
                        strokeWidth = 1.5.dp
                    )
                    if (!text.isNullOrEmpty()) {
                        Spacer(Modifier.width(6.dp))
                    }
                } else if (leadingIcon != null) {
                    leadingIcon()
                    if (!text.isNullOrEmpty()) {
                        Spacer(Modifier.width(4.dp))
                    }
                }

                if (!text.isNullOrEmpty()) {
                    Text(
                        text = text,
                        style = textStyle.copy(color = contentColor)
                    )
                }

                if (trailingIcon != null) {
                    Spacer(Modifier.width(4.dp))
                    trailingIcon()
                }
            }
        }
    }
}

@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    textColor: Color = MusicRed,
    textStyle: TextStyle = NavButton
) {
    AppTextButton(
        onClick = onClick,
        modifier = modifier,
        text = text,
        enabled = enabled,
        isLoading = isLoading,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        textColor = textColor,
        textStyle = textStyle,
        content = null
    )
}
