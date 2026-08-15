package com.arisman.nangdia.presentation.detail.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.core.net.toUri
import androidx.compose.ui.unit.dp
import com.arisman.nangdia.domain.model.DisplayRating
import com.arisman.nangdia.domain.model.MediaDetail
import com.arisman.nangdia.domain.model.Rating
import com.arisman.nangdia.ui.theme.BrandInk
import com.arisman.nangdia.util.NumberFormatUtil
import com.arisman.nangdia.util.ratingColor

@Composable
fun RatingChip(
    rating: DisplayRating,
    onClick: () -> Unit
) {
    val color = ratingColor(rating.tone)

    Card(
        onClick = onClick,
        modifier = Modifier.width(88.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = rating.shortName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = BrandInk,
                maxLines = 1
            )
            Text(
                text = rating.score?.let { "$it%" } ?: "-",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = BrandInk
            )
        }
    }
}

@Composable
fun RatingDetailDialog(
    rating: DisplayRating,
    detail: MediaDetail,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val color = ratingColor(rating.tone)
    val formattedRating = rating.label
    val sourceUrl = Rating.sourceUrl(rating, detail)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = rating.source.uppercase(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rating.score?.let { "$it%" } ?: "-",
                        color = BrandInk,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Original Rating",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formattedRating,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                rating.votes?.let { votes ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "from ${NumberFormatUtil.formatVotes(votes)} votes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            if (sourceUrl != null) {
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, sourceUrl.toUri())
                    context.startActivity(intent)
                    onDismiss()
                }) {
                    Text("View on Website")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
