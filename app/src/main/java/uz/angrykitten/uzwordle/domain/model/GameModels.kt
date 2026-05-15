package uz.angrykitten.uzwordle.domain.model

/** The state of a single tile on the game board. Uses Char instead of complex letter types. */
sealed class TileState {
    abstract val char: Char?

    data object Empty : TileState() {
        override val char: Char? = null
    }
    data class Filled(override val char: Char) : TileState()
    data class Correct(override val char: Char) : TileState()
    data class Present(override val char: Char) : TileState()
    data class Absent(override val char: Char) : TileState()

    val isEvaluated: Boolean
        get() = this is Correct || this is Present || this is Absent
}

/** Represents a single row (guess attempt) on the board. Always 5 tiles. */
data class GuessRow(val tiles: List<TileState>) {
    companion object {
        fun empty(): GuessRow = GuessRow(List(5) { TileState.Empty })
    }

    val isComplete: Boolean get() = tiles.none { it is TileState.Empty }
    val isEvaluated: Boolean get() = tiles.all { it.isEvaluated }
    val isCorrect: Boolean get() = tiles.all { it is TileState.Correct }
    val currentCharCount: Int get() = tiles.count { it !is TileState.Empty }
}

/** The complete state of the game board. */
data class BoardState(
    val rows: List<GuessRow>,
    val currentRowIndex: Int,
    val maxAttempts: Int = 6
) {
    companion object {
        fun initial(maxAttempts: Int = 6): BoardState = BoardState(
            rows = List(maxAttempts) { GuessRow.empty() },
            currentRowIndex = 0,
            maxAttempts = maxAttempts
        )
    }

    val currentRow: GuessRow? get() = rows.getOrNull(currentRowIndex)
    val isComplete: Boolean get() = currentRowIndex >= maxAttempts
    val evaluatedRows: List<GuessRow> get() = rows.filter { it.isEvaluated }
}

/** Overall game lifecycle state. */
sealed class GameState {
    data object Loading : GameState()
    data class Playing(val boardState: BoardState) : GameState()
    data class Won(val boardState: BoardState, val attemptNumber: Int) : GameState()
    data class Lost(val boardState: BoardState, val answer: String) : GameState()
}

/** Game mode — only 2 modes now. */
enum class GameMode {
    REGULAR,
    TIME_ATTACK
}

/** Keyboard letter state for color feedback. */
enum class KeyState {
    DEFAULT,
    CORRECT,
    PRESENT,
    ABSENT
}

/** Time Attack game state. */
data class TimeAttackState(
    val boardState: BoardState = BoardState.initial(),
    val timeRemainingMs: Long = 60_000L,
    val score: Int = 0,
    val combo: Int = 0,
    val wordsGuessed: Int = 0,
    val bestCombo: Int = 0,
    val multiplier: Float = 1.0f,
    val isGameOver: Boolean = false,
    val lastWordTimeMs: Long = 0L
)
