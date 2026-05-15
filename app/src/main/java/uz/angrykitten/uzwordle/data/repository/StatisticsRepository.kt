package uz.angrykitten.uzwordle.data.repository

import uz.angrykitten.uzwordle.data.local.PreferencesDataSource
import uz.angrykitten.uzwordle.data.model.GameStatistics
import uz.angrykitten.uzwordle.data.model.TimeAttackStats
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatisticsRepository @Inject constructor(
    private val preferencesDataSource: PreferencesDataSource
) {
    val statistics: Flow<GameStatistics> = preferencesDataSource.statisticsFlow
    val timeAttackStats: Flow<TimeAttackStats> = preferencesDataSource.timeAttackStatsFlow

    suspend fun recordWin(attempts: Int) {
        preferencesDataSource.recordGameResult(
            won = true,
            attempts = attempts,
            dateStr = LocalDate.now().toString()
        )
    }

    suspend fun recordLoss() {
        preferencesDataSource.recordGameResult(
            won = false,
            attempts = 0,
            dateStr = LocalDate.now().toString()
        )
    }

    suspend fun recordTimeAttackResult(score: Int, wordsGuessed: Int, bestCombo: Int) {
        preferencesDataSource.recordTimeAttackResult(score, wordsGuessed, bestCombo)
    }

    suspend fun resetStatistics() {
        preferencesDataSource.resetStatistics()
    }
}
