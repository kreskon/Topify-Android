package com.kreskon.topify.ui.screen.other

import androidx.compose.foundation.Image
import androidx.compose.foundation.MarqueeAnimationMode
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.kreskon.topify.domain.extension.now
import com.kreskon.topify.expect.openUrl
import com.kreskon.topify.extension.ultraThinBarStyle
import com.kreskon.topify.ui.component.RippleIconButton
import com.kreskon.topify.ui.icon.ArrowBackIosNew
import com.kreskon.topify.ui.icon.TopifyIcons
import com.kreskon.topify.ui.theme.brandFontFamily
import com.kreskon.topify.ui.theme.typo
import com.kreskon.topify.utils.TopifyCredits
import com.kreskon.topify.utils.VersionManager
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import topify.composeapp.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditScreen(
    paddingValues: PaddingValues,
    navController: NavController,
) {
    val hazeState = rememberHazeState()
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(top = 64.dp)
                .verticalScroll(rememberScrollState())
                .hazeSource(state = hazeState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        Image(
            painter = painterResource(Res.drawable.app_icon),
            contentDescription = null,
            modifier =
                Modifier
                    .size(96.dp)
                    .clip(CircleShape),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.app_name),
            style = typo().titleLarge,
            fontFamily = brandFontFamily(),
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = stringResource(Res.string.version_format, VersionManager.getVersionName()),
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(32.dp))

        // GPL-3.0 "Appropriate Legal Notices" (sections 0 and 5(d)): the copyright lines, no
        // warranty, may be shared under the license, and where to read it. Keep all of them.
        // Topify's line covers Kreskon's changes only: the two under it are the notices of the apps
        // it is a fork of, as their authors wrote them, each next to its app's name.
        val year = now().year.toString()
        Text(
            text =
                stringResource(Res.string.app_name) + " " + stringResource(Res.string.copyright_kreskon, year) + "\n" +
                    stringResource(Res.string.credit_based_on, TopifyCredits.LIMUSIC + " " + stringResource(Res.string.copyright_topify, year)) + "\n" +
                    stringResource(Res.string.credit_and, TopifyCredits.SIMPMUSIC + " " + stringResource(Res.string.copyright, year)) + "\n\n" +
                    stringResource(Res.string.credit_license),
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
        TextButton(onClick = { openUrl(TopifyCredits.LIMUSIC_URL) }) {
            Text(text = TopifyCredits.LIMUSIC)
        }
        TextButton(onClick = { openUrl(TopifyCredits.SIMPMUSIC_URL) }) {
            Text(text = TopifyCredits.SIMPMUSIC)
        }
        TextButton(onClick = { openUrl("https://www.gnu.org/licenses/gpl-3.0.html") }) {
            Text(text = stringResource(Res.string.view_license))
        }

        // Bottom spacing
        Spacer(modifier = Modifier.height(120.dp))
    }
    TopAppBar(
        modifier =
            Modifier
                .hazeBlur(HazeInput.Sources(hazeState), ultraThinBarStyle()),
        title = {
            Text(
                text = stringResource(Res.string.app_name),
                style = typo().titleMedium,
                fontFamily = brandFontFamily(),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(
                            align = Alignment.CenterVertically,
                        ).basicMarquee(
                            iterations = Int.MAX_VALUE,
                            animationMode = MarqueeAnimationMode.Immediately,
                        ).focusable(),
            )
        },
        navigationIcon = {
            Box(Modifier.padding(horizontal = 5.dp)) {
                RippleIconButton(
                    TopifyIcons.ArrowBackIosNew,
                    Modifier
                        .size(32.dp),
                    true,
                    tint = MaterialTheme.colorScheme.onSurface,
                ) {
                    navController.navigateUp()
                }
            }
        },
        colors =
            TopAppBarDefaults.topAppBarColors(
                Color.Transparent,
                Color.Unspecified,
                Color.Unspecified,
                Color.Unspecified,
                Color.Unspecified,
            ),
    )
}