package com.arisman.nangdia.presentation.search

import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.SearchRepository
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
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `rapid query changes trigger a single search for the final query`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        val viewModel = SearchViewModel(repo)

        viewModel.onQueryChange("a")
        viewModel.onQueryChange("ab")
        viewModel.onQueryChange("abc")

        advancePastDebounce()

        assertEquals(listOf("abc"), repo.requests)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `new search cancels the in-flight search so stale results never land`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        repo.searchResponses = { query, _, _ ->
            if (query == "x") {
                flow {
                    emit(Resource.Loading())
                    delay(2_000)
                    emit(Resource.Success(listOf(mediaResult(1))))
                }
            } else {
                flow {
                    emit(Resource.Loading())
                    delay(100)
                    emit(Resource.Success(listOf(mediaResult(2))))
                }
            }
        }
        val viewModel = SearchViewModel(repo)

        viewModel.onQueryChange("x")
        advancePastDebounce()
        assertEquals(listOf("x"), repo.requests)

        // The new query starts while "x" is still in flight
        viewModel.onQueryChange("y")
        advancePastDebounce()
        assertEquals(listOf("x", "y"), repo.requests)

        // "y" completes; its results land
        testDispatcher.scheduler.advanceTimeBy(200)
        testDispatcher.scheduler.runCurrent()
        assertEquals(listOf(2), viewModel.state.value.results.map { it.id })

        // "x" would have finished long ago if it had not been cancelled
        testDispatcher.scheduler.advanceTimeBy(3_000)
        testDispatcher.scheduler.runCurrent()
        assertEquals(listOf(2), viewModel.state.value.results.map { it.id })
        assertEquals("y", viewModel.state.value.query)
    }

    @Test
    fun `cast fetches are bounded to three concurrent requests`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        val results = (1..6).map { mediaResult(it) }
        repo.searchResponses = { _, _, _ -> flow { emit(Resource.Success(results)) } }

        var active = 0
        var maxActive = 0
        repo.castHandler = { _ ->
            flow {
                active++
                maxActive = maxOf(maxActive, active)
                delay(500)
                emit(Resource.Success(listOf("Actor")))
                active--
            }
        }
        val viewModel = SearchViewModel(repo)

        viewModel.onQueryChange("query")
        advancePastDebounce()

        // First wave of three is in flight; the rest wait on the semaphore
        assertEquals(3, active)

        // Let the two waves of three finish
        testDispatcher.scheduler.advanceTimeBy(501)
        testDispatcher.scheduler.runCurrent()
        testDispatcher.scheduler.advanceTimeBy(501)
        testDispatcher.scheduler.runCurrent()

        assertEquals(6, viewModel.state.value.castMap.size)
        assertEquals(3, maxActive)
        assertEquals(0, active)
    }

    @Test
    fun `clearing the query clears results and cast map`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        repo.searchResponses = { _, _, _ ->
            flow { emit(Resource.Success(listOf(mediaResult(1)))) }
        }
        val viewModel = SearchViewModel(repo)

        viewModel.onQueryChange("hello")
        advancePastDebounce()
        assertEquals(1, viewModel.state.value.results.size)

        viewModel.onQueryChange("")
        advancePastDebounce()

        assertEquals("", viewModel.state.value.query)
        assertTrue(viewModel.state.value.results.isEmpty())
        assertTrue(viewModel.state.value.castMap.isEmpty())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `search error surfaces in state and clears previous results`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        repo.searchResponses = { _, _, _ -> flow { emit(Resource.Error("boom")) } }
        val viewModel = SearchViewModel(repo)

        viewModel.onQueryChange("x")
        advancePastDebounce()

        assertEquals("boom", viewModel.state.value.error)
        assertTrue(viewModel.state.value.results.isEmpty())
        assertFalse(viewModel.state.value.isLoading)
    }

    private fun advancePastDebounce() {
        testDispatcher.scheduler.advanceTimeBy(501)
        testDispatcher.scheduler.runCurrent()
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

    private class FakeSearchRepository : SearchRepository {

        val requests = mutableListOf<String>()
        var searchResponses: (String, MediaKind?, String?) -> Flow<Resource<List<MediaSearchResult>>> =
            { _, _, _ -> flow { emit(Resource.Success(emptyList())) } }
        var castHandler: (MediaSearchResult) -> Flow<Resource<List<String>>> =
            { _ -> flow { emit(Resource.Success(emptyList())) } }

        override fun searchMedia(
            query: String,
            type: MediaKind?,
            year: String?
        ): Flow<Resource<List<MediaSearchResult>>> {
            requests += query
            return searchResponses(query, type, year)
        }

        override fun fetchCast(result: MediaSearchResult): Flow<Resource<List<String>>> =
            castHandler(result)

        override fun discoverMedia(
            type: MediaKind,
            sortBy: String,
            genres: String?,
            yearStart: Int?,
            yearEnd: Int?,
            voteAverageGte: Float?,
            language: String?
        ): Flow<Resource<List<MediaSearchResult>>> =
            flow { emit(Resource.Success(emptyList())) }
    }
}
