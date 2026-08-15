package com.arisman.nangdia.presentation.detail

import androidx.lifecycle.SavedStateHandle
import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaEpisode
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSeason
import com.arisman.nangdia.domain.repository.DetailRepository
import com.arisman.nangdia.domain.repository.SeasonRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MediaSeasonsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `tv show auto-fetches the preferred first season skipping specials`() = runTest(testDispatcher) {
        val seasons = listOf(testSeason(0, 2), testSeason(1, 8), testSeason(2, 10))
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(Resource.Success(testDetail(MediaKind.SHOW, seasons = seasons)))
        }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()

        // Season 0 (specials) is skipped; season 1 is the first regular season.
        assertEquals(listOf(438631 to 1), seasonRepo.requests)
        assertEquals(1, viewModel.state.value.selectedSeasonNumber)
        assertEquals(2, viewModel.state.value.episodes.size)
        assertEquals("Dune", viewModel.state.value.mediaDetail?.title)
        assertFalse(viewModel.state.value.isLoading)
        assertFalse(viewModel.state.value.isEpisodesLoading)
        assertEquals(null, viewModel.state.value.error)
    }

    @Test
    fun `missing saved state args surface an error without calling repositories`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, SavedStateHandle())
        testDispatcher.scheduler.runCurrent()

        assertEquals("Required parameters missing", viewModel.state.value.error)
        assertTrue(detailRepo.requests.isEmpty())
        assertTrue(seasonRepo.requests.isEmpty())
    }

    @Test
    fun `detail load failure surfaces the error and skips the season fetch`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow { emit(Resource.Error("not found")) }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()

        assertEquals("not found", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(seasonRepo.requests.isEmpty())
        assertTrue(viewModel.state.value.episodes.isEmpty())
    }

    @Test
    fun `detail without a tmdb id skips the season fetch`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(Resource.Success(testDetail(MediaKind.SHOW).copy(tmdbId = null)))
        }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()

        assertTrue(seasonRepo.requests.isEmpty())
        assertTrue(viewModel.state.value.episodes.isEmpty())
    }

    @Test
    fun `empty season list falls back to fetching season one`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(Resource.Success(testDetail(MediaKind.SHOW, seasons = emptyList())))
        }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()

        // preferredInitialSeasonNumber falls back to 1 for an empty list.
        assertEquals(listOf(438631 to 1), seasonRepo.requests)
        assertEquals(1, viewModel.state.value.selectedSeasonNumber)
    }

    @Test
    fun `season fetch failure surfaces the error and clears the episodes flag`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(Resource.Success(testDetail(MediaKind.SHOW, seasons = listOf(testSeason(1, 8)))))
        }
        val seasonRepo = FakeSeasonRepository()
        seasonRepo.seasonFlow = flow { emit(Resource.Error("boom")) }

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()

        assertEquals("boom", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isEpisodesLoading)
        assertTrue(viewModel.state.value.episodes.isEmpty())
    }

    @Test
    fun `onSeasonChange fetches episodes for the requested season`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(
                Resource.Success(
                    testDetail(MediaKind.SHOW, seasons = listOf(testSeason(1, 8), testSeason(2, 10)))
                )
            )
        }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()
        assertEquals(listOf(438631 to 1), seasonRepo.requests)

        viewModel.onSeasonChange(2)
        testDispatcher.scheduler.runCurrent()

        assertEquals(listOf(438631 to 1, 438631 to 2), seasonRepo.requests)
        assertEquals(2, viewModel.state.value.selectedSeasonNumber)
        assertTrue(viewModel.state.value.episodes.isNotEmpty())
        assertFalse(viewModel.state.value.isEpisodesLoading)
        assertEquals(null, viewModel.state.value.error)
    }

    @Test
    fun `loading is exposed while the detail request is in flight`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(Resource.Loading<MediaDetail>())
            delay(1_000)
            emit(Resource.Success(testDetail(MediaKind.SHOW, seasons = listOf(testSeason(1, 8)))))
        }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaSeasonsViewModel(detailRepo, seasonRepo, savedState())
        testDispatcher.scheduler.runCurrent()

        assertTrue(viewModel.state.value.isLoading)
        assertEquals(null, viewModel.state.value.mediaDetail)

        testDispatcher.scheduler.advanceTimeBy(1_000)
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals("Dune", viewModel.state.value.mediaDetail?.title)
        assertEquals(listOf(438631 to 1), seasonRepo.requests)
    }

    private fun savedState(): SavedStateHandle = SavedStateHandle(
        mapOf(
            "mediaId" to "tt1160419",
            "mediaType" to "show",
            "provider" to "imdb"
        )
    )

    private class FakeDetailRepository : DetailRepository {
        var detailFlow: Flow<Resource<MediaDetail>> =
            flow { emit(Resource.Success(testDetail())) }
        val requests = mutableListOf<MediaIdentity>()

        override fun getMediaDetail(identity: MediaIdentity): Flow<Resource<MediaDetail>> {
            requests += identity
            return detailFlow
        }
    }

    private class FakeSeasonRepository : SeasonRepository {
        val requests = mutableListOf<Pair<Int, Int>>()
        var seasonFlow: Flow<Resource<MediaSeason>>? = null
        var episodesPerSeason: Int = 2

        override fun getTvSeasonDetail(tvId: Int, seasonNumber: Int): Flow<Resource<MediaSeason>> {
            requests += tvId to seasonNumber
            return seasonFlow ?: flow {
                val season = testSeason(seasonNumber, episodesPerSeason)
                emit(
                    Resource.Success(
                        season.copy(episodes = List(episodesPerSeason) { testEpisode(it + 1, seasonNumber) })
                    )
                )
            }
        }
    }
}

private fun testDetail(
    mediaType: MediaKind = MediaKind.SHOW,
    seasons: List<MediaSeason> = emptyList()
): MediaDetail = MediaDetail(
    title = "Dune",
    year = 2021,
    mediaType = mediaType,
    imdbId = "tt1160419",
    tmdbId = 438631,
    score = 85,
    released = "2021-10-22",
    releasedDigital = "2022-01-04",
    poster = null,
    seasons = seasons
)

private fun testSeason(seasonNumber: Int, episodeCount: Int): MediaSeason = MediaSeason(
    id = seasonNumber,
    name = "Season $seasonNumber",
    overview = null,
    seasonNumber = seasonNumber,
    airDate = null,
    posterPath = null,
    episodeCount = episodeCount
)

private fun testEpisode(number: Int, seasonNumber: Int): MediaEpisode = MediaEpisode(
    id = number,
    name = "Episode $number",
    overview = null,
    airDate = null,
    episodeNumber = number,
    seasonNumber = seasonNumber,
    stillPath = null,
    voteAverage = null,
    runtime = null
)
