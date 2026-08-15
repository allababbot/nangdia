package com.arisman.nangdia.presentation.search

import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.SearchRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class AdvancedSearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `search passes the active filters and populates results`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        repo.discoverResult = flow {
            emit(Resource.Success(listOf(mediaResult(1), mediaResult(2))))
        }
        val viewModel = AdvancedSearchViewModel(repo)

        viewModel.onMediaTypeChange(MediaKind.SHOW)
        viewModel.onGenreToggle(28)
        viewModel.onGenreToggle(35)
        viewModel.onSortByChange("vote_average.desc")
        viewModel.onYearStartChange(2020)
        viewModel.onYearEndChange(2024)
        viewModel.onRatingChange(7.0f)
        viewModel.onLanguageChange("en")

        viewModel.search()
        testDispatcher.scheduler.runCurrent()

        assertEquals(listOf(1, 2), viewModel.state.value.results.map { it.id })
        assertFalse(viewModel.state.value.isLoading)

        val call = repo.discoverCalls.single()
        assertEquals(MediaKind.SHOW, call.type)
        assertEquals("vote_average.desc", call.sortBy)
        assertEquals("28,35", call.genres)
        assertEquals(2020, call.yearStart)
        assertEquals(2024, call.yearEnd)
        assertEquals(7.0f, call.voteAverageGte)
        assertEquals("en", call.language)
    }

    @Test
    fun `no genres selected passes null genres`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        val viewModel = AdvancedSearchViewModel(repo)

        viewModel.search()
        testDispatcher.scheduler.runCurrent()

        assertNull(repo.discoverCalls.single().genres)
    }

    @Test
    fun `genre toggle adds and removes genres`() = runTest(testDispatcher) {
        val viewModel = AdvancedSearchViewModel(FakeSearchRepository())

        viewModel.onGenreToggle(28)
        viewModel.onGenreToggle(35)
        viewModel.onGenreToggle(28)

        assertEquals(listOf(35), viewModel.state.value.selectedGenres)
    }

    @Test
    fun `changing media type clears selected genres`() = runTest(testDispatcher) {
        val viewModel = AdvancedSearchViewModel(FakeSearchRepository())

        viewModel.onGenreToggle(28)
        viewModel.onMediaTypeChange(MediaKind.SHOW)

        assertEquals(MediaKind.SHOW, viewModel.state.value.mediaType)
        assertTrue(viewModel.state.value.selectedGenres.isEmpty())
    }

    @Test
    fun `search failure sets error and clears loading`() = runTest(testDispatcher) {
        val repo = FakeSearchRepository()
        repo.discoverResult = flow { emit(Resource.Error("discover failed")) }
        val viewModel = AdvancedSearchViewModel(repo)

        viewModel.search()
        testDispatcher.scheduler.runCurrent()

        assertEquals("discover failed", viewModel.state.value.error)
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.results.isEmpty())
    }

    @Test
    fun `resetFilters restores defaults`() = runTest(testDispatcher) {
        val viewModel = AdvancedSearchViewModel(FakeSearchRepository())

        viewModel.onMediaTypeChange(MediaKind.SHOW)
        viewModel.onGenreToggle(28)
        viewModel.onRatingChange(8f)
        viewModel.onYearStartChange(1999)

        viewModel.resetFilters()

        assertEquals(AdvancedSearchState(), viewModel.state.value)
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

    private data class DiscoverCall(
        val type: MediaKind,
        val sortBy: String,
        val genres: String?,
        val yearStart: Int?,
        val yearEnd: Int?,
        val voteAverageGte: Float?,
        val language: String?
    )

    private class FakeSearchRepository : SearchRepository {

        var discoverResult: Flow<Resource<List<MediaSearchResult>>> =
            flow { emit(Resource.Success(emptyList())) }
        val discoverCalls = mutableListOf<DiscoverCall>()

        override fun discoverMedia(
            type: MediaKind,
            sortBy: String,
            genres: String?,
            yearStart: Int?,
            yearEnd: Int?,
            voteAverageGte: Float?,
            language: String?
        ): Flow<Resource<List<MediaSearchResult>>> {
            discoverCalls += DiscoverCall(type, sortBy, genres, yearStart, yearEnd, voteAverageGte, language)
            return discoverResult
        }

        override fun searchMedia(
            query: String,
            type: MediaKind?,
            year: String?
        ): Flow<Resource<List<MediaSearchResult>>> =
            flow { emit(Resource.Success(emptyList())) }

        override fun fetchCast(result: MediaSearchResult): Flow<Resource<List<String>>> =
            flow { emit(Resource.Success(emptyList())) }
    }
}
