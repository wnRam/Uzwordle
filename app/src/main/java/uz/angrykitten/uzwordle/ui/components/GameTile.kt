package uz.angrykitten.uzwordle.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.angrykitten.uzwordle.domain.model.TileState
import uz.angrykitten.uzwordle.ui.theme.LocalGameColors

@Composable
fun GameTile(
    tileState: TileState,
    size: Dp,
    index: Int = 0,
    modifier: Modifier = Modifier
) {
    val gameColors = LocalGameColors.current

    val backgroundColor by animateColorAsState(
        targetValue = when (tileState) {
            is TileState.Correct -> gameColors.tileCorrect
            is TileState.Present -> gameColors.tilePresent
            is TileState.Absent -> gameColors.tileAbsent
            is TileState.Filled -> gameColors.tileEmpty
            is TileState.Empty -> gameColors.tileEmpty
        },
        animationSpec = tween(300, delayMillis = index * 100),
        label = "tileBgColor"
    )

    val borderColor by animateColorAsState(
        targetValue = when (tileState) {
            is TileState.Correct -> gameColors.tileCorrect
            is TileState.Present -> gameColors.tilePresent
            is TileState.Absent -> gameColors.tileAbsent
            is TileState.Filled -> gameColors.tileBorderFilled
            is TileState.Empty -> gameColors.tileBorder
        },
        animationSpec = tween(300, delayMillis = index * 100),
        label = "tileBorderColor"
    )

    val textColor by animateColorAsState(
        targetValue = when (tileState) {
            is TileState.Correct, is TileState.Present, is TileState.Absent ->
                gameColors.tileTextEvaluated
            else -> gameColors.tileTextDefault
        },
        animationSpec = tween(300, delayMillis = index * 100),
        label = "tileTextColor"
    )

    // Pop animation when letter is entered
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(tileState) {
        if (tileState is TileState.Filled) {
            popScale.snapTo(0.8f)
            popScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    // Flip animation when evaluated
    val flipRotation = remember { Animatable(0f) }
    var showEvaluatedSide by remember { mutableStateOf(false) }

    LaunchedEffect(tileState) {
        if (tileState.isEvaluated) {
            val delayMs = index * 200L
            kotlinx.coroutines.delay(delayMs)
            flipRotation.animateTo(
                90f,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
            showEvaluatedSide = true
            flipRotation.animateTo(
                0f,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
        } else {
            showEvaluatedSide = false
            flipRotation.snapTo(0f)
        }
    }

    val displayBg = if (showEvaluatedSide) backgroundColor else gameColors.tileEmpty
    val displayBorder = if (showEvaluatedSide) borderColor else {
        when (tileState) {
            is TileState.Filled -> gameColors.tileBorderFilled
            is TileState.Empty -> gameColors.tileBorder
            else -> borderColor
        }
    }
    val displayTextColor = if (showEvaluatedSide) textColor else gameColors.tileTextDefault

    val shape = RoundedCornerShape(8.dp)
    val fontSize = (size.value * 0.45).sp

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer(
                scaleX = popScale.value,
                scaleY = popScale.value,
                rotationX = flipRotation.value
            )
            .clip(shape)
            .background(displayBg)
            .border(2.dp, displayBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        val char = tileState.char
        if (char != null) {
            Text(
                text = char.uppercaseChar().toString(),
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = displayTextColor,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = fontSize,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
