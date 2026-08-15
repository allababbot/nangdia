package com.arisman.nangdia.presentation.detail

import androidx.lifecycle.SavedStateHandle
import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaEpisode
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaProvider
import com.arisman.nangdia.domain.model.MediaSeason
import com.arisman.nangdia.domain.model.WatchlistMedia
import com.arisman.nangdia.domain.repository.DetailRepository
import com.arisman.nangdia.domain.repository.SeasonRepository
import com.arisman.nangdia.domain.repository.WatchlistRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class MediaDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `detail is loaded from the saved state identity`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow { emit(Resource.Success(testDetail())) }

        val viewModel = MediaDetailViewModel(
            detailRepo, FakeSeasonRepository(), FakeWatchlistRepository(), savedState()
        )
        testDispatcher.scheduler.runCurrent()

        assertEquals("tt1160419", viewModel.state.value.mediaId)
        assertEquals("imdb", viewModel.state.value.provider)
        assertEquals("Dune", viewModel.state.value.mediaDetail?.title)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.episodes.isEmpty())
    }

    @Test
    fun `tv show auto-fetches the preferred first season`() = runTest(testDispatcher) {
        val seasons = listOf(testSeason(0, 2), testSeason(1, 8), testSeason(2, 10))
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow {
            emit(Resource.Success(testDetail(mediaType = MediaKind.SHOW, seasons = seasons)))
        }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaDetailViewModel(
            detailRepo, seasonRepo, FakeWatchlistRepository(), savedState()
        )
        testDispatcher.scheduler.runCurrent()

        // Season 0 is specials and is skipped; season 1 is the first regular season.
        assertEquals(listOf(438631 to 1), seasonRepo.requests)
        assertEquals(1, viewModel.state.value.selectedSeasonNumber)
        assertEquals(2, viewModel.state.value.episodes.size)
        assertFalse(viewModel.state.value.isEpisodesLoading)
    }

    @Test
    fun `movie does not auto-fetch seasons`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow { emit(Resource.Success(testDetail())) }
        val seasonRepo = FakeSeasonRepository()

        val viewModel = MediaDetailViewModel(
            detailRepo, seasonRepo, FakeWatchlistRepository(), savedState()
        )
        testDispatcher.scheduler.runCurrent()

        assertTrue(seasonRepo.requests.isEmpty())
        assertTrue(viewModel.state.value.episodes.isEmpty())
    }

    @Test
    fun `detail load failure surfaces the error`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow { emit(Resource.Error("not found")) }

        val viewModel = MediaDetailViewModel(
            detailRepo, FakeSeasonRepository(), FakeWatchlistRepository(), savedState()
        )
        testDispatcher.scheduler.runCurrent()

        assertEquals("not found", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `bookmark state is read from the repository`() = runTest(testDispatcher) {
        val watchlistRepo = FakeWatchlistRepository()
        watchlistRepo.stored = testWatchlistMedia("imdb_tt1160419")

        val viewModel = MediaDetailViewModel(
            FakeDetailRepository(), FakeSeasonRepository(), watchlistRepo, savedState()
        )
        testDispatcher.scheduler.runCurrent()

        assertTrue(viewModel.isBookmarked.value)
    }

    @Test
    fun `toggle adds to the watchlist when not bookmarked`() = runTest(testDispatcher) {
        val detailRepo = FakeDetailRepository()
        detailRepo.detailFlow = flow { emit(Resource.Success(testDetail())) }
        val watchlistRepo = FakeWatchlistRepository()

        val viewModel = MediaDetailViewModel(
            detailRepo, FakeSeasonRepository(), watchlistRepo, savedState()
        )
        testDispatcher.scheduler.runCurrent()
        assertFalse(viewModel.isBookmarked.value)

        viewModel.toggleWatchlist()
        testDispatcher.scheduler.runCurrent()

        assertTrue(viewModel.isBookmarked.value)
        assertTrue(watchlistRepo.removedIds.isEmpty())
        val added = watchlistRepo.added.single()
        assertEquals("imdb_tt1160419", added.id)
        assertEquals("tt1160419", added.mediaId)
        assertEquals("Dune", added.title)
        assertEquals(MediaKind.MOVIE, added.mediaType)
        assertEquals(MediaProvider.IMDB, added.provider)
        assertEquals(2021, added.year)
        assertEquals(85, added.score)
    }

    @Test
    fun `toggle removes from the watchlist when already bookmarked`() = runTest(testDispatcher) {
        val watchlistRepo = FakeWatchlistRepository()
        watchlistRepo.stored = testWatchlistMedia("imdb_tt1160419")

        val viewModel = MediaDetailViewModel(
            FakeDetailRepository(), FakeSeasonRepository(), watchlistRepo, savedState()
        )
        testDispatcher.scheduler.runCurrent()
        assertTrue(viewModel.isBookmarked.value)

        viewModel.toggleWatchlist()
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.isBookmarked.value)
        assertEquals(listOf("imdb_tt1160419"), watchlistRepo.removedIds)
        assertTrue(watchlistRepo.added.isEmpty())
    }

    private fun savedState(): SavedStateHandle = SavedStateHandle(
        mapOf(
            "mediaId" to "tt1160419",
            "mediaType" to "movie",
            "provider" to "imdb"
        )
    )

    private class FakeDetailRepository : DetailRepository {
        var detailFlow: Flow<Resource<MediaDetail>> =
            flow { emit(Resource.Success(testDetail(MediaKind.MOVIE))) }

        override fun getMediaDetail(identity: com.arisman.nangdia.domain.model.MediaIdentity): Flow<Resource<MediaDetail>> =
            detailFlow
    }

    private class FakeSeasonRepository : SeasonRepository {
        val requests = mutableListOf<Pair<Int, Int>>()
        var seasonFlow: Flow<Resource<MediaSeason>> = flow {
            emit(Resource.Success(testSeason(1, 8).copy(episodes = listOf(testEpisode(1), testEpisode(2)))))
        }

        override fun getTvSeasonDetail(tvId: Int, seasonNumber: Int): Flow<Resource<MediaSeason>> {
            requests += tvId to seasonNumber
            return seasonFlow
        }
    }

    private class FakeWatchlistRepository : WatchlistRepository {
        var stored: WatchlistMedia? = null
        val added = mutableListOf<WatchlistMedia>()
        val removedIds = mutableListOf<String>()

        override fun getWatchlist(): Flow<List<WatchlistMedia>> = flow { emit(emptyList()) }

        override suspend fun getWatchlistById(id: String): WatchlistMedia? = stored

        override suspend fun addToWatchlist(media: WatchlistMedia) {
            added += media
        }

        override suspend fun removeFromWatchlist(id: String) {
            removedIds += id
        }
    }
}

private fun testDetail(
    mediaType: MediaKind = MediaKind.MOVIE,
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

private fun testEpisode(number: Int): MediaEpisode = MediaEpisode(
    id = number,
    name = "Episode $number",
    overview = null,
    airDate = null,
    episodeNumber = number,
    seasonNumber = 1,
    stillPath = null,
    voteAverage = null,
    runtime = null
)

private fun testWatchlistMedia(id: String): WatchlistMedia = WatchlistMedia(
    id = id,
    mediaId = "tt1160419",
    title = "Dune",
    poster = null,
    mediaType = MediaKind.MOVIE,
    provider = MediaProvider.IMDB,
    year = 2021,
    score = 85,
    released = "2021-10-22",
    releasedDigital = "2022-01-04"
)
