package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiConfig
import com.example.data.model.Report
import com.example.data.repository.LaporRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ReportUiState {
    object Loading : ReportUiState()
    data class Success(val reports: List<Report>) : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}

class ReportViewModel(
    private val repository: LaporRepository = LaporRepository()
) : ViewModel() {

    val reports = repository.reports

    private val _selectedFilter = MutableStateFlow("Semua")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _createState = MutableStateFlow<Boolean?>(null)
    val createState: StateFlow<Boolean?> = _createState.asStateFlow()

    init {
        fetchLaporan()
    }

    private fun fetchLaporan() {
        viewModelScope.launch {
            repository.fetchReportsRemotely()
        }
    }

    fun setFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun createReport(title: String, category: String, description: String, imageUrl: String?) {
        viewModelScope.launch {
            repository.addReport(title, category, description, imageUrl)
            _createState.value = true
        }
    }

    fun resetCreateState() {
        _createState.value = null
    }

    fun getReportById(id: Int): Report? {
        return repository.reports.value.find { it.id == id }
    }
}
