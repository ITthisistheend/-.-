package com.example.mp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mp.data.Equipment
import com.example.mp.data.EquipmentDatabase
import kotlinx.coroutines.flow.*

class EquipmentViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = EquipmentDatabase.getDatabase(application).equipmentDao()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val searchResults: StateFlow<List<Equipment>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) dao.getAll()
            else dao.search(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}