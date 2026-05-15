package uz.angrykitten.uzwordle.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import uz.angrykitten.uzwordle.domain.model.BoardState
import uz.angrykitten.uzwordle.domain.model.GuessRow

@Composable
fun GameBoard(
    boardState: BoardState,
    invalidRowIndex: Int?,
    modifier: Modifier = Modifier
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val tileSize: Dp = minOf(
        (screenWidth - 48.dp - 4.dp * 6) / 5,
        62.dp
    )
    val spacing = 6.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        boardState.rows.forEachIndexed { rowIndex, row ->
            GameRow(
                row = row,
                tileSize = tileSize,
                isInvalid = invalidRowIndex == rowIndex,
                spacing = spacing
            )
        }
    }
}

@Composable
private fun GameRow(
    row: GuessRow,
    tileSize: Dp,
    isInvalid: Boolean,
    spacing: Dp
) {
    // Shake animation for invalid words
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isInvalid) {
        if (isInvalid) {
            repeat(3) {
                shakeOffset.animateTo(10f, animationSpec = tween(50))
                shakeOffset.animateTo(-10f, animationSpec = tween(50))
            }
            shakeOffset.animateTo(0f, animationSpec = tween(50))
        }
    }

    Row(
        modifier = Modifier
            .graphicsLayer(translationX = shakeOffset.value),
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        row.tiles.forEachIndexed { index, tileState ->
            GameTile(
                tileState = tileState,
                size = tileSize,
                index = index
            )
        }
    }
}
