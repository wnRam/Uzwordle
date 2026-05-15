package uz.angrykitten.uzwordle.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.uzwordle.domain.model.KeyState
import uz.angrykitten.uzwordle.ui.theme.LocalGameColors

/**
 * Resolves the display state for a keyboard key.
 * For single-char keys: direct lookup by character.
 * For multi-char keys (Sh, Ch, Ng, O', G'): always DEFAULT.
 * These are just input shortcuts — coloring them based on individual
 * characters would be misleading (e.g. "Ng" turning green when only "n" is correct).
 */
private fun resolveKeyState(keyValue: String, keyStates: Map<String, KeyState>): KeyState {
    if (keyValue.length == 1) {
        return keyStates[keyValue.lowercase()] ?: KeyState.DEFAULT
    }
    // Multi-char keys are shortcuts, not individual letters — don't color them
    return KeyState.DEFAULT
}

@Composable
fun UzbekKeyboard(
    keyStates: Map<String, KeyState>,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 3.dp

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val totalWidth = maxWidth
        val keyWidth = (totalWidth - gap * 9) / 10
        val keyHeight = 48.dp

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            // Row 1: Q V E R T Y U I O P
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                listOf("Q", "V", "E", "R", "T", "Y", "U", "I", "O", "P").forEach { key ->
                    LetterKey(
                        label = key,
                        state = resolveKeyState(key, keyStates),
                        width = keyWidth,
                        height = keyHeight,
                        onClick = { onKeyPress(key.lowercase()) }
                    )
                }
            }

            // Row 2: A S D F G H J K L (9 keys, centered)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally)
            ) {
                listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").forEach { key ->
                    LetterKey(
                        label = key,
                        state = resolveKeyState(key, keyStates),
                        width = keyWidth,
                        height = keyHeight,
                        onClick = { onKeyPress(key.lowercase()) }
                    )
                }
            }

            // Row 3: ⌫ Z X Sh Ch Ng B N M ↵
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                val actionWidth = keyWidth * 1.35f
                val row3Keys = listOf("Z", "X", "Sh", "Ch", "Ng", "B", "N", "M")
                val row3LetterWidth = (totalWidth - actionWidth * 2 - gap * (row3Keys.size + 1)) / row3Keys.size

                ActionKey(width = actionWidth, height = keyHeight, onClick = onBackspace) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Backspace",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }

                row3Keys.forEach { key ->
                    LetterKey(
                        label = key,
                        state = resolveKeyState(key, keyStates),
                        width = row3LetterWidth,
                        height = keyHeight,
                        onClick = { onKeyPress(key.lowercase()) }
                    )
                }

                ActionKey(width = actionWidth, height = keyHeight, onClick = onEnter) {
                    Text(
                        text = "↵",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Row 4: O' G' (Uzbek special — type 2 chars each)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                val specialKeys = listOf("O'" to "o'", "G'" to "g'")
                val specialWidth = (totalWidth - gap * (specialKeys.size - 1)) / specialKeys.size

                specialKeys.forEach { (display, value) ->
                    LetterKey(
                        label = display,
                        state = resolveKeyState(value, keyStates),
                        width = specialWidth,
                        height = keyHeight,
                        onClick = { onKeyPress(value) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LetterKey(
    label: String,
    state: KeyState,
    width: Dp,
    height: Dp,
    onClick: () -> Unit
) {
    val gameColors = LocalGameColors.current

    val backgroundColor by animateColorAsState(
        targetValue = when (state) {
            KeyState.CORRECT -> gameColors.keyCorrect
            KeyState.PRESENT -> gameColors.keyPresent
            KeyState.ABSENT -> gameColors.keyAbsent
            KeyState.DEFAULT -> gameColors.keyDefault
        },
        animationSpec = tween(300),
        label = "keyBg"
    )

    val textColor = when (state) {
        KeyState.CORRECT, KeyState.PRESENT -> Color.White
        KeyState.ABSENT -> Color.White.copy(alpha = 0.7f)
        KeyState.DEFAULT -> gameColors.keyText
    }

    val fontSize = when {
        label.length > 2 -> 10.sp
        label.length > 1 -> 12.sp
        else -> 14.sp
    }

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun ActionKey(
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val gameColors = LocalGameColors.current

    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(6.dp))
            .background(gameColors.keyDefault)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
