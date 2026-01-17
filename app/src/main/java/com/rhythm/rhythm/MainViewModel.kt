package com.rhythm.rhythm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val store: ActiveIdStore): ViewModel() {
    private val _currentId: MutableStateFlow<Long?> = MutableStateFlow(null)
    val currentId = _currentId.asStateFlow()

    init {
        viewModelScope.launch {
            _currentId.value = store.readSelectedId() ?: 1
        }
    }

    fun setCurrentId(id: Long){
        _currentId.value = id
        viewModelScope.launch {
            store.saveSelectedId( id)
        }
    }
}