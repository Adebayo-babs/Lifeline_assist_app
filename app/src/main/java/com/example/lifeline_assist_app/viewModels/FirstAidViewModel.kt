package com.example.lifeline_assist_app.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeline_assist_app.FirstAidGuideEntity
import com.example.lifeline_assist_app.LifelineApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FirstAidViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as LifelineApp).container.firstAidRepository

    val categories: StateFlow<List<String>> = repo.getCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val guides: StateFlow<List<FirstAidGuideEntity>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) repo.getAllGuides()
            else repo.searchGuides(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedGuide = MutableStateFlow<FirstAidGuideEntity?>(null)
    val selectedGuide: StateFlow<FirstAidGuideEntity?> = _selectedGuide

    fun setSearchQuery(q: String) { _searchQuery.value = q }

    fun loadGuide(id: Int) {
        viewModelScope.launch { _selectedGuide.value = repo.getGuideById(id) }
    }

    fun getByCategory(category: String): Flow<List<FirstAidGuideEntity>> =
        repo.getGuidesByCategory(category)
}
