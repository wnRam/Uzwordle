package uz.angrykitten.uzwordle.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import uz.angrykitten.uzwordle.data.model.GameStatistics
import uz.angrykitten.uzwordle.data.model.TimeAttackStats
import uz.angrykitten.uzwordle.data.model.UserSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore("settings")
private val Context.statsDataStore: DataStore<Preferences> by preferencesDataStore("statistics")

@Singleton
class PreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Settings keys
    private object SettingsKeys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HARD_MODE = booleanPreferencesKey("hard_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
    }

    // Statistics keys
    private object StatsKeys {
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val GAMES_WON = intPreferencesKey("games_won")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val MAX_STREAK = intPreferencesKey("max_streak")
        val LAST_PLAYED_DATE = stringPreferencesKey("last_played_date")
        fun guessDistKey(attempt: Int) = intPreferencesKey("guess_dist_$attempt")

        // Time Attack keys
        val TA_HIGH_SCORE = intPreferencesKey("ta_high_score")
        val TA_BEST_STREAK = intPreferencesKey("ta_best_streak")
        val TA_BEST_COMBO = intPreferencesKey("ta_best_combo")
        val TA_GAMES_PLAYED = intPreferencesKey("ta_games_played")
        val TA_TOTAL_WORDS = intPreferencesKey("ta_total_words")
    }

    // --- Settings ---

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            UserSettings(
                isDarkMode = prefs[SettingsKeys.DARK_MODE] ?: false,
                isHardMode = prefs[SettingsKeys.HARD_MODE] ?: false,
                isSoundEnabled = prefs[SettingsKeys.SOUND_ENABLED] ?: true,
                isHapticEnabled = prefs[SettingsKeys.HAPTIC_ENABLED] ?: true,
                isHighContrast = prefs[SettingsKeys.HIGH_CONTRAST] ?: false
            )
        }

    suspend fun updateDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[SettingsKeys.DARK_MODE] = enabled }
    }

    suspend fun updateHardMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[SettingsKeys.HARD_MODE] = enabled }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[SettingsKeys.SOUND_ENABLED] = enabled }
    }

    suspend fun updateHapticEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[SettingsKeys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun updateHighContrast(enabled: Boolean) {
        context.settingsDataStore.edit { it[SettingsKeys.HIGH_CONTRAST] = enabled }
    }

    // --- Regular Game Statistics ---

    val statisticsFlow: Flow<GameStatistics> = context.statsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            GameStatistics(
                gamesPlayed = prefs[StatsKeys.GAMES_PLAYED] ?: 0,
                gamesWon = prefs[StatsKeys.GAMES_WON] ?: 0,
                currentStreak = prefs[StatsKeys.CURRENT_STREAK] ?: 0,
                maxStreak = prefs[StatsKeys.MAX_STREAK] ?: 0,
                guessDistribution = (1..6).associateWith { attempt ->
                    prefs[StatsKeys.guessDistKey(attempt)] ?: 0
                },
                lastPlayedDate = prefs[StatsKeys.LAST_PLAYED_DATE] ?: ""
            )
        }

    suspend fun recordGameResult(won: Boolean, attempts: Int, dateStr: String) {
        context.statsDataStore.edit { prefs ->
            val gamesPlayed = (prefs[StatsKeys.GAMES_PLAYED] ?: 0) + 1
            prefs[StatsKeys.GAMES_PLAYED] = gamesPlayed

            if (won) {
                val gamesWon = (prefs[StatsKeys.GAMES_WON] ?: 0) + 1
                prefs[StatsKeys.GAMES_WON] = gamesWon

                val currentStreak = (prefs[StatsKeys.CURRENT_STREAK] ?: 0) + 1
                prefs[StatsKeys.CURRENT_STREAK] = currentStreak

                val maxStreak = prefs[StatsKeys.MAX_STREAK] ?: 0
                if (currentStreak > maxStreak) {
                    prefs[StatsKeys.MAX_STREAK] = currentStreak
                }

                val key = StatsKeys.guessDistKey(attempts)
                prefs[key] = (prefs[key] ?: 0) + 1
            } else {
                prefs[StatsKeys.CURRENT_STREAK] = 0
            }

            prefs[StatsKeys.LAST_PLAYED_DATE] = dateStr
        }
    }

    suspend fun resetStatistics() {
        context.statsDataStore.edit { it.clear() }
    }

    // --- Time Attack Statistics ---

    val timeAttackStatsFlow: Flow<TimeAttackStats> = context.statsDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            TimeAttackStats(
                highScore = prefs[StatsKeys.TA_HIGH_SCORE] ?: 0,
                bestStreak = prefs[StatsKeys.TA_BEST_STREAK] ?: 0,
                bestCombo = prefs[StatsKeys.TA_BEST_COMBO] ?: 0,
                gamesPlayed = prefs[StatsKeys.TA_GAMES_PLAYED] ?: 0,
                totalWordsGuessed = prefs[StatsKeys.TA_TOTAL_WORDS] ?: 0
            )
        }

    suspend fun recordTimeAttackResult(score: Int, wordsGuessed: Int, bestCombo: Int) {
        context.statsDataStore.edit { prefs ->
            val prevHigh = prefs[StatsKeys.TA_HIGH_SCORE] ?: 0
            if (score > prevHigh) prefs[StatsKeys.TA_HIGH_SCORE] = score

            val prevBestStreak = prefs[StatsKeys.TA_BEST_STREAK] ?: 0
            if (wordsGuessed > prevBestStreak) prefs[StatsKeys.TA_BEST_STREAK] = wordsGuessed

            val prevBestCombo = prefs[StatsKeys.TA_BEST_COMBO] ?: 0
            if (bestCombo > prevBestCombo) prefs[StatsKeys.TA_BEST_COMBO] = bestCombo

            prefs[StatsKeys.TA_GAMES_PLAYED] = (prefs[StatsKeys.TA_GAMES_PLAYED] ?: 0) + 1
            prefs[StatsKeys.TA_TOTAL_WORDS] = (prefs[StatsKeys.TA_TOTAL_WORDS] ?: 0) + wordsGuessed
        }
    }
}
