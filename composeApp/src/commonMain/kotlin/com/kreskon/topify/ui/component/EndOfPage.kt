package com.kreskon.topify.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kreskon.topify.domain.extension.now
import com.kreskon.topify.ui.theme.typo
import com.kreskon.topify.utils.TopifyCredits
import com.kreskon.topify.utils.VersionManager
import org.jetbrains.compose.resources.stringResource
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.app_name
import topify.composeapp.generated.resources.credit_footer
import topify.composeapp.generated.resources.developer_name
import topify.composeapp.generated.resources.version_format

@Composable
fun EndOfPage(withoutCredit: Boolean = false) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(280.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (!withoutCredit) {
            Text(
                "@${now().year} " + stringResource(Res.string.app_name) + " " +
                    stringResource(
                        Res.string.version_format,
                        VersionManager.getVersionName(),
                    ) + "\n" +
                    // Kreskon's name never stands alone under the app's: Topify is a fork.
                    stringResource(
                        Res.string.credit_footer,
                        stringResource(Res.string.developer_name),
                        TopifyCredits.LIMUSIC,
                        TopifyCredits.LIMUSIC_AUTHOR,
                    ),
                style = typo().bodySmall,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .padding(
                            top = 20.dp,
                        ).alpha(0.8f),
            )
        }
    }
}