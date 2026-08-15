package com.arisman.nangdia.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Whether the UI should use tighter paddings and gaps. Provided at the app
 * root from [ThemeSettings.isCompactLayout]; readers recompose when it changes.
 */
val LocalCompactLayout = compositionLocalOf { false }

/**
 * Spacing values that adapt to the compact layout preference. Read these inside
 * composables instead of hardcoding paddings/gaps so a single toggle reshapes
 * the screens consistently.
 */
object CompactSpacing {
    val screenPadding: Dp @Composable get() = if (LocalCompactLayout.current) 12.dp else 16.dp
    val panelPadding: Dp @Composable get() = if (LocalCompactLayout.current) 12.dp else 16.dp
    val sectionGap: Dp @Composable get() = if (LocalCompactLayout.current) 16.dp else 24.dp
    val interRowGap: Dp @Composable get() = if (LocalCompactLayout.current) 16.dp else 28.dp
    val subGap: Dp @Composable get() = if (LocalCompactLayout.current) 6.dp else 10.dp
    val smallGap: Dp @Composable get() = if (LocalCompactLayout.current) 6.dp else 8.dp
    val cardInnerPadding: Dp @Composable get() = if (LocalCompactLayout.current) 8.dp else 10.dp
    val titleVerticalPadding: Dp @Composable get() = if (LocalCompactLayout.current) 10.dp else 14.dp
    val mediaCardPosterHeight: Dp @Composable get() = if (LocalCompactLayout.current) 200.dp else 220.dp
    val searchRowHeight: Dp @Composable get() = if (LocalCompactLayout.current) 126.dp else 140.dp
    val listGap: Dp @Composable get() = if (LocalCompactLayout.current) 10.dp else 12.dp
    val gapMd: Dp @Composable get() = if (LocalCompactLayout.current) 12.dp else 16.dp
    val panelInnerPadding: Dp @Composable get() = if (LocalCompactLayout.current) 12.dp else 14.dp
    val largeCardPadding: Dp @Composable get() = if (LocalCompactLayout.current) 16.dp else 20.dp
    val headerGap: Dp @Composable get() = if (LocalCompactLayout.current) 12.dp else 18.dp
    val sectionGapSm: Dp @Composable get() = if (LocalCompactLayout.current) 14.dp else 22.dp
    val headerInnerPadding: Dp @Composable get() = if (LocalCompactLayout.current) 16.dp else 18.dp
    val smallCardPosterHeight: Dp @Composable get() = if (LocalCompactLayout.current) 176.dp else 190.dp
}
