package com.example.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.HomepageResponse
import com.example.data.remote.DeyalerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val data: HomepageResponse) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val repository: DeyalerRepository = DeyalerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            repository.fetchHomepage()
                .onSuccess { response ->
                    _uiState.value = HomeUiState.Success(response)
                }
                .onFailure { err ->
                    _uiState.value = HomeUiState.Error(
                        err.localizedMessage ?: "সার্ভারের সঙ্গে সংযোগ করা যাচ্ছে না।"
                    )
                }
        }
    }
}
