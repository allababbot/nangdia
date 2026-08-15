package com.arisman.nangdia.presentation.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.MediaKind
import com.arisman.nangdia.ui.theme.CompactSpacing
import com.arisman.nangdia.util.MediaPresentationUtil
import com.arisman.nangdia.util.NumberFormatUtil
import com.arisman.nangdia.util.PopularityFormatUtil

@Composable
fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PanelSurface(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
    ) {
        Column(content = content)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.55f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun GenreChip(genre: String) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(percent = 50),
        modifier = Modifier.height(24.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = genre,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MediaInformationSection(detail: MediaDetail) {
    val isMovie = detail.mediaType == MediaKind.MOVIE
    val hasReleaseInfo = detail.released != null || detail.releasedDigital != null
    val hasStats = (detail.budget != null && detail.budget > 0) ||
        (detail.revenue != null && detail.revenue > 0) ||
        detail.popularity != null || detail.rank != null
    val hasBasics = detail.language != null || detail.country != null || detail.status != null
    val hasExtra = detail.productionCompanies.isNotEmpty()

    if (hasReleaseInfo || hasStats || hasBasics || hasExtra) {
        SectionHeader(
            title = "Information",
            subtitle = "Release, production, and context in a cleaner reference panel."
        )
        Spacer(modifier = Modifier.height(CompactSpacing.subGap))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Release dates
                if (isMovie) {
                    detail.released?.let {
                        InfoRow(label = "Theatrical Release", value = MediaPresentationUtil.formatLongDate(it))
                    }
                    detail.releasedDigital?.let {
                        InfoRow(label = "Streaming Release", value = MediaPresentationUtil.formatLongDate(it))
                    }
                } else {
                    detail.released?.let {
                        InfoRow(label = "First Aired", value = MediaPresentationUtil.formatLongDate(it))
                    }
                }

                // Streaming availability for movies still in theaters
                if (isMovie) {
                    detail.releasedDigital?.let { digitalDate ->
                        InfoRow(
                            label = "Streaming Availability",
                            value = "Digital release on ${MediaPresentationUtil.formatLongDate(digitalDate)}"
                        )
                    } ?: detail.released?.let { releasedDate ->
                        val inTheaters = try {
                            val today = java.time.LocalDate.now()
                            val released = java.time.LocalDate.parse(releasedDate)
                            released.isAfter(today)
                        } catch (_: Exception) {
                            false
                        }
                        if (inTheaters) {
                            InfoRow(
                                label = "Streaming Availability",
                                value = "Now playing in theaters"
                            )
                        }
                    }
                }

                // Stats
                detail.rank?.let { InfoRow(label = "Global Rank", value = "#$it") }
                PopularityFormatUtil.formatPopularityLabel(detail.popularity)?.let {
                    InfoRow(label = "Popularity", value = it)
                }
                detail.budget?.let { if (it > 0) InfoRow(label = "Budget", value = NumberFormatUtil.formatCurrency(it) ?: "-") }
                detail.revenue?.let { if (it > 0) InfoRow(label = "Revenue", value = NumberFormatUtil.formatCurrency(it) ?: "-") }

                // Details
                detail.language?.let { InfoRow(label = "Language", value = it.uppercase()) }
                detail.country?.let { InfoRow(label = "Country", value = it.uppercase()) }
                detail.status?.let { InfoRow(label = "Status", value = it.replaceFirstChar { c -> c.uppercase() }) }

                // Production
                if (detail.productionCompanies.isNotEmpty()) {
                    InfoRow(
                        label = "Production",
                        value = detail.productionCompanies.joinToString(", ")
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(CompactSpacing.sectionGap))
    }
}
