package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.AdminStats
import com.example.data.model.Report
import com.example.data.repository.LaporRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AdminViewModel(
    private val repository: LaporRepository = LaporRepository()
) : ViewModel() {

    val allReports: StateFlow<List<Report>> = repository.reports

    private val _adminStats = MutableStateFlow(repository.getAdminStats())
    val adminStats: StateFlow<AdminStats> = _adminStats.asStateFlow()

    fun updateReportStatus(reportId: Int, newStatus: String, responseText: String? = null) {
        repository.updateReportStatusByAdmin(reportId, newStatus, responseText)
        refreshStats()
    }

    fun refreshStats() {
        _adminStats.value = repository.getAdminStats()
    }
}
