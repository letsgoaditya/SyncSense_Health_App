package com.learning.syncsense.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learning.syncsense.data.CycleTrendData
import com.learning.syncsense.repo.FirestoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject


@HiltViewModel
class CycleTrendDataViewModel @Inject constructor(
    private val repository: FirestoreRepository
) : ViewModel() {

    val data: StateFlow<List<CycleTrendData>> =
        repository.getCycleTrendsData()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )
}