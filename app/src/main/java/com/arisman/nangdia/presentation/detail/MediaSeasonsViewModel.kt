package com.arisman.nangdia.presentation.detail

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaEpisode
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.repository.DetailRepository
import com.arisman.nangdia.domain.repository.SeasonRepository
import com.arisman.nangdia.util.AppLogger
import com.arisman.nangdia.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

private const val TAG = "MediaSeasonsVM"

data class MediaSeasonsState(
    val mediaDetail: MediaDetail? = null,
    val episodes: List<MediaEpisode> = emptyList(),
    val selectedSeasonNumber: Int = 1,
    val isLoading: Boolean = false,
    val isEpisodesLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MediaSeasonsViewModel @Inject constructor(
    private val detailRepository: DetailRepository,
    private val seasonRepository: SeasonRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = mutableStateOf(MediaSeasonsState())
    val state: State<MediaSeasonsState> = _state

    private var currentIdentity: MediaIdentity? = null

    init {
        val mediaId = savedStateHandle.get<String>("mediaId")
        val mediaType = savedStateHandle.get<String>("mediaType")
        val provider = savedStateHandle.get<String>("provider")
        currentIdentity = if (mediaId != null && mediaType != null && provider != null) {
            MediaIdentity.fromRouteArgs(mediaId, mediaType, provider)
        } else {
            null
        }

        AppLogger.d("Init called with mediaId: $mediaId, mediaType: $mediaType, provider: $provider", TAG)

        val identity = currentIdentity

        if (identity != null) {
            getMediaDetail(identity)
        } else {
            AppLogger.e("Required parameters missing from SavedStateHandle", TAG)
            _state.value = _state.value.copy(error = "Required parameters missing")
        }
    }

    private fun getMediaDetail(identity: MediaIdentity) {
        AppLogger.d("getMediaDetail called for ${identity.id} (${identity.kind.wire}) using ${identity.provider.value}", TAG)
        detailRepository.getMediaDetail(identity).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    val detail = result.data
                    AppLogger.d("getMediaDetail SUCCESS. Title: ${detail?.title}, TMDB ID: ${detail?.tmdbId}", TAG)
                    _state.value = _state.value.copy(
                        mediaDetail = detail,
                        isLoading = false
                    )
                    
                    val tmdbId = detail?.tmdbId
                    if (tmdbId != null) {
                        val firstSeasonNumber = preferredInitialSeasonNumber(detail?.seasons.orEmpty())
                        if (firstSeasonNumber != null) {
                            AppLogger.d("Fetching episodes for TMDB ID: $tmdbId, Season: $firstSeasonNumber", TAG)
                            getTvSeasonDetail(tmdbId, firstSeasonNumber)
                        } else {
                            AppLogger.w("No valid initial season number recorded. Season fetch aborted.", TAG)
                            _state.value = _state.value.copy(
                                isLoading = false,
                                isEpisodesLoading = false,
                                error = "Data musim belum tersedia untuk tayangan ini."
                            )
                        }
                    } else {
                        AppLogger.w("TMDB ID is NULL. Cannot fetch episodes.", TAG)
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

    fun getTvSeasonDetail(tvId: Int, seasonNumber: Int) {
        seasonRepository.getTvSeasonDetail(tvId, seasonNumber).onEach { result ->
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
