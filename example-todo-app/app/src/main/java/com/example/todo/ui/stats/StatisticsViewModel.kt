package com.example.todo.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todo.domain.model.TaskPriority
import com.example.todo.domain.service.StatisticsService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatisticsState(
    val completionTrend: Map<Long, Float> = emptyMap(),
    val priorityDist: Map<TaskPriority, Int> = emptyMap(),
    val progress: Pair<Int, Int> = Pair(0, 0),
    val isLoading: Boolean = true
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val statisticsService: StatisticsService
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsState())
    val state: StateFlow<StatisticsState> = _state.asStateFlow()

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            combine(
                statisticsService.getCompletionRateLast7Days(),
                statisticsService.getPriorityDistribution(),
                statisticsService.getOverallProgress()
            ) { trend, dist, progress ->
                StatisticsState(
                    completionTrend = trend,
                    priorityDist = dist,
                    progress = progress,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }
}
