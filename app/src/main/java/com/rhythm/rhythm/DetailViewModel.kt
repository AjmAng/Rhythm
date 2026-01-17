package com.rhythm.rhythm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class DetailState(
    val id: Long,
    val name: String = "",
    val beats: List<Beat> = emptyList()
)

class DetailViewModel(
    private val repo: RhythmRepository
) : ViewModel(), DetailAction {
    private val _state = MutableStateFlow(DetailState(0))
    val state = _state.asStateFlow()

    private val updatedBeats = mutableSetOf<Long>()
    private val deletedBeats = mutableSetOf<Beat>()

    fun load(rhythmId: Long? = null) {
        viewModelScope.launch {
            if (rhythmId == null) {
                repo.insert(RhythmDO(0, ""))
                    .also { _state.value = DetailState(id = it) }
            } else {
                val rhythm = repo.getRhythmWithBeats(rhythmId)?.toRhythm()!!
                _state.value = DetailState(
                    id = rhythm.id,
                    name = rhythm.name,
                    beats = rhythm.beats
                )
            }
        }
    }

    override fun updateBeatName(index: Int, name: String) {
        val cur = state.value
        if (name == cur.name)
            return

        updatedBeats.add(cur.beats[index].id)
        _state.value = cur.copy(
            beats = cur.beats.mapIndexed { i, beat ->
                if (i == index) beat.copy(name = name) else beat
            }
        )
    }

    override fun updateBeatDuration(index: Int, duration: Int) {
        val cur = state.value
        if (duration == cur.beats[index].duration)
            return

        updatedBeats.add(cur.beats[index].id)
        _state.value = cur.copy(
            beats = cur.beats.mapIndexed { i, beat ->
                if (i == index) beat.copy(duration = duration) else beat
            }
        )
    }

    override fun addBeat() {
        val cur = state.value
        viewModelScope.launch(Dispatchers.IO) {
            val id = repo.upsert(Beat(0, cur.id, "New Beat", 60))
            _state.value = cur.copy(
                beats = cur.beats + Beat(id, cur.id, "New Beat", 60)
            )
        }
    }

    override fun removeBeat(index: Int) {
        val cur = state.value

        deletedBeats.add(cur.beats[index])
        _state.value = cur.copy(
            beats = cur.beats.filterIndexed { i, _ -> i != index }
        )
    }

    override fun clearAll() {
        state.value.beats.forEach {
            deletedBeats.add(it)
        }
        _state.value = state.value.copy(
            beats = emptyList()
        )
    }

    override fun deleteRhythm() {
        val cur = state.value
        viewModelScope.launch(Dispatchers.IO) {
            repo.deleteRhythm(cur.id)
        }

    }


    private fun validate(): Boolean {
        val cur = state.value
        return cur.name.isNotBlank() && cur.beats.isNotEmpty() && cur.beats.all { it.name.isNotBlank() && it.duration > 0 }
    }

    override fun save(): Boolean {
        if (!validate()) return false

        viewModelScope.launch(Dispatchers.IO) {
            val cur = state.value
            repo.update(RhythmDO(cur.id, cur.name))
            cur.beats.forEach {
                if (it.id in updatedBeats) repo.upsert(it)
            }
            deletedBeats.forEach {
                repo.delete(it)
            }

            updatedBeats.clear()
            deletedBeats.clear()
        }
        return true
    }

    override fun updateRhythmName(name: String) {
        _state.value = state.value.copy(name = name)
    }
}


