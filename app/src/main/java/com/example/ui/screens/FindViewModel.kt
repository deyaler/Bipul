package com.example.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.PersonDto
import com.example.data.model.StorageImageDto
import com.example.data.remote.DeyalerRepository
import com.example.data.remote.PersonFetchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FindUiState(
    val serverStatusText: String = "সার্ভার সংযোগ যাচাই হচ্ছে...",
    val serverOnline: Boolean? = null,
    val query: String = "",
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false,
    val results: List<PersonDto> = emptyList(),
    val searchError: String? = null,

    val isLoadingProfile: Boolean = false,
    val selectedPerson: PersonDto? = null,
    val isFamilyAccessGranted: Boolean = false,
    val profileError: String? = null,

    val pendingPrivatePersonId: String? = null,
    val accessKeyError: String? = null,
    val isUnlockingPrivate: Boolean = false,

    val isLoadingMedia: Boolean = false,
    val personDetails: String = "",
    val photos: List<StorageImageDto> = emptyList(),
    val mediaError: String? = null
)

class FindViewModel(
    private val repository: DeyalerRepository = DeyalerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FindUiState())
    val uiState: StateFlow<FindUiState> = _uiState.asStateFlow()

    init {
        checkHealth()
    }

    fun checkHealth() {
        viewModelScope.launch {
            repository.checkHealth()
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            serverOnline = res.success,
                            serverStatusText = if (res.success) "স্মৃতির দেয়াল প্রস্তুত।" else "সার্ভার অনুপলব্ধ।"
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            serverOnline = false,
                            serverStatusText = "সার্ভারের সঙ্গে সংযোগ করা যাচ্ছে না।"
                        )
                    }
                }
        }
    }

    fun updateQuery(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun search(overrideQuery: String? = null) {
        val q = (overrideQuery ?: _uiState.value.query).trim()
        _uiState.update {
            it.copy(
                query = q,
                selectedPerson = null,
                profileError = null,
                searchError = null
            )
        }
        if (q.isEmpty()) {
            _uiState.update {
                it.copy(
                    hasSearched = false,
                    results = emptyList(),
                    searchError = "নাম, পিতার নাম অথবা গ্রামের নাম লিখুন।"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true, hasSearched = true, searchError = null) }
            repository.searchPeople(q)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            results = res.results,
                            searchError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            results = emptyList(),
                            searchError = err.localizedMessage ?: "সার্চ করা যাচ্ছে না।"
                        )
                    }
                }
        }
    }

    fun openProfile(personId: String) {
        val id = personId.trim()
        if (id.isEmpty()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingProfile = true,
                    profileError = null,
                    pendingPrivatePersonId = null,
                    accessKeyError = null
                )
            }
            when (val result = repository.fetchPublicPerson(id)) {
                is PersonFetchResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoadingProfile = false,
                            selectedPerson = result.person,
                            isFamilyAccessGranted = result.familyAccess
                        )
                    }
                    loadStorageMedia(result.person)
                }

                is PersonFetchResult.PrivateAccessRequired -> {
                    _uiState.update {
                        it.copy(
                            isLoadingProfile = false,
                            pendingPrivatePersonId = result.personId,
                            accessKeyError = null
                        )
                    }
                }

                PersonFetchResult.NotFound -> {
                    _uiState.update {
                        it.copy(
                            isLoadingProfile = false,
                            profileError = "এই ID-তে কোনো প্রোফাইল পাওয়া যায়নি।"
                        )
                    }
                }

                is PersonFetchResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingProfile = false,
                            profileError = result.message
                        )
                    }
                }
            }
        }
    }

    fun submitAccessKey(key: String) {
        val id = _uiState.value.pendingPrivatePersonId ?: return
        val trimmedKey = key.trim()
        if (trimmedKey.isEmpty()) {
            _uiState.update { it.copy(accessKeyError = "Access Key লিখুন।") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUnlockingPrivate = true, accessKeyError = null) }
            repository.unlockPrivatePerson(id, trimmedKey)
                .onSuccess { person ->
                    _uiState.update {
                        it.copy(
                            isUnlockingPrivate = false,
                            pendingPrivatePersonId = null,
                            selectedPerson = person,
                            isFamilyAccessGranted = true
                        )
                    }
                    loadStorageMedia(person)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isUnlockingPrivate = false,
                            accessKeyError = err.localizedMessage ?: "Access Key সঠিক নয়।"
                        )
                    }
                }
        }
    }

    fun dismissPrivateAccessDialog() {
        _uiState.update {
            it.copy(
                pendingPrivatePersonId = null,
                accessKeyError = null,
                isUnlockingPrivate = false
            )
        }
    }

    private fun loadStorageMedia(person: PersonDto) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMedia = true,
                    personDetails = "",
                    photos = emptyList(),
                    mediaError = null
                )
            }
            val storageRes = repository.fetchPersonStorageMedia(
                personId = person.id,
                preferredStorageServer = person.storageServer
            )
            if (storageRes == null) {
                _uiState.update {
                    it.copy(
                        isLoadingMedia = false,
                        personDetails = "",
                        photos = emptyList(),
                        mediaError = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoadingMedia = false,
                        personDetails = storageRes.details.trim(),
                        photos = if (storageRes.success) storageRes.images else emptyList(),
                        mediaError = null
                    )
                }
            }
        }
    }

    fun clearSelectedProfile() {
        _uiState.update {
            it.copy(
                selectedPerson = null,
                isFamilyAccessGranted = false,
                personDetails = "",
                photos = emptyList(),
                profileError = null
            )
        }
    }

    fun dismissProfileError() {
        _uiState.update { it.copy(profileError = null) }
    }
}
