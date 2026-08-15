package com.arisman.nangdia.presentation.lists

import com.arisman.nangdia.MainDispatcherRule
import com.arisman.nangdia.domain.model.MdbListMetadata
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.domain.repository.ListsRepository
import com.arisman.nangdia.util.Resource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val testDispatcher: TestDispatcher
        get() = mainDispatcherRule.testDispatcher

    @Test
    fun `discover lists populate on success`() = runTest(testDispatcher) {
        val lists = listOf(listMetadata(1), listMetadata(2))
        val repo = FakeListsRepository()
        repo.discoverFlow = flow { emit(Resource.Success(lists)) }

        val viewModel = ListsViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals(lists, viewModel.state.value.topLists)
        assertFalse(viewModel.state.value.isListsLoading)
        assertNull(viewModel.state.value.listsError)
    }

    @Test
    fun `discover failure sets listsError`() = runTest(testDispatcher) {
        val repo = FakeListsRepository()
        repo.discoverFlow = flow { emit(Resource.Error("lists unavailable")) }

        val viewModel = ListsViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        assertEquals("lists unavailable", viewModel.state.value.listsError)
        assertFalse(viewModel.state.value.isListsLoading)
    }

    @Test
    fun `selecting a list loads its items with the user and slug`() = runTest(testDispatcher) {
        val list = listMetadata(1, user = "snoak", slug = "trending")
        val repo = FakeListsRepository()
        repo.discoverFlow = flow { emit(Resource.Success(emptyList())) }
        repo.listItemsFlow = flow { emit(Resource.Success(listOf(mediaResult(5)))) }

        val viewModel = ListsViewModel(repo)
        testDispatcher.scheduler.runCurrent()

        viewModel.onListSelect(list)
        testDispatcher.scheduler.runCurrent()

        assertEquals(list, viewModel.state.value.selectedList)
        assertEquals(listOf("snoak" to "trending"), repo.requestedLists)
        assertEquals(listOf(5), viewModel.state.value.listItems.map { it.id })
        assertFalse(viewModel.state.value.isItemsLoading)
        assertNull(viewModel.state.value.itemsError)
    }

    @Test
    fun `item load failure sets itemsError`() = runTest(testDispatcher) {
        val repo = FakeListsRepository()
        repo.discoverFlow = flow { emit(Resource.Success(emptyList())) }
        repo.listItemsFlow = flow { emit(Resource.Error("list gone")) }

        val viewModel = ListsViewModel(repo)
        testDispatcher.scheduler.runCurrent()
        viewModel.onListSelect(listMetadata(1))
        testDispatcher.scheduler.runCurrent()

        assertEquals("list gone", viewModel.state.value.itemsError)
        assertFalse(viewModel.state.value.isItemsLoading)
    }

    @Test
    fun `clearSelection resets the selected list and items`() = runTest(testDispatcher) {
        val repo = FakeListsRepository()
        repo.discoverFlow = flow { emit(Resource.Success(emptyList())) }
        repo.listItemsFlow = flow { emit(Resource.Success(emptyList())) }

        val viewModel = ListsViewModel(repo)
        testDispatcher.scheduler.runCurrent()
        viewModel.onListSelect(listMetadata(1))
        testDispatcher.scheduler.runCurrent()
        assertNotNull(viewModel.state.value.selectedList)

        viewModel.clearSelection()

        assertNull(viewModel.state.value.selectedList)
        assertTrue(viewModel.state.value.listItems.isEmpty())
    }

    private fun listMetadata(id: Int, user: String = "user", slug: String = "list-$id"): MdbListMetadata =
        MdbListMetadata(
            id = id,
            name = "List $id",
            slug = slug,
            user = user,
            itemsCount = 10,
            likes = 5,
            mediatype = "movie",
            updated = null
        )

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

    private class FakeListsRepository : ListsRepository {
        var discoverFlow: Flow<Resource<List<MdbListMetadata>>> =
            flow { emit(Resource.Success(emptyList())) }
        var listItemsFlow: Flow<Resource<List<MediaSearchResult>>> =
            flow { emit(Resource.Success(emptyList())) }
        val requestedLists = mutableListOf<Pair<String, String>>()

        override fun getDiscoverLists(): Flow<Resource<List<MdbListMetadata>>> = discoverFlow

        override fun getMdbList(
            username: String,
            slug: String
        ): Flow<Resource<List<MediaSearchResult>>> {
            requestedLists += username to slug
            return listItemsFlow
        }
    }
}
