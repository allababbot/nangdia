package com.arisman.nangdia.presentation.watchlist

import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaProvider
import com.arisman.nangdia.domain.model.WatchlistMedia
import com.arisman.nangdia.domain.repository.WatchlistRepository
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
class WatchlistViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `watchlist items are loaded into state`() = runTest(testDispatcher) {
        val items = listOf(watchlistMedia("imdb_tt1"))
        val repo = FakeWatchlistRepository()
        repo.watchlistFlow = flow { emit(items) }

        val viewModel = WatchlistViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(items, viewModel.state.value.items)
    }

    @Test
    fun `empty watchlist resolves to loading then an empty list`() = runTest(testDispatcher) {
        val repo = FakeWatchlistRepository()

        val viewModel = WatchlistViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.items.isEmpty())
    }

    @Test
    fun `loading is shown until the flow emits`() = runTest(testDispatcher) {
        val repo = FakeWatchlistRepository()
        repo.watchlistFlow = flow {
            delay(100)
            emit(listOf(watchlistMedia("imdb_tt1")))
        }

        val viewModel = WatchlistViewModel(repo)
        testDispatcher.scheduler.runCurrent()
        assertTrue(viewModel.state.value.isLoading)

        testDispatcher.scheduler.advanceTimeBy(101)
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, viewModel.state.value.items.size)
    }

    @Test
    fun `removeFromWatchlist calls the repository with the watchlist id`() = runTest(testDispatcher) {
        val repo = FakeWatchlistRepository()
        val viewModel = WatchlistViewModel(repo)

        viewModel.removeFromWatchlist("imdb_tt1160419")
        testDispatcher.scheduler.runCurrent()

        assertEquals(listOf("imdb_tt1160419"), repo.removedIds)
    }

    private fun watchlistMedia(id: String): WatchlistMedia = WatchlistMedia(
        id = id,
        mediaId = "tt1",
        title = "Title",
        poster = null,
        mediaType = MediaKind.MOVIE,
        provider = MediaProvider.IMDB,
        year = 2024,
        score = 80
    )

    private class FakeWatchlistRepository : WatchlistRepository {
        var watchlistFlow: Flow<List<WatchlistMedia>> = flow { emit(emptyList()) }
        val removedIds = mutableListOf<String>()

        override fun getWatchlist(): Flow<List<WatchlistMedia>> = watchlistFlow

        override suspend fun getWatchlistById(id: String): WatchlistMedia? = null

        override suspend fun addToWatchlist(media: WatchlistMedia) = Unit

        override suspend fun removeFromWatchlist(id: String) {
            removedIds += id
        }
    }
}
