package com.arisman.nangdia.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaIdentityTest {

    @Test
    fun `mediaKind fromWire maps tv and show to show`() {
        assertEquals(MediaKind.SHOW, MediaKind.fromWire("tv"))
        assertEquals(MediaKind.SHOW, MediaKind.fromWire("show"))
        assertEquals(MediaKind.SHOW, MediaKind.fromWire("SHOW"))
    }

    @Test
    fun `mediaKind fromWire maps movie and unknown to movie`() {
        assertEquals(MediaKind.MOVIE, MediaKind.fromWire("movie"))
        assertEquals(MediaKind.MOVIE, MediaKind.fromWire("person"))
        assertEquals(MediaKind.MOVIE, MediaKind.fromWire(null))
    }

    @Test
    fun `mediaKind wire round trips`() {
        assertEquals("movie", MediaKind.MOVIE.wire)
        assertEquals("show", MediaKind.SHOW.wire)
    }

    @Test
    fun `mediaProvider fromValue maps known providers`() {
        assertEquals(MediaProvider.IMDB, MediaProvider.fromValue("imdb"))
        assertEquals(MediaProvider.TMDB, MediaProvider.fromValue("tmdb"))
        assertEquals(MediaProvider.TRAKT, MediaProvider.fromValue("trakt"))
        assertEquals(MediaProvider.TMDB, MediaProvider.fromValue(null))
    }

    @Test
    fun `mediaProvider forResult picks imdb then trakt then tmdb`() {
        val withImdb = MediaSearchResult(1, "A", 2020, MediaKind.MOVIE, "tt1", 10, 20, 50, null)
        val withTrakt = MediaSearchResult(2, "B", 2020, MediaKind.MOVIE, null, 10, 20, 50, null)
        val withTmdb = MediaSearchResult(3, "C", 2020, MediaKind.MOVIE, null, 10, null, 50, null)
        val none = MediaSearchResult(4, "D", 2020, MediaKind.MOVIE, null, null, null, 50, null)

        assertEquals(MediaProvider.IMDB, MediaProvider.forResult(withImdb))
        assertEquals(MediaProvider.TRAKT, MediaProvider.forResult(withTrakt))
        assertEquals(MediaProvider.TMDB, MediaProvider.forResult(withTmdb))
        assertEquals(MediaProvider.TMDB, MediaProvider.forResult(none))
    }

    @Test
    fun `identity forResult selects id and kind consistently`() {
        val result = MediaSearchResult(7, "Dune", 2021, MediaKind.MOVIE, "tt1160419", 438631, null, 70, null)

        val identity = MediaIdentity.forResult(result)

        assertEquals("tt1160419", identity.id)
        assertEquals(MediaKind.MOVIE, identity.kind)
        assertEquals(MediaProvider.IMDB, identity.provider)
    }

    @Test
    fun `identity forResult falls back to row id and tmdb`() {
        val result = MediaSearchResult(7, "Dune", 2021, MediaKind.MOVIE, null, null, null, 70, null)

        val identity = MediaIdentity.forResult(result)

        assertEquals("7", identity.id)
        assertEquals(MediaProvider.TMDB, identity.provider)
    }

    @Test
    fun `identity watchlist id combines provider and id`() {
        val identity = MediaIdentity("tt1160419", MediaKind.MOVIE, MediaProvider.IMDB)

        assertEquals("imdb_tt1160419", identity.watchlistId())
    }

    @Test
    fun `identity toRoute builds detail route with wire values`() {
        val identity = MediaIdentity("438631", MediaKind.SHOW, MediaProvider.TMDB)

        assertEquals("detail/438631/show/tmdb", identity.toRoute())
    }

    @Test
    fun `identity toSeasonsRoute builds seasons route`() {
        val identity = MediaIdentity("438631", MediaKind.SHOW, MediaProvider.TMDB)

        assertEquals("media_seasons/438631/show/tmdb", identity.toSeasonsRoute())
    }

    @Test
    fun `identity fromRouteArgs normalizes tv kind`() {
        val identity = MediaIdentity.fromRouteArgs("438631", "tv", "tmdb")

        assertEquals("438631", identity.id)
        assertEquals(MediaKind.SHOW, identity.kind)
        assertEquals(MediaProvider.TMDB, identity.provider)
    }
}
