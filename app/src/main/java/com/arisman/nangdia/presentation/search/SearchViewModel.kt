package com.arisman.nangdia.presentation.search

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.SearchRepository
import com.arisman.nangdia.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
) : ViewModel() {

    private val _state = mutableStateOf(SearchState())
    val state: State<SearchState> = _state

    private var debounceJob: Job? = null
    private var searchJob: Job? = null
    private var castFetchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _state.value = _state.value.copy(query = newQuery)
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(500L)
            if (newQuery.isNotBlank()) {
                searchMedia(newQuery, _state.value.selectedType, _state.value.selectedYear)
            } else {
                _state.value = _state.value.copy(
                    results = emptyList(),
                    castMap = emptyMap(),
                    isLoading = false,
                    error = null
                )
            }
        }
    }

    fun onTypeChange(type: MediaKind?) {
        _state.value = _state.value.copy(selectedType = type)
        if (_state.value.query.isNotBlank()) {
            searchMedia(_state.value.query, type, _state.value.selectedYear)
        }
    }

    fun onYearChange(year: String?) {
        _state.value = _state.value.copy(selectedYear = year)
        if (_state.value.query.isNotBlank()) {
            searchMedia(_state.value.query, _state.value.selectedType, year)
        }
    }

    fun toggleFilters() {
        _state.value = _state.value.copy(isFiltersVisible = !_state.value.isFiltersVisible)
    }

    private fun searchMedia(query: String, type: MediaKind? = null, year: String? = null) {
        // Cancel any in-flight search (and its cast fetches) so a slow earlier
        // response can never overwrite a newer one.
        searchJob?.cancel()
        castFetchJob?.cancel()
        searchJob = viewModelScope.launch {
            searchRepository.searchMedia(query, type, year).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val newResults = result.data ?: emptyList()
                        _state.value = _state.value.copy(
                            results = newResults,
                            isLoading = false,
                            error = null
                        )
                        fetchCastForResults(newResults)
                    }
                    is Resource.Error -> {
                        _state.value = _state.value.copy(
                            results = emptyList(),
                            castMap = emptyMap(),
                            isLoading = false,
                            error = result.message
                        )
                    }
                    is Resource.Loading -> {
                        _state.value = _state.value.copy(isLoading = true, error = null)
                    }
                }
            }
        }
    }

    private fun fetchCastForResults(medias: List<MediaSearchResult>) {
        castFetchJob?.cancel()
        castFetchJob = viewModelScope.launch {
            _state.value = _state.value.copy(castMap = emptyMap())
            // Bound parallelism so a full result page doesn't fire 20 parallel
            // TMDB credits requests and trip rate limits.
            val semaphore = Semaphore(3)
            medias.forEach { media ->
                launch {
                    semaphore.withPermit {
                        searchRepository.fetchCast(media).collect { result ->
                            if (result is Resource.Success) {
                                val castNames = result.data ?: emptyList()
                                _state.value = _state.value.copy(
                                    castMap = _state.value.castMap + (media.id.toString() to castNames)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
