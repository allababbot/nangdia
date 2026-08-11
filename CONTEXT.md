# Nangdia Context

A media discovery app that aggregates movies and TV shows from multiple catalogs into a single title page.

## Language

**Title**:
A movie or TV show the app tracks, aggregates, and displays.
_Avoid_: media, item, content

**Title detail assembly**:
The deep module that turns raw MDBList and TMDB payloads into a finished `MediaDetail` for a title page. Its seam is `TitleDetailAssembler.load(identity)`; callers never see the merge order or per-source fallbacks.
_Avoid_: repository merge, detail loader, getMediaDetail

**Media identity**:
The small module that owns how a title is opened: its kind (`MediaKind` — movie/show, canonicalizing "tv" → "show"), its external provider (`MediaProvider` — imdb/tmdb/trakt), and the composite watchlist id (`MediaIdentity.watchlistId()`). Navigation, remote, mappers, and the watchlist all cross this seam.
_Avoid_: mediaType string, provider string, id selection

**Rating**:
The deep module that turns raw source payloads into display-ready ratings. Its seam is `Rating.fromRaw(...)` → `DisplayRating` (normalized 0–100 score, label, color tone, sort order, URL); cards derive their score through `Rating.scoreFromMdbList`/`scoreFromTmdb`. One source taxonomy is shared by all outputs.
_Avoid_: score (raw value), rating source, RatingFormatUtil

**Watchlist**:
A locally stored list of titles the user has bookmarked.
_Avoid_: bookmark list, favorites

**Home feed**:
The curated rows on the entry screen, backed by specific MDBList lists (movie and show) whose slugs and limits the `HomeFeedRepository` owns. Best-effort: one failing row doesn't kill the other.
_Avoid_: popular, trending

**MDBList**:
The primary catalog API (`api.mdblist.com`) that provides title metadata, curated lists, and search.
_Avoid_: the list API, mdblist metadata

**TMDB**:
The enrichment API that provides cast, genres, seasons, recommendations, and bootstraps titles missing from MDBList.
_Avoid_: themoviedb, tmdb detail

**IMDb**:
Formerly a data source for parental guides and awards via `api.imdbapi.dev`; now unused because the API is inactive. See ADR-0001.
_Avoid_: imdbapi, imdb parental guide
