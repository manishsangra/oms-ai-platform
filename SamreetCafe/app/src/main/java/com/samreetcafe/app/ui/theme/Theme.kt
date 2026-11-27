
package com.samreetcafe.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SamreetCafeColorScheme = lightColorScheme(

    primary = CoffeeBrown,
    onPrimary = CardWhite,

    primaryContainer = LightGolden,
    onPrimaryContainer = DarkCoffee,

    secondary = GoldenYellow,
    onSecondary = CardWhite,

    secondaryContainer = SoftCream,
    onSecondaryContainer = CoffeeBrown,

    background = CreamBackground,
    onBackground = PrimaryText,

    surface = CardWhite,
    onSurface = PrimaryText,

    surfaceVariant = SoftCream,
    onSurfaceVariant = SecondaryText,

    error = ErrorRed,
    onError = CardWhite
)

@Composable
fun SamreetCafeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SamreetCafeColorScheme,
        typography = Typography,
        content = content
    )
}
