package com.arisman.nangdia.presentation.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.arisman.nangdia.domain.model.DisplayRating
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.domain.model.MediaProvider
import com.arisman.nangdia.presentation.detail.components.CastItem
import com.arisman.nangdia.presentation.detail.components.GenreChip
import com.arisman.nangdia.presentation.detail.components.MediaInformationSection
import com.arisman.nangdia.presentation.detail.components.PanelSurface
import com.arisman.nangdia.presentation.detail.components.RatingChip
import com.arisman.nangdia.presentation.detail.components.RatingDetailDialog
import com.arisman.nangdia.presentation.detail.components.RecommendationItem
import com.arisman.nangdia.presentation.detail.components.SectionHeader
import com.arisman.nangdia.ui.theme.CompactSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToDetail: (String, String, String) -> Unit,
    onNavigateToPerson: (Int) -> Unit,
    onNavigateToSeasons: (String, String, String) -> Unit,
    viewModel: MediaDetailViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val isBookmarked by viewModel.isBookmarked
    var selectedRating by remember { mutableStateOf<DisplayRating?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Main scrollable content
        state.mediaDetail?.let { detail ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Backdrop Image with Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    AsyncImage(
                        model = detail.backdrop ?: detail.poster,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.16f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.06f),
                                        MaterialTheme.colorScheme.background
                                    ),
                                    startY = 0f,
                                    endY = 900f
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(horizontal = CompactSpacing.screenPadding)
                        .offset(y = (-64).dp)
                ) {
                    // Title / Poster / Meta header
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = androidx.compose.ui.graphics.Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(CompactSpacing.panelPadding),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            AsyncImage(
                                model = detail.poster,
                                contentDescription = detail.title,
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        1.dp,
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                        RoundedCornerShape(16.dp)
                                    ),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = detail.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val metaList = mutableListOf<String>()
                                detail.year?.let { metaList.add(it.toString()) }
                                if (detail.mediaType == MediaKind.SHOW) {
                                    if (detail.seasonsCount != null && detail.seasonsCount > 0) metaList.add("${detail.seasonsCount} Seasons")
                                    if (detail.episodesCount != null && detail.episodesCount > 0) metaList.add("${detail.episodesCount} Episodes")
                                } else {
                                    detail.runtimeMinutes?.let { if (it > 0) metaList.add("$it min") }
                                }
                                detail.certification?.let { metaList.add(it) }
                                detail.ageRating?.let { metaList.add(it) }

                                Text(
                                    text = metaList.joinToString(" • "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (detail.genres.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(CompactSpacing.smallGap))
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(end = 16.dp)
                                    ) {
                                        items(detail.genres) { genre ->
                                            GenreChip(genre)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(CompactSpacing.smallGap))
                                detail.score?.let {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "$it%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = " MDBList",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))

                    // Ratings Section
                    if (detail.ratings.isNotEmpty()) {
                        SectionHeader(
                            title = "Ratings",
                            subtitle = "A cross-platform snapshot from the main review sources."
                        )
                        Spacer(modifier = Modifier.height(CompactSpacing.subGap))
                        PanelSurface {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                val sortedRatings = detail.ratings.sortedBy { it.order }
                                items(sortedRatings) { rating ->
                                    RatingChip(
                                        rating = rating,
                                        onClick = { selectedRating = rating }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))
                    }

                    // Storyline Section
                    SectionHeader(
                        title = "Storyline",
                        subtitle = "A quick read on the premise, tone, and setup."
                    )
                    Spacer(modifier = Modifier.height(CompactSpacing.subGap))
                    PanelSurface {
                        Text(
                            text = detail.description ?: "No description available.",
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = 24.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))

                    // TV Series Seasons Navigation
                    if (detail.mediaType == MediaKind.SHOW) {
                        Button(
                            onClick = {
                                val safeId = detail.imdbId
                                    ?: detail.tmdbId?.toString()
                                    ?: state.mediaId
                                    ?: "-"

                                val safeKind = detail.mediaType
                                val safeProvider = when {
                                    detail.imdbId != null -> MediaProvider.IMDB.value
                                    detail.tmdbId != null -> MediaProvider.TMDB.value
                                    else -> state.provider ?: MediaProvider.IMDB.value
                                }

                                onNavigateToSeasons(
                                    Uri.encode(safeId),
                                    Uri.encode(safeKind.wire),
                                    Uri.encode(safeProvider)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "View Seasons & Episodes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (detail.seasonsCount != null) {
                                    Text(
                                        text = " (${detail.seasonsCount} Seasons)",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))
                    }

                    // Cast Section
                    if (detail.cast.isNotEmpty()) {
                        SectionHeader(
                            title = "Cast",
                            subtitle = "Key faces and performances tied to this title."
                        )
                        Spacer(modifier = Modifier.height(CompactSpacing.subGap))
                        PanelSurface {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                items(detail.cast) { castMember ->
                                    CastItem(
                                        castMember = castMember,
                                        onClick = { onNavigateToPerson(castMember.id) }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))
                    }

                    // Information Section
                    MediaInformationSection(detail)

                    // Keywords Section
                    if (detail.keywords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(CompactSpacing.smallGap))
                        SectionHeader(
                            title = "Keywords",
                            subtitle = "Themes and descriptors shaping the title's identity."
                        )
                        Spacer(modifier = Modifier.height(CompactSpacing.smallGap))
                        PanelSurface {
                            Text(
                                text = detail.keywords.take(20).joinToString(", "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))
                    }

                    // Recommendations Section
                    if (detail.recommendations.isNotEmpty()) {
                        SectionHeader(
                            title = "More Like This",
                            subtitle = "Nearby recommendations if you want to keep the mood going."
                        )
                        Spacer(modifier = Modifier.height(CompactSpacing.subGap))
                        PanelSurface {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                items(detail.recommendations) { recommendation ->
                                    RecommendationItem(
                                        recommendation = recommendation,
                                        onClick = {
                                            val identity = MediaIdentity.forResult(recommendation)
                                            onNavigateToDetail(identity.id, identity.kind.wire, identity.provider.value)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))
                }
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(18.dp))
                    }
                }
            }

            state.error?.let { error ->
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        )
                    }
                }
            }

            state.mediaDetail?.let { detail ->
                if (selectedRating != null) {
                    RatingDetailDialog(
                        rating = selectedRating!!,
                        detail = detail,
                        onDismiss = { selectedRating = null }
                    )
                }
            }
        }

        // Floating overlay navigation bar at the top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.background(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    shape = CircleShape
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        shape = CircleShape
                    )
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More options")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(if (isBookmarked) "Remove from Watchlist" else "Add to Watchlist")
                        },
                        onClick = {
                            viewModel.toggleWatchlist()
                            menuExpanded = false
                        }
                    )
                    state.mediaDetail?.let { detail ->
                        if (detail.trailer != null) {
                            DropdownMenuItem(
                                text = { Text("Watch Trailer") },
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, detail.trailer.toUri())
                                    context.startActivity(intent)
                                    menuExpanded = false
                                }
                            )
                        }
                        if (detail.mdblistId != null || detail.imdbId != null) {
                            DropdownMenuItem(
                                text = { Text("Open in MDBList") },
                                onClick = {
                                    val mediaBase = if (detail.mediaType == MediaKind.SHOW) "show" else "movie"
                                    val url = if (detail.mdblistId != null)
                                        "https://mdblist.com/$mediaBase/${detail.mdblistId}"
                                    else
                                        "https://mdblist.com/$mediaBase/${detail.imdbId}"
                                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                                    context.startActivity(intent)
                                    menuExpanded = false
                                }
                            )
                        }
                        if (detail.rtSlug != null) {
                            DropdownMenuItem(
                                text = { Text("Open in Rotten Tomatoes") },
                                onClick = {
                                    val mediaBase = if (detail.mediaType == MediaKind.SHOW) "tv" else "m"
                                    val url = "https://www.rottentomatoes.com/$mediaBase/${detail.rtSlug}"
                                    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                                    context.startActivity(intent)
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
