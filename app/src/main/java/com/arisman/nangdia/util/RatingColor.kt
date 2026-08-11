package com.arisman.nangdia.util

import androidx.compose.ui.graphics.Color
import com.arisman.nangdia.domain.model.RatingTone
import com.arisman.nangdia.ui.theme.RatingHigh
import com.arisman.nangdia.ui.theme.RatingLow
import com.arisman.nangdia.ui.theme.RatingMedium
import com.arisman.nangdia.ui.theme.RatingNeutral

fun ratingColor(score: Int?): Color {
    return ratingColor(RatingTone.fromScore(score))
}

fun ratingColor(tone: RatingTone): Color = when (tone) {
    RatingTone.HIGH -> RatingHigh
    RatingTone.MEDIUM -> RatingMedium
    RatingTone.LOW -> RatingLow
    RatingTone.NEUTRAL -> RatingNeutral
}
