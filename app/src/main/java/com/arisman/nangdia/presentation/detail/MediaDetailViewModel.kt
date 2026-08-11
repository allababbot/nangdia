package com.arisman.nangdia.presentation.detail

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.WatchlistMedia
import com.arisman.nangdia.domain.repository.WatchlistRepository
import com.arisman.nangdia.domain.use_case.GetMediaDetailUseCase
import com.arisman.nangdia.domain.use_case.GetTvSeasonDetailUseCase
import com.arisman.nangdia.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MediaDetailViewModel @Inject constructor(
    private val getMediaDetailUseCase: GetMediaDetailUseCase,
    private val getTvSeasonDetailUseCase: GetTvSeasonDetailUseCase,
    private val watchlistRepository: WatchlistRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = mutableStateOf(MediaDetailState())
    val state: State<MediaDetailState> = _state

    private val _isBookmarked = mutableStateOf(false)
    val isBookmarked: State<Boolean> = _isBookmarked

    private var currentIdentity: MediaIdentity? = null

    init {
        val mediaId = savedStateHandle.get<String>("mediaId")
        val mediaType = savedStateHandle.get<String>("mediaType") ?: "movie"
        val provider = savedStateHandle.get<String>("provider") ?: "imdb"
        currentIdentity = mediaId?.let { MediaIdentity.fromRouteArgs(it, mediaType, provider) }

        currentIdentity?.let { identity ->
            _state.value = _state.value.copy(
                mediaId = identity.id,
                provider = identity.provider.value
            )
            getMediaDetail(identity)
            checkIfBookmarked(identity)
        }
    }

    private fun checkIfBookmarked(identity: MediaIdentity) {
        val id = identity.watchlistId()
        viewModelScope.launch {
            _isBookmarked.value = watchlistRepository.getWatchlistById(id) != null
        }
    }

    fun toggleWatchlist() {
        val identity = currentIdentity ?: return
        viewModelScope.launch {
            val id = identity.watchlistId()
            if (_isBookmarked.value) {
                watchlistRepository.removeFromWatchlist(id)
                _isBookmarked.value = false
            } else {
                state.value.mediaDetail?.let { detail ->
                    watchlistRepository.addToWatchlist(
                        WatchlistMedia(
                            id = id,
                            mediaId = identity.id,
                            title = detail.title,
                            poster = detail.poster,
                            mediaType = detail.mediaType,
                            provider = identity.provider,
                            year = detail.year,
                            score = detail.score,
                            released = detail.released,
                            releasedDigital = detail.releasedDigital
                        )
                    )
                    _isBookmarked.value = true
                }
            }
        }
    }

    private fun getMediaDetail(identity: MediaIdentity) {
        getMediaDetailUseCase(identity).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        mediaDetail = result.data,
                        isLoading = false
                    )
                    
                    // If it's a TV show, fetch the first season details
                    if (result.data?.mediaType == MediaKind.SHOW) {
                        val tmdbId = result.data?.tmdbId
                        if (tmdbId != null) {
                            val firstSeasonNumber = preferredInitialSeasonNumber(result.data?.seasons.orEmpty())
                            if (firstSeasonNumber != null) {
                                getTvSeasonDetail(tmdbId, firstSeasonNumber)
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = result.message ?: "An unexpected error occurred"
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun getTvSeasonDetail(tvId: Int, seasonNumber: Int) {
        getTvSeasonDetailUseCase(tvId, seasonNumber).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        episodes = result.data?.episodes ?: emptyList(),
                        selectedSeasonNumber = seasonNumber,
                        isEpisodesLoading = false,
                        error = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isEpisodesLoading = false,
                        error = result.message ?: "Failed to load episodes"
                    )
                }
                is Resource.Loading -> {
                    _state.value = _state.value.copy(
                        isEpisodesLoading = true,
                        selectedSeasonNumber = seasonNumber,
                        error = null
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onSeasonChange(seasonNumber: Int) {
        val tmdbId = _state.value.mediaDetail?.tmdbId
        if (tmdbId != null) {
            getTvSeasonDetail(tmdbId, seasonNumber)
        }
    }
}

