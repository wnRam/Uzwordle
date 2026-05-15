package uz.angrykitten.uzwordle.features.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import uz.angrykitten.uzwordle.data.model.GameStatistics
import uz.angrykitten.uzwordle.data.model.TimeAttackStats
import uz.angrykitten.uzwordle.data.repository.StatisticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val statisticsRepository: StatisticsRepository
) : ViewModel() {

    val statistics: StateFlow<GameStatistics> = statisticsRepository.statistics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameStatistics())

    val timeAttackStats: StateFlow<TimeAttackStats> = statisticsRepository.timeAttackStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TimeAttackStats())

    fun resetStatistics() {
        viewModelScope.launch { statisticsRepository.resetStatistics() }
    }
}
