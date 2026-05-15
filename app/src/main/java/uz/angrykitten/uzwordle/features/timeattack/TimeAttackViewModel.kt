package uz.angrykitten.uzwordle.features.timeattack

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import uz.angrykitten.uzwordle.core.NormalizationUtils
import uz.angrykitten.uzwordle.data.model.TimeAttackStats
import uz.angrykitten.uzwordle.data.model.UserSettings
import uz.angrykitten.uzwordle.data.repository.SettingsRepository
import uz.angrykitten.uzwordle.data.repository.StatisticsRepository
import uz.angrykitten.uzwordle.data.repository.WordRepository
import uz.angrykitten.uzwordle.domain.WordEvaluator
import uz.angrykitten.uzwordle.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimeAttackViewModel @Inject constructor(
    private val wordRepository: WordRepository,
    private val wordEvaluator: WordEvaluator,
    private val statisticsRepository: StatisticsRepository,
    private val settingsRepository: SettingsRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    companion object {
        const val GAME_DURATION_MS = 60_000L
        const val BASE_POINTS = 100
        const val FAST_SOLVE_THRESHOLD_MS = 8_000L
        const val FAST_SOLVE_BONUS = 50
        const val COMBO_MULTIPLIER_INCREMENT = 0.25f
        const val TIMER_TICK_MS = 50L
    }

    private val _state = MutableStateFlow(TimeAttackState())
    val state: StateFlow<TimeAttackState> = _state.asStateFlow()

    private val _keyStates = MutableStateFlow<Map<String, KeyState>>(emptyMap())
    val keyStates: StateFlow<Map<String, KeyState>> = _keyStates.asStateFlow()

    private val _invalidRowIndex = MutableStateFlow<Int?>(null)
    val invalidRowIndex: StateFlow<Int?> = _invalidRowIndex.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // Fires when a word is solved for animation triggers
    private val _wordSolvedEvent = MutableSharedFlow<Int>()
    val wordSolvedEvent: SharedFlow<Int> = _wordSolvedEvent.asSharedFlow()

    val settings: StateFlow<UserSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val timeAttackStats: StateFlow<TimeAttackStats> = statisticsRepository.timeAttackStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TimeAttackStats())

    private var targetWord: String = ""
    private val currentInput = StringBuilder()
    private var timerJob: Job? = null
    private var wordStartTimeMs: Long = 0L
    private var gameStarted = false

    init {
        initializeGame()
    }

    private fun initializeGame() {
        viewModelScope.launch {
            wordRepository.initialize()
            targetWord = wordRepository.getRandomWord()
            _state.value = TimeAttackState(
                boardState = BoardState.initial(),
                timeRemainingMs = GAME_DURATION_MS
            )
            _keyStates.value = emptyMap()
            currentInput.clear()
            gameStarted = false
        }
    }

    private fun startTimer() {
        if (gameStarted) return
        gameStarted = true
        wordStartTimeMs = System.currentTimeMillis()

        timerJob = viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            while (true) {
                delay(TIMER_TICK_MS)
                val elapsed = System.currentTimeMillis() - startTime
                val remaining = (GAME_DURATION_MS - elapsed).coerceAtLeast(0)
                _state.update { it.copy(timeRemainingMs = remaining) }

                if (remaining <= 0) {
                    endGame()
                    break
                }
            }
        }
    }

    fun onKeyPress(keyValue: String) {
        val currentState = _state.value
        if (currentState.isGameOver) return

        // Start timer on first key press
        if (!gameStarted) startTimer()

        val normalized = NormalizationUtils.normalize(keyValue)
        for (char in normalized) {
            if (currentInput.length >= 5) break
            currentInput.append(char)
        }
        _state.update { it.copy(boardState = updateCurrentRow(it.boardState)) }
        triggerHaptic(HapticType.LIGHT)
    }

    fun onBackspace() {
        val currentState = _state.value
        if (currentState.isGameOver) return
        if (currentInput.isEmpty()) return

        currentInput.deleteCharAt(currentInput.lastIndex)
        _state.update { it.copy(boardState = updateCurrentRow(it.boardState)) }
    }

    fun onEnter() {
        val currentState = _state.value
        if (currentState.isGameOver) return

        val board = currentState.boardState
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

        if (isWin) {
            // Calculate score
            val solveTimeMs = System.currentTimeMillis() - wordStartTimeMs
            val newCombo = currentState.combo + 1
            val bestCombo = maxOf(currentState.bestCombo, newCombo)
            val multiplier = 1.0f + (newCombo - 1) * COMBO_MULTIPLIER_INCREMENT
            val fastBonus = if (solveTimeMs < FAST_SOLVE_THRESHOLD_MS) FAST_SOLVE_BONUS else 0
            val pointsEarned = ((BASE_POINTS + fastBonus) * multiplier).toInt()
            val newScore = currentState.score + pointsEarned
            val newWordsGuessed = currentState.wordsGuessed + 1

            triggerHaptic(HapticType.SUCCESS)
            viewModelScope.launch { _wordSolvedEvent.emit(pointsEarned) }

            // Load next word immediately
            targetWord = wordRepository.getRandomWord()
            wordStartTimeMs = System.currentTimeMillis()

            _state.update {
                it.copy(
                    boardState = BoardState.initial(),
                    score = newScore,
                    combo = newCombo,
                    wordsGuessed = newWordsGuessed,
                    bestCombo = bestCombo,
                    multiplier = multiplier,
                    lastWordTimeMs = solveTimeMs
                )
            }
            _keyStates.value = emptyMap()
            currentInput.clear()
        } else if (nextRowIndex >= 6) {
            // Failed this word — reset combo, load new word
            triggerHaptic(HapticType.ERROR)
            targetWord = wordRepository.getRandomWord()
            wordStartTimeMs = System.currentTimeMillis()

            _state.update {
                it.copy(
                    boardState = BoardState.initial(),
                    combo = 0,
                    multiplier = 1.0f
                )
            }
            _keyStates.value = emptyMap()
            currentInput.clear()
            viewModelScope.launch { _toastMessage.emit("Keyingi so'z!") }
        } else {
            val newBoard = board.copy(rows = newRows, currentRowIndex = nextRowIndex)
            _state.update { it.copy(boardState = newBoard) }
            currentInput.clear()
            triggerHaptic(HapticType.MEDIUM)
        }
    }

    private fun endGame() {
        val finalState = _state.value
        _state.update { it.copy(isGameOver = true) }
        timerJob?.cancel()

        viewModelScope.launch {
            statisticsRepository.recordTimeAttackResult(
                score = finalState.score,
                wordsGuessed = finalState.wordsGuessed,
                bestCombo = finalState.bestCombo
            )
        }
    }

    fun newGame() {
        timerJob?.cancel()
        gameStarted = false
        currentInput.clear()
        _keyStates.value = emptyMap()
        _invalidRowIndex.value = null

        viewModelScope.launch {
            targetWord = wordRepository.getRandomWord()
            _state.value = TimeAttackState(
                boardState = BoardState.initial(),
                timeRemainingMs = GAME_DURATION_MS
            )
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

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
