package com.learning.syncsense.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learning.syncsense.data.SymptomData
import com.learning.syncsense.repo.FirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SymptomDataViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {
    private val _state = MutableStateFlow<List<SymptomData>>(emptyList())
    val state: StateFlow<List<SymptomData>> = _state
    init {
        viewModelScope.launch {
            repository.getSymptomsData().collect {
                _state.value = it
            }
        }
    }
}