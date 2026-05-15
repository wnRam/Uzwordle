package uz.angrykitten.uzwordle.features.game

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import uz.angrykitten.uzwordle.core.NormalizationUtils
import uz.angrykitten.uzwordle.data.model.UserSettings
import uz.angrykitten.uzwordle.data.repository.SettingsRepository
import uz.angrykitten.uzwordle.data.repository.StatisticsRepository
import uz.angrykitten.uzwordle.data.repository.WordRepository
import uz.angrykitten.uzwordle.domain.WordEvaluator
import uz.angrykitten.uzwordle.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val wordEvaluator: WordEvaluator,
    private val statisticsRepository: StatisticsRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val _gameState = MutableStateFlow<GameState>(GameState.Loading)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _keyStates = MutableStateFlow<Map<String, KeyState>>(emptyMap())
    val keyStates: StateFlow<Map<String, KeyState>> = _keyStates.asStateFlow()

    private val _invalidRowIndex = MutableStateFlow<Int?>(null)
    val invalidRowIndex: StateFlow<Int?> = _invalidRowIndex.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val statistics = statisticsRepository.statistics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), uz.angrykitten.uzwordle.data.model.GameStatistics())

    val settings: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private var targetWord: String = ""
    private val currentInput = StringBuilder()

    init {
        initializeGame()
    }

    private fun initializeGame() {
        viewModelScope.launch {
            try {
                wordRepository.initialize()
                targetWord = wordRepository.getRandomWord()
                _gameState.value = GameState.Playing(BoardState.initial())
                _keyStates.value = emptyMap()
                currentInput.clear()
            } catch (e: Exception) {
                _toastMessage.emit("Xatolik yuz berdi: ${e.message}")
            }
        }
    }

    fun onKeyPress(keyValue: String) {
        val state = _gameState.value
        if (state !is GameState.Playing) return
        if (state.boardState.isComplete) return

        // Key value may be multi-char (e.g. "sh", "o'") — add each char individually
        val normalized = NormalizationUtils.normalize(keyValue)
        for (char in normalized) {
            if (currentInput.length >= 5) break
            currentInput.append(char)
        }
        _gameState.value = GameState.Playing(updateCurrentRow(state.boardState))
        triggerHaptic(HapticType.LIGHT)
    }

    fun onBackspace() {
        val state = _gameState.value
        if (state !is GameState.Playing) return
        if (currentInput.isEmpty()) return

        currentInput.deleteCharAt(currentInput.lastIndex)
        _gameState.value = GameState.Playing(updateCurrentRow(state.boardState))
    }

    fun onEnter() {
        val state = _gameState.value
        if (state !is GameState.Playing) return

        val board = state.boardState
        if (currentInput.length != 5) {
            triggerInvalidRow(board.currentRowIndex)
            viewModelScope.launch { _toastMessage.emit("Harflar yetarli emas") }
            return
        }

        val guess = currentInput.toString()
        if (!wordRepository.isValidWord(guess)) {
            triggerInvalidRow(board.currentRowIndex)
            viewModelScope.launch { _toastMessage.emit("Bunday so'z topilmadi") }
            return
        }

        val evaluation = wordEvaluator.evaluate(guess, targetWord)
        updateKeyStates(guess, evaluation)

        val newRows = board.rows.toMutableList()
        newRows[board.currentRowIndex] = GuessRow(evaluation)

        val isWin = evaluation.all { it is TileState.Correct }
        val nextRowIndex = board.currentRowIndex + 1
        val newBoard = board.copy(rows = newRows, currentRowIndex = nextRowIndex)
        currentInput.clear()

        if (isWin) {
            _gameState.value = GameState.Won(newBoard, nextRowIndex)
            triggerHaptic(HapticType.SUCCESS)
            viewModelScope.launch { statisticsRepository.recordWin(nextRowIndex) }
        } else if (nextRowIndex >= 6) {
            _gameState.value = GameState.Lost(newBoard, targetWord)
            triggerHaptic(HapticType.ERROR)
            viewModelScope.launch { statisticsRepository.recordLoss() }
        } else {
            _gameState.value = GameState.Playing(newBoard)
            triggerHaptic(HapticType.MEDIUM)
        }
    }

    fun newGame() {
        _gameState.value = GameState.Loading
        _keyStates.value = emptyMap()
        currentInput.clear()
        _invalidRowIndex.value = null

        viewModelScope.launch {
            targetWord = wordRepository.getRandomWord()
            _gameState.value = GameState.Playing(BoardState.initial())
        }
    }

    private fun updateCurrentRow(board: BoardState): BoardState {
        val newRows = board.rows.toMutableList()
        val tiles = MutableList<TileState>(5) { index ->
            if (index < currentInput.length) TileState.Filled(currentInput[index])
            else TileState.Empty
        }
        newRows[board.currentRowIndex] = GuessRow(tiles)
        return board.copy(rows = newRows)
    }

    private fun updateKeyStates(guess: String, evaluation: List<TileState>) {
        val newKeyStates = _keyStates.value.toMutableMap()
        guess.forEachIndexed { index, char ->
            val key = char.toString()
            val newState = when (evaluation[index]) {
                is TileState.Correct -> KeyState.CORRECT
                is TileState.Present -> KeyState.PRESENT
                is TileState.Absent -> KeyState.ABSENT
                else -> return@forEachIndexed
            }
            val currentState = newKeyStates[key]
            if (currentState == null || newState.ordinal < currentState.ordinal) {
                newKeyStates[key] = newState
            }
        }
        _keyStates.value = newKeyStates
    }

    private fun triggerInvalidRow(rowIndex: Int) {
        triggerHaptic(HapticType.ERROR)
        viewModelScope.launch {
            _invalidRowIndex.value = rowIndex
            delay(600)
            _invalidRowIndex.value = null
        }
    }

    private enum class HapticType { LIGHT, MEDIUM, SUCCESS, ERROR }

    private fun triggerHaptic(type: HapticType) {
        if (!settings.value.isHapticEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val effect = when (type) {
                HapticType.LIGHT -> VibrationEffect.createOneShot(20, 40)
                HapticType.MEDIUM -> VibrationEffect.createOneShot(30, 80)
                HapticType.SUCCESS -> VibrationEffect.createOneShot(50, 120)
                HapticType.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 40, 30, 40, 30, 40), -1)
            }
            vibrator.vibrate(effect)
        } catch (_: Exception) { }
    }
}
