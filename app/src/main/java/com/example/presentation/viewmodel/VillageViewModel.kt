package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.*
import com.example.data.repository.LaporRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VillageViewModel(
    private val repository: LaporRepository = LaporRepository()
) : ViewModel() {

    val newsList = repository.newsList
    val marketProducts = repository.marketProducts
    val proposals = repository.proposals
    val documents = repository.documents
    val poll = repository.poll

    private val _mapFacilities = MutableStateFlow(LaporRepository.getMapFacilities())
    val mapFacilities: StateFlow<List<MapFacility>> = _mapFacilities.asStateFlow()

    private val _emergencyTriggered = MutableStateFlow(false)
    val emergencyTriggered: StateFlow<Boolean> = _emergencyTriggered.asStateFlow()

    fun addProposal(title: String, description: String, author: String) {
        repository.addProposal(title, description, author)
    }

    fun toggleProposalUpvote(id: Int) {
        repository.toggleUpvoteProposal(id)
    }

    fun votePoll(optionId: Int) {
        repository.votePollOption(optionId)
    }

    fun submitDocument(docId: Int) {
        repository.submitDocumentRequest(docId)
    }

    fun triggerPanicButton() {
        _emergencyTriggered.value = true
    }

    fun resetPanicButton() {
        _emergencyTriggered.value = false
    }
}
