package com.arisman.nangdia.presentation.calendar

import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaProvider
import com.arisman.nangdia.domain.model.WatchlistMedia
import com.arisman.nangdia.domain.repository.WatchlistRepository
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
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `watchlist releases are grouped under their release date`() = runTest(testDispatcher) {
        val item = watchlistMedia(released = "2026-03-15")
        val repo = FakeWatchlistRepository(listOf(item))

        val viewModel = CalendarViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        val dayReleases = viewModel.state.value.releases["2026-03-15"]
        assertEquals(1, dayReleases?.size)
        assertEquals("Title", dayReleases?.first()?.title)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `digital release date creates a separate event when different`() = runTest(testDispatcher) {
        val item = watchlistMedia(released = "2026-03-15", releasedDigital = "2026-04-01")
        val repo = FakeWatchlistRepository(listOf(item))

        val viewModel = CalendarViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals(1, viewModel.state.value.releases["2026-03-15"]?.size)
        assertEquals(1, viewModel.state.value.releases["2026-04-01"]?.size)
    }

    @Test
    fun `titles without any release date are excluded`() = runTest(testDispatcher) {
        val dated = watchlistMedia(released = "2026-03-15")
        val undated = watchlistMedia(id = "imdb_tt2", released = null, releasedDigital = null)
        val repo = FakeWatchlistRepository(listOf(dated, undated))

        val viewModel = CalendarViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals(1, viewModel.state.value.releases.size)
        assertEquals(null, viewModel.state.value.releases["2026-03-15"]?.getOrNull(1))
    }

    @Test
    fun `the same title added twice within a day is deduplicated`() = runTest(testDispatcher) {
        // Same mediaId/provider => same imdb id, so both entries collapse to one event
        val first = watchlistMedia(id = "imdb_tt1", released = "2026-03-15")
        val duplicate = watchlistMedia(id = "imdb_tt1-dup", released = "2026-03-15")
        val repo = FakeWatchlistRepository(listOf(first, duplicate))

        val viewModel = CalendarViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals(1, viewModel.state.value.releases["2026-03-15"]?.size)
    }

    @Test
    fun `onDateSelected updates the selected date`() = runTest(testDispatcher) {
        val viewModel = CalendarViewModel(FakeWatchlistRepository(emptyList()))
        testDispatcher.scheduler.runCurrent()

        val date = LocalDate.of(2026, 5, 10)
        viewModel.onDateSelected(date)

        assertEquals(date, viewModel.state.value.selectedDate)
    }

    @Test
    fun `changeMonth shifts the selected date by the given months`() = runTest(testDispatcher) {
        val viewModel = CalendarViewModel(FakeWatchlistRepository(emptyList()))
        testDispatcher.scheduler.runCurrent()
        val initial = viewModel.state.value.selectedDate

        viewModel.changeMonth(2)
        assertEquals(initial.plusMonths(2), viewModel.state.value.selectedDate)

        viewModel.changeMonth(-1)
        assertEquals(initial.plusMonths(1), viewModel.state.value.selectedDate)
    }

    @Test
    fun `repository failure surfaces an error`() = runTest(testDispatcher) {
        val repo = FakeWatchlistRepository(emptyList())
        repo.watchlistFlow = flow { throw RuntimeException("db error") }

        val viewModel = CalendarViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals("db error", viewModel.state.value.error)
        assertTrue(viewModel.state.value.releases.isEmpty())
    }

    private fun watchlistMedia(
        id: String = "imdb_tt1",
        released: String?,
        releasedDigital: String? = null
    ): WatchlistMedia = WatchlistMedia(
        id = id,
        mediaId = "tt1",
        title = "Title",
        poster = null,
        mediaType = MediaKind.MOVIE,
        provider = MediaProvider.IMDB,
        year = 2026,
        score = 80,
        released = released,
        releasedDigital = releasedDigital
    )

    private class FakeWatchlistRepository(
        initialItems: List<WatchlistMedia>
    ) : WatchlistRepository {
        var watchlistFlow: Flow<List<WatchlistMedia>> = flow { emit(initialItems) }

        override fun getWatchlist(): Flow<List<WatchlistMedia>> = watchlistFlow

        override suspend fun getWatchlistById(id: String): WatchlistMedia? = null

        override suspend fun addToWatchlist(media: WatchlistMedia) = Unit

        override suspend fun removeFromWatchlist(id: String) = Unit
    }
}
