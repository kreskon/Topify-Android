package com.kreskon.topify.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import com.kreskon.topify.ui.theme.typo
import com.kreskon.topify.utils.TopifyCredits
import org.jetbrains.compose.resources.stringResource
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.status_link

/** "Check service status", under an error that may be Topify's servers being down, not this phone. */
@Composable
fun StatusPageLink(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Text(
        stringResource(Res.string.status_link),
        style = typo().bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textDecoration = TextDecoration.Underline,
        modifier = modifier.clickable { uriHandler.openUri(TopifyCredits.STATUS_URL) },
    )
}
