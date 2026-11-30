package com.kreskon.topify.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreskon.topify.ui.icon.TopifyMark
import com.kreskon.topify.ui.theme.typo
import com.kreskon.topify.viewModel.base.BaseViewModel
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CenterLoadingBox(modifier: Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        TopifyLoader(Modifier.size(48.dp))
    }
}

/** How far the dark side of [TopifyLoader] fades, as a fraction of its colour. */
private const val DIM = 0.25f

/**
 * Topify's loader, as on desktop: the mark in one [color], full on one side and fading to [DIM]
 * on the other, the light side going round clockwise once every 1.2 s. Paint only: the gradient
 * turns, the shape stays put. With animations turned off in the system settings the turn ends at
 * once and the light rests at the top.
 */
@Composable
fun TopifyLoader(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val turn =
        rememberInfiniteTransition(label = "loader")
            .animateFloat(0f, 360f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "turn")
    val mark = remember { PathParser().parsePathString(TopifyMark.SILHOUETTE).toPath() }
    Spacer(
        modifier.progressSemantics().drawBehind {
            val half = TopifyMark.SIZE / 2
            val s = size.minDimension / TopifyMark.SIZE
            // From the mark's centre to the light end: straight up, turned clockwise (y points down).
            val a = turn.value * (PI / 180).toFloat()
            val reach = Offset(half * sin(a), -half * cos(a))
            val middle = Offset(half, half)
            val light = Brush.linearGradient(listOf(color, color.copy(alpha = color.alpha * DIM)), middle + reach, middle - reach)
            translate(center.x - half * s, center.y - half * s) {
                scale(s, Offset.Zero) { drawPath(mark, light) }
            }
        },
    )
}

/**
 * Says what the app is fetching behind a menu that has already closed, such as Starting radio.
 * Only a wait that lasts shows, so a quick one doesn't flash.
 */
@Composable
fun BusyPill(modifier: Modifier = Modifier) {
    val label = BaseViewModel.busyLabels.collectAsStateWithLifecycle().value.lastOrNull()
    var visible by remember { mutableStateOf(false) }
    // Kept while the pill fades out.
    var text by remember { mutableStateOf<StringResource?>(null) }
    LaunchedEffect(label) {
        if (label == null) {
            visible = false
            return@LaunchedEffect
        }
        if (!visible) delay(300)
        text = label
        visible = true
    }
    AnimatedVisibility(visible, modifier, enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut()) {
        Row(
            Modifier
                .shadow(6.dp, CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TopifyLoader(Modifier.size(20.dp))
            text?.let { Text(stringResource(it), style = typo().labelMedium, color = MaterialTheme.colorScheme.onSurface) }
        }
    }
}
