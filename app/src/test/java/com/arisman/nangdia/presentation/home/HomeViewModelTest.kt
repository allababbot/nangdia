package com.arisman.nangdia.presentation.home

import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.HomeFeed
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.HomeFeedRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `successful feed populates movies and shows and clears loading`() = runTest(testDispatcher) {
        val movies = listOf(mediaResult(1))
        val shows = listOf(mediaResult(2))
        val repo = FakeHomeFeedRepository()
        repo.feed = flow { emit(Resource.Success(HomeFeed(popularMovies = movies, popularTvShows = shows))) }

        val viewModel = HomeViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertNull(viewModel.state.value.error)
        assertEquals(movies, viewModel.state.value.popularMovies)
        assertEquals(shows, viewModel.state.value.popularTvShows)
    }

    @Test
    fun `error feed sets error message and clears loading`() = runTest(testDispatcher) {
        val repo = FakeHomeFeedRepository()
        repo.feed = flow { emit(Resource.Error("home feed unavailable")) }

        val viewModel = HomeViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals("home feed unavailable", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.popularMovies.isEmpty())
        assertTrue(viewModel.state.value.popularTvShows.isEmpty())
    }

    @Test
    fun `loading emission is reflected in state until the feed arrives`() = runTest(testDispatcher) {
        val repo = FakeHomeFeedRepository()
        repo.feed = flow {
            emit(Resource.Loading())
            delay(100)
            emit(Resource.Success(HomeFeed(popularMovies = listOf(mediaResult(1)))))
        }

        val viewModel = HomeViewModel(repo)
        testDispatcher.scheduler.runCurrent()
        assertTrue(viewModel.state.value.isLoading)

        testDispatcher.scheduler.advanceTimeBy(101)
        testDispatcher.scheduler.runCurrent()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals(1, viewModel.state.value.popularMovies.size)
    }

    @Test
    fun `empty feed leaves empty rows without error`() = runTest(testDispatcher) {
        val repo = FakeHomeFeedRepository()
        repo.feed = flow { emit(Resource.Success(HomeFeed())) }

        val viewModel = HomeViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertTrue(viewModel.state.value.popularMovies.isEmpty())
        assertTrue(viewModel.state.value.popularTvShows.isEmpty())
        assertNull(viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
    }

    private fun mediaResult(id: Int): MediaSearchResult = MediaSearchResult(
        id = id,
        title = "Title $id",
        year = 2024,
        mediaType = MediaKind.MOVIE,
        imdbId = null,
        tmdbId = id,
        traktId = null,
        score = 70,
        poster = null
    )

    private class FakeHomeFeedRepository : HomeFeedRepository {
        var feed: Flow<Resource<HomeFeed>> =
            flow { emit(Resource.Success(HomeFeed())) }

        override fun getHomeFeed(): Flow<Resource<HomeFeed>> = feed
    }
}
