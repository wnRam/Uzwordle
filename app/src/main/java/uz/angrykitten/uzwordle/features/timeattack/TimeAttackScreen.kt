package uz.angrykitten.uzwordle.features.timeattack

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.angrykitten.uzwordle.ui.components.GameBoard
import uz.angrykitten.uzwordle.ui.components.UzbekKeyboard
import uz.angrykitten.uzwordle.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeAttackScreen(
    onNavigateBack: () -> Unit,
    viewModel: TimeAttackViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val keyStates by viewModel.keyStates.collectAsStateWithLifecycle()
    val invalidRowIndex by viewModel.invalidRowIndex.collectAsStateWithLifecycle()
    val taStats by viewModel.timeAttackStats.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Score pop animation
    var scorePopTrigger by remember { mutableIntStateOf(0) }
    var lastPoints by remember { mutableIntStateOf(0) }
    val scorePopScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.wordSolvedEvent.collect { points ->
            lastPoints = points
            scorePopTrigger++
        }
    }

    LaunchedEffect(scorePopTrigger) {
        if (scorePopTrigger > 0) {
            scorePopScale.snapTo(1.5f)
            scorePopScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    // Timer color pulsing when low
    val timerFraction = state.timeRemainingMs / 60_000f
    val isLowTime = state.timeRemainingMs < 10_000L
    val pulseAlpha by animateFloatAsState(
        targetValue = if (isLowTime) 0.3f else 0f,
        animationSpec = if (isLowTime) infiniteRepeatable(
            tween(500), RepeatMode.Reverse
        ) else tween(300),
        label = "pulse"
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "⚡ Time Attack",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = StreakOrange
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Timer bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Background track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                // Fill
                Box(
                    modifier = Modifier
                        .fillMaxWidth(timerFraction.coerceIn(0f, 1f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = if (isLowTime) listOf(LossRed, StreakOrange)
                                else listOf(UzTeal, WinGreen)
                            )
                        )
                )
                // Pulse overlay when low
                if (isLowTime) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(timerFraction.coerceIn(0f, 1f))
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(LossRed.copy(alpha = pulseAlpha))
                    )
                }
            }

            // Stats row: Timer | Score | Combo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Timer
                val seconds = (state.timeRemainingMs / 1000).toInt()
                val timerColor = if (isLowTime) LossRed else MaterialTheme.colorScheme.onSurface
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = timerColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${seconds}s",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = timerColor
                    )
                }

                // Score
                Text(
                    text = "${state.score}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = UzGold,
                    modifier = Modifier.graphicsLayer(
                        scaleX = scorePopScale.value,
                        scaleY = scorePopScale.value
                    )
                )

                // Combo
                if (state.combo > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(StreakOrange, UzGold)
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🔥 x${state.combo}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(60.dp))
                }
            }

            // Multiplier & words guessed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "So'zlar: ${state.wordsGuessed}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.multiplier > 1f) {
                    Text(
                        text = "×${"%.2f".format(state.multiplier)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = StreakOrange
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // Game board
            GameBoard(
                boardState = state.boardState,
                invalidRowIndex = invalidRowIndex,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Keyboard
            UzbekKeyboard(
                keyStates = keyStates,
                onKeyPress = { viewModel.onKeyPress(it) },
                onBackspace = { viewModel.onBackspace() },
                onEnter = { viewModel.onEnter() },
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Game Over dialog
        if (state.isGameOver) {
            TimeAttackGameOverDialog(
                score = state.score,
                wordsGuessed = state.wordsGuessed,
                bestCombo = state.bestCombo,
                highScore = taStats.highScore,
                isNewHighScore = state.score >= taStats.highScore && state.score > 0,
                onPlayAgain = { viewModel.newGame() },
                onDismiss = onNavigateBack
            )
        }
    }
}

@Composable
private fun TimeAttackGameOverDialog(
    score: Int,
    wordsGuessed: Int,
    bestCombo: Int,
    highScore: Int,
    isNewHighScore: Boolean,
    onPlayAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dialogScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(300),
        label = "dialogAlpha"
    )

    LaunchedEffect(Unit) { visible = true }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isNewHighScore) "🏆" else "⏱️",
                    fontSize = 48.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isNewHighScore) "Yangi rekord!" else "Vaqt tugadi!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isNewHighScore) UzGold else MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Score display
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = UzGold
                )
                Text(
                    text = "ball",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem("So'zlar", "$wordsGuessed")
                    StatItem("Combo", "x$bestCombo")
                    StatItem("Rekord", "$highScore")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Chiqish")
                    }
                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StreakOrange
                        )
                    ) {
                        Text("Yana!", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
