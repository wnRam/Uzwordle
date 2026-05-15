package uz.angrykitten.uzwordle.data.model

data class GameStatistics(
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val guessDistribution: Map<Int, Int> = (1..6).associateWith { 0 },
    val lastPlayedDate: String = ""
) {
    val winPercentage: Int
        get() = if (gamesPlayed > 0) (gamesWon * 100) / gamesPlayed else 0

    val averageGuesses: Float
        get() {
            if (gamesWon == 0) return 0f
            val total = guessDistribution.entries.sumOf { it.key * it.value }
            return total.toFloat() / gamesWon
        }
}

data class TimeAttackStats(
    val highScore: Int = 0,
    val bestStreak: Int = 0,
    val bestCombo: Int = 0,
    val gamesPlayed: Int = 0,
    val totalWordsGuessed: Int = 0
)

data class UserSettings(
    val isDarkMode: Boolean = false,
    val isHardMode: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val isHapticEnabled: Boolean = true,
    val isHighContrast: Boolean = false
)
