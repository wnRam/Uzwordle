package uz.angrykitten.uzwordle.features.game

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.angrykitten.uzwordle.domain.model.GameState
import uz.angrykitten.uzwordle.ui.components.GameBoard
import uz.angrykitten.uzwordle.ui.components.GameOverDialog
import uz.angrykitten.uzwordle.ui.components.UzbekKeyboard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStats: () -> Unit,
    viewModel: GameViewModel = hiltViewModel()
) {
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val keyStates by viewModel.keyStates.collectAsStateWithLifecycle()
    val invalidRowIndex by viewModel.invalidRowIndex.collectAsStateWithLifecycle()
    val statistics by viewModel.statistics.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    var showGameOver by remember { mutableStateOf(false) }
    LaunchedEffect(gameState) {
        if (gameState is GameState.Won || gameState is GameState.Lost) {
            kotlinx.coroutines.delay(1800)
            showGameOver = true
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "UzWordle",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Orqaga")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToStats) {
                        Icon(Icons.Default.BarChart, contentDescription = "Statistika")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Sozlamalar")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        when (val state = gameState) {
            is GameState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is GameState.Playing, is GameState.Won, is GameState.Lost -> {
                val boardState = when (state) {
                    is GameState.Playing -> state.boardState
                    is GameState.Won -> state.boardState
                    is GameState.Lost -> state.boardState
                    else -> return@Scaffold
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(0.3f))

                    GameBoard(
                        boardState = boardState,
                        invalidRowIndex = invalidRowIndex,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    UzbekKeyboard(
                        keyStates = keyStates,
                        onKeyPress = { viewModel.onKeyPress(it) },
                        onBackspace = { viewModel.onBackspace() },
                        onEnter = { viewModel.onEnter() },
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (showGameOver) {
                    val won = state is GameState.Won
                    val attempts = if (state is GameState.Won) state.attemptNumber else 0
                    val answer = when (state) {
                        is GameState.Lost -> state.answer
                        else -> ""
                    }

                    GameOverDialog(
                        won = won,
                        answer = answer,
                        attempts = attempts,
                        maxAttempts = 6,
                        statistics = statistics,
                        onPlayAgain = {
                            showGameOver = false
                            viewModel.newGame()
                        },
                        onDismiss = { showGameOver = false },
                        onExit = { onNavigateBack() }
                    )
                }
            }
        }
    }
}
