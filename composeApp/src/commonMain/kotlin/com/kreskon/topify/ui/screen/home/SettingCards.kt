package com.kreskon.topify.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.unit.dp
import com.kreskon.topify.ui.theme.rounded
import com.kreskon.topify.ui.theme.typo

// What Listen Together's page is built of. Upstream keeps these in DevicesSettingsScreen.kt, the
// device link's page, which Topify removed (docs/CHANGES-TOPIFY.md).

// A card on the settings page's card colour, 20dp corners: the SettingGroup look.
@Composable
internal fun SettingCard(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(rounded(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)),
    ) { content() }
}

@Composable
internal fun HeaderIcon(icon: ImageVector) {
    Box(
        Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
    }
}

/** A group's small header, as SettingGroup draws it. */
@Composable
internal fun SettingLabel(text: String) {
    Text(
        text.toUpperCase(Locale.current),
        style = typo().labelMedium.copy(fontWeight = FontWeight.Normal),
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp),
    )
}
