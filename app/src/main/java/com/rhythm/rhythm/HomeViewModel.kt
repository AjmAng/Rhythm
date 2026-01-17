package com.rhythm.rhythm


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val rhythm: Rhythm,
    val tick: Int,
    val currentBeatIndex: Int,
    val isRunning: Boolean
)

private val PRE_BEAT = Beat(0, 0, "准备", 3)

class HomeViewModel(
    private val repo: RhythmRepository
) : ViewModel(), HomeAction {
    private val _state = MutableStateFlow(
        HomeState(
            rhythm = Rhythm(
                0,
                "HIT",
                listOf(
                    Beat(0, 1, "高强度", 5),
                    Beat(1, 1, "休息", 10)
                )
            ),
            tick = 0,
            currentBeatIndex = 0,
            isRunning = false
        )
    )
    val state = _state.asStateFlow()


    fun load(showingId: Long? = null) {
        viewModelScope.launch{
            val rhythm = repo.getRhythmWithBeats(showingId ?: 1)?.toRhythm()
            rhythm?.let { r -> _state.update { it.copy(rhythm = r.copy(beats = listOf(PRE_BEAT) + r.beats)) } }
        }
    }

    override fun start() {
        _state.value = state.value.copy(isRunning = true)
        viewModelScope.launch {
            while (state.value.isRunning) {
                delay(1000)
                if(!state.value.isRunning)
                    break
                if (state.value.tick + 1 >= state.value.rhythm.beats[state.value.currentBeatIndex].duration) {
                    val nextIndex = state.value.currentBeatIndex + 1

                    if (nextIndex >= state.value.rhythm.beats.size) {
                        reset()
                        break
                    }
                    _state.value = state.value.copy(
                        currentBeatIndex = state.value.currentBeatIndex + 1,
                        tick = 0
                    )

                } else {
                    _state.value = state.value.copy(tick = state.value.tick + 1)

                }
            }
        }
    }

    override fun skip() {
        if (state.value.currentBeatIndex < state.value.rhythm.beats.size - 1) {
            _state.value = state.value.copy(
                currentBeatIndex = state.value.currentBeatIndex + 1,
                tick = 0
            )
        }
    }

    override fun pause() {
        _state.value = state.value.copy(isRunning = false)
    }


    override fun reset() {
        _state.value = state.value.copy(isRunning = false, currentBeatIndex = 0, tick = 0)
    }
}