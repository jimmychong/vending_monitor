package com.pickleball.analyzer.data.repository

import com.pickleball.analyzer.tracking.TrackedBallState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class LiveTrackingState(
    val trackedBall: TrackedBallState? = null,
    val inferenceFps: Float = 0f,
    val inferenceLatencyMs: Long = 0L,
    val usesRealModel: Boolean = false,
    val estimatedSpeedKmh: Float? = null,
)

@Singleton
class LiveTrackingRepository @Inject constructor() {
    private val _debugMode = MutableStateFlow(false)
    val debugMode: StateFlow<Boolean> = _debugMode.asStateFlow()

    private val _liveState = MutableStateFlow(LiveTrackingState())
    val liveState: StateFlow<LiveTrackingState> = _liveState.asStateFlow()

    fun setDebugMode(enabled: Boolean) {
        _debugMode.value = enabled
    }

    fun updateLiveState(state: LiveTrackingState) {
        _liveState.value = state
    }

    fun clear() {
        _liveState.value = LiveTrackingState()
    }
}
