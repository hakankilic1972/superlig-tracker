package com.superlig.app.ui.adaptive

import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Ekran genişliğine göre telefon, küçük tablet ve geniş tablet navigasyon tipleri.
 */
enum class AdaptiveNavigationType {
    /** Standart telefon (dikey): Ana ekran menü kartları + üst geri tuşu */
    PHONE_STACK,
    /** Yatay telefon, katlanabilir cihaz ve dikey tablet: Sol tarafta NavigationRail */
    NAVIGATION_RAIL,
    /** Geniş tablet (yatay 10"+): Sol tarafta kalıcı PermanentNavigationDrawer */
    PERMANENT_DRAWER
}

/**
 * Uygulama genelindeki tüm ekranların telefon ve tablet boyutlarına
 * dinamik olarak uyum sağlamasını yöneten düzen bilgileri.
 */
@Immutable
data class AdaptiveLayoutInfo(
    val widthSizeClass: WindowWidthSizeClass,
    val heightSizeClass: WindowHeightSizeClass
) {
    val isCompactWidth: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.Compact

    val isMediumWidth: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.Medium

    val isExpandedWidth: Boolean
        get() = widthSizeClass == WindowWidthSizeClass.Expanded

    val isCompactHeight: Boolean
        get() = heightSizeClass == WindowHeightSizeClass.Compact

    val isTabletOrWide: Boolean
        get() = widthSizeClass != WindowWidthSizeClass.Compact

    val navigationType: AdaptiveNavigationType
        get() = when {
            isExpandedWidth && !isCompactHeight -> AdaptiveNavigationType.PERMANENT_DRAWER
            isMediumWidth || isExpandedWidth -> AdaptiveNavigationType.NAVIGATION_RAIL
            else -> AdaptiveNavigationType.PHONE_STACK
        }

    val hasPersistentNavigation: Boolean
        get() = navigationType != AdaptiveNavigationType.PHONE_STACK

    val horizontalPadding: Dp
        get() = when (widthSizeClass) {
            WindowWidthSizeClass.Compact -> 16.dp
            WindowWidthSizeClass.Medium -> 20.dp
            else -> 28.dp
        }

    val maxContentWidth: Dp
        get() = when (widthSizeClass) {
            WindowWidthSizeClass.Compact -> Dp.Unspecified
            WindowWidthSizeClass.Medium -> 840.dp
            else -> 1120.dp
        }

    val homeMenuColumns: Int
        get() = when {
            isExpandedWidth -> 4
            isMediumWidth && isCompactHeight -> 4
            else -> 2
        }

    val teamsGridColumns: Int
        get() = when (widthSizeClass) {
            WindowWidthSizeClass.Compact -> 1
            WindowWidthSizeClass.Medium -> 2
            else -> 3
        }

    val fixturesGridColumns: Int
        get() = if (isExpandedWidth) 2 else 1

    val topScorersGridColumns: Int
        get() = if (isTabletOrWide) 2 else 1

    val showExtendedStandingsColumns: Boolean
        get() = isTabletOrWide
}

fun WindowSizeClass.toAdaptiveLayoutInfo(): AdaptiveLayoutInfo = AdaptiveLayoutInfo(
    widthSizeClass = widthSizeClass,
    heightSizeClass = heightSizeClass
)
