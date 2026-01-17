package com.rhythm.rhythm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class RhythmWithTotalDuration(
    val id: Long,
    val name: String,
    val totalDuration: Int
)


data class ListState(
    val rhythms: List<RhythmWithTotalDuration> = emptyList(),
    val selectedRhythmId: Long? = null
)

class ListViewModel(
    private val repo: RhythmRepository,
    private val selectedRhythmId: Long? = null
) : ViewModel(), ListAction {


    private val _state = MutableStateFlow(ListState(selectedRhythmId = selectedRhythmId))
    val state = _state.asStateFlow()

    fun loadRhythms() {
        viewModelScope.launch(Dispatchers.IO) {
            val rhythms = repo.getAllRhythms()
            val rhythmsWithDuration = rhythms.map { rhythmDO ->
                val beats = repo.getBeatsByRhythmId(rhythmDO.id)
                val totalDuration = beats.sumOf { it.duration }
                RhythmWithTotalDuration(rhythmDO.id, rhythmDO.name, totalDuration)
            }
            _state.value = _state.value.copy(rhythms = rhythmsWithDuration)
        }
    }

    fun selectRhythm(it: Long) {
        _state.value = _state.value.copy(selectedRhythmId = it)
    }


    override fun copyRhythm(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.copyRhythm(id)
            loadRhythms()
        }
    }

    override fun deleteRhythm(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteRhythm(id)
            loadRhythms()
        }
    }
}