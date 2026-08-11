# Remove IMDb-sourced parental guide and awards features

The parental guide and awards features were removed because the IMDb API backing them (`api.imdbapi.dev`) is inactive and unreachable. This is independent of the MDBList API (`api.mdblist.com`), which remains active and continues to back the catalog — do not read this removal as a sign the catalog source is unreliable.

The title detail assembly no longer calls any IMDb endpoint, and the standalone awards tab was removed with it. If a working data source is later found, the awards feature may be reintroduced as its own module.

**Status**: accepted

**Consequences**:
- `MediaDetail` no longer carries `parentalGuideCategories` or award counts; the parental guide section and awards badge are gone from the title page.
- `ImdbApi`, its DTOs, and the Hilt providers for the IMDb Retrofit are deleted.
- `certification` (from MDBList) still displays on the title page; the TMDB certification fallback was folded into the removal.
