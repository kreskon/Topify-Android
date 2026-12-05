package com.kreskon.topify.ui.component

import com.kreskon.topify.ui.theme.rounded
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kreskon.topify.domain.data.entities.LyricsEntity
import com.kreskon.topify.domain.data.model.lyrics.LyricsSource
import com.kreskon.topify.ui.icon.Add
import com.kreskon.topify.ui.icon.ArrowForwardIos
import com.kreskon.topify.ui.icon.AvTimer
import com.kreskon.topify.ui.icon.Check
import com.kreskon.topify.ui.icon.Remove
import com.kreskon.topify.ui.icon.Search
import com.kreskon.topify.ui.icon.Settings
import com.kreskon.topify.ui.icon.TopifyIcons
import com.kreskon.topify.ui.icon.OpenInNew
import com.kreskon.topify.ui.icon.TipsAndUpdates
import com.kreskon.topify.ui.icon.Undo
import com.kreskon.topify.ui.screen.home.LyricsKind
import com.kreskon.topify.ui.screen.home.LyricsKindBadge
import com.kreskon.topify.ui.theme.typo
import com.kreskon.topify.viewModel.NowPlayingScreenData
import com.kreskon.topify.viewModel.SharedViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import topify.composeapp.generated.resources.Res
import topify.composeapp.generated.resources.lyrics_automatic
import topify.composeapp.generated.resources.lyrics_automatic_hint
import topify.composeapp.generated.resources.lyrics_automatic_showing
import topify.composeapp.generated.resources.lyrics_check
import topify.composeapp.generated.resources.lyrics_not_found
import topify.composeapp.generated.resources.lyrics_off
import topify.composeapp.generated.resources.lyrics_retry
import topify.composeapp.generated.resources.lyrics_search_artist
import topify.composeapp.generated.resources.lyrics_search_go
import topify.composeapp.generated.resources.lyrics_search_open
import topify.composeapp.generated.resources.lyrics_search_reset
import topify.composeapp.generated.resources.lyrics_search_results
import topify.composeapp.generated.resources.lyrics_search_title
import topify.composeapp.generated.resources.lyrics_source_hint
import topify.composeapp.generated.resources.lyrics_source_title
import topify.composeapp.generated.resources.lyrics_timing
import topify.composeapp.generated.resources.lyrics_timing_hint
import topify.composeapp.generated.resources.lyrics_timing_reset
import topify.composeapp.generated.resources.lyrics_timing_value
import topify.composeapp.generated.resources.lyrics_lrcred_view
import topify.composeapp.generated.resources.lyrics_unison_rate
import topify.composeapp.generated.resources.lyrics_unreachable
import topify.composeapp.generated.resources.lyrics_from
import kotlin.math.abs

/** One step of the timing nudge. A quarter second is under what anyone hears as early. */
private const val STEP_MS = 250
private const val MAX_OFFSET_MS = 15_000

private sealed interface Answer {
    data object Idle : Answer

    data object Loading : Answer

    data object Failed : Answer

    data class Done(
        val lyrics: LyricsEntity?,
    ) : Answer
}

/**
 * Desktop's lyrics source switch (Topify #23) as a sheet: every provider's answer for this song
 * side by side, one tap to keep one, a timing nudge, and a search for when YouTube's title is what
 * went wrong. A pick lands on the lyrics page behind the sheet straight away.
 */
@Composable
fun LyricsSourceSheet(
    lyricsData: NowPlayingScreenData.LyricsData?,
    sharedViewModel: SharedViewModel,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val nowPlaying by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()
    val song = nowPlaying?.songEntity ?: return
    val setting by sharedViewModel.getLyricsProviders().collectAsStateWithLifecycle("")
    val providers = remember(setting) { LyricsSource.order(setting) }
    val scope = rememberCoroutineScope()

    // A title and artist typed by hand, in place of the song's own.
    var query by remember(song.videoId) { mutableStateOf<Pair<String, String>?>(null) }
    // Opened on a song nothing was found for, every provider has already said no: the search is
    // the useful part, so it opens with it.
    var searchOpen by remember(song.videoId) { mutableStateOf(lyricsData == null) }
    var draftTitle by remember(song.videoId) { mutableStateOf(song.title) }
    var draftArtist by remember(song.videoId) { mutableStateOf(song.artistName?.firstOrNull().orEmpty()) }
    val results = remember(song.videoId, query) { mutableStateMapOf<LyricsSource, Answer>() }

    fun check(source: LyricsSource) {
        results[source] = Answer.Loading
        scope.launch {
            results[source] =
                try {
                    Answer.Done(sharedViewModel.previewLyrics(source, query?.first, query?.second))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Answer.Failed
                }
        }
    }

    // Ask every source that's on, once per song and query. The one on screen already answered.
    LaunchedEffect(song.videoId, query) {
        val showing = if (query == null) lyricsData?.lyricsProvider else null
        val saved = showing?.let { sharedViewModel.savedLyrics(song.videoId) }
        LyricsSource.order(sharedViewModel.getLyricsProviders().first()).forEach { (source, on) ->
            when {
                source == showing && saved != null -> results[source] = Answer.Done(saved)
                on -> check(source)
                else -> results[source] = Answer.Idle
            }
        }
    }

    val pinned = lyricsData?.pinned == true
    val offset = lyricsData?.offsetMs ?: 0

    SettingSheet(title = stringResource(Res.string.lyrics_source_title), onDismiss = onDismiss) { colors ->
        val scroll = rememberScrollState()
        Column(Modifier.heightIn(max = 560.dp).scrollEdgeFade(scroll).verticalScroll(scroll)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(Res.string.lyrics_source_hint), style = typo().bodySmall, color = colors.subtitle, modifier = Modifier.weight(1f))
                IconButton(onClick = onOpenSettings) {
                    Icon(TopifyIcons.Settings, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(20.dp))
                }
            }

            val q = query
            if (q != null) {
                Row(
                    Modifier
                        .padding(vertical = 6.dp)
                        .fillMaxWidth()
                        .clip(rounded(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(TopifyIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(Res.string.lyrics_search_results, if (q.second.isBlank()) q.first else "${q.first} · ${q.second}"),
                        style = typo().bodySmall,
                        color = colors.content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        stringResource(Res.string.lyrics_search_reset),
                        style = typo().labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clip(CircleShape).clickable { query = null }.padding(4.dp),
                    )
                }
            } else {
                SourceRow(
                    selected = !pinned,
                    onClick = { if (pinned) sharedViewModel.chooseLyrics(null) },
                    leading = {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(rounded(10.dp))
                                .background(if (pinned) colors.disabled.copy(alpha = 0.25f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                TopifyIcons.TipsAndUpdates,
                                contentDescription = null,
                                tint = if (pinned) colors.subtitle else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(Res.string.lyrics_automatic), style = typo().labelMedium, color = colors.content)
                        Text(
                            if (!pinned && lyricsData?.lyricsProvider != null) {
                                stringResource(Res.string.lyrics_automatic_showing, lyricsData.sourceName().orEmpty())
                            } else {
                                stringResource(Res.string.lyrics_automatic_hint)
                            },
                            style = typo().bodySmall,
                            color = colors.subtitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!pinned) Icon(TopifyIcons.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.disabled.copy(alpha = 0.4f))
            }

            providers.forEach { (source, on) ->
                val answer = results[source] ?: Answer.Idle
                val hit = (answer as? Answer.Done)?.lyrics
                val showing = lyricsData?.lyricsProvider == source
                val dead = answer is Answer.Done && hit == null
                SourceRow(
                    selected = showing && pinned,
                    onClick = {
                        when {
                            answer is Answer.Idle || answer is Answer.Failed -> check(source)
                            hit != null && !(showing && pinned && query == null) -> sharedViewModel.chooseLyrics(hit)
                        }
                    },
                    enabled = !dead && answer !is Answer.Loading,
                    leading = {
                        // The dot is what's on screen, whether Automatic put it there or you did.
                        Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier
                                    .size(18.dp)
                                    .border(
                                        2.dp,
                                        when {
                                            showing -> MaterialTheme.colorScheme.primary
                                            dead -> colors.disabled.copy(alpha = 0.4f)
                                            else -> colors.subtitle.copy(alpha = 0.6f)
                                        },
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (showing) Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                            }
                        }
                    },
                ) {
                    Text(
                        source.displayName,
                        style = typo().labelMedium.copy(fontWeight = if (showing) FontWeight.SemiBold else FontWeight.Normal),
                        color = if (dead || !on) colors.subtitle else colors.content,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    when {
                        answer is Answer.Loading -> TopifyLoader(Modifier.size(18.dp), color = colors.subtitle)
                        answer is Answer.Idle -> Status(stringResource(Res.string.lyrics_off), stringResource(Res.string.lyrics_check), colors)
                        answer is Answer.Failed -> Status(stringResource(Res.string.lyrics_unreachable), stringResource(Res.string.lyrics_retry), colors)
                        hit != null -> LyricsKindBadge(LyricsKind.of(hit.syncType))
                        else -> Text(stringResource(Res.string.lyrics_not_found), style = typo().bodySmall, color = colors.subtitle.copy(alpha = 0.7f))
                    }
                }
            }

            // Unison votes are signed with a Better Lyrics key, so they happen on its site; Lrc.Red's
            // terms ask for a link back wherever its lyrics show.
            val link =
                when (lyricsData?.lyricsProvider) {
                    LyricsSource.UNISON -> "https://unison.betterlyrics.org/song/${song.videoId}" to Res.string.lyrics_unison_rate
                    LyricsSource.LRCRED -> "https://lrc.red" to Res.string.lyrics_lrcred_view
                    else -> null
                }
            if (link != null) {
                val uriHandler = LocalUriHandler.current
                HorizontalDivider(Modifier.padding(vertical = 6.dp), color = colors.disabled.copy(alpha = 0.4f))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(rounded(12.dp))
                        .clickable { uriHandler.openUri(link.first) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(TopifyIcons.OpenInNew, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(link.second), style = typo().bodySmall, color = colors.subtitle)
                }
            }

            if (lyricsData != null && lyricsData.lyrics.syncType != "UNSYNCED") {
                HorizontalDivider(Modifier.padding(vertical = 6.dp), color = colors.disabled.copy(alpha = 0.4f))
                Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(TopifyIcons.AvTimer, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(Res.string.lyrics_timing), style = typo().labelMedium, color = colors.content)
                        Text(stringResource(Res.string.lyrics_timing_hint), style = typo().bodySmall, color = colors.subtitle)
                    }
                    Spacer(Modifier.width(8.dp))
                    Stepper(
                        label = stringResource(Res.string.lyrics_timing_value, formatSeconds(offset)),
                        highlighted = offset != 0,
                        canDown = offset > -MAX_OFFSET_MS,
                        canUp = offset < MAX_OFFSET_MS,
                        onDown = { sharedViewModel.setSongLyricsOffset(offset - STEP_MS) },
                        onUp = { sharedViewModel.setSongLyricsOffset(offset + STEP_MS) },
                    )
                    // Held in place when there's nothing to reset, so the stepper doesn't jump.
                    IconButton(onClick = { sharedViewModel.setSongLyricsOffset(0) }, enabled = offset != 0, modifier = Modifier.alpha(if (offset != 0) 1f else 0f)) {
                        Icon(TopifyIcons.Undo, contentDescription = stringResource(Res.string.lyrics_timing_reset), tint = colors.subtitle, modifier = Modifier.size(18.dp))
                    }
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 6.dp), color = colors.disabled.copy(alpha = 0.4f))
            if (!searchOpen) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(rounded(12.dp))
                        .clickable { searchOpen = true }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(TopifyIcons.Search, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(Res.string.lyrics_search_open), style = typo().bodySmall, color = colors.subtitle, modifier = Modifier.weight(1f))
                    Icon(TopifyIcons.ArrowForwardIos, contentDescription = null, tint = colors.subtitle, modifier = Modifier.size(12.dp))
                }
            }
            AnimatedVisibility(searchOpen) {
                fun search() {
                    val title = draftTitle.trim()
                    if (title.isEmpty()) return
                    query = title to draftArtist.trim()
                    searchOpen = false
                }
                Column(Modifier.padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text(stringResource(Res.string.lyrics_search_title)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = draftArtist,
                            onValueChange = { draftArtist = it },
                            label = { Text(stringResource(Res.string.lyrics_search_artist)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { search() }),
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(10.dp))
                        Button(onClick = { search() }, enabled = draftTitle.isNotBlank(), modifier = Modifier.padding(top = 6.dp)) {
                            Text(stringResource(Res.string.lyrics_search_go))
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** The source as the credit names it. */
internal fun NowPlayingScreenData.LyricsData.sourceName(): String? = lyricsProvider?.displayName

/** The footer's credit: "Lyrics from <source>". */
@Composable
internal fun NowPlayingScreenData.LyricsData.credit(): String? = sourceName()?.let { stringResource(Res.string.lyrics_from, it) }

/** The credit where the caption is a bare source name (Immersive, the M3 lyrics card). */
@Composable
internal fun NowPlayingScreenData.LyricsData.creditName(): String = sourceName().orEmpty()

/**
 * Fades the edge the content goes on past, so a list the sheet cuts off reads as one that scrolls:
 * Timing below the sources was easy to miss.
 */
private fun Modifier.scrollEdgeFade(
    state: ScrollState,
    edge: Dp = 48.dp,
) = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
    drawContent()
    val px = edge.toPx()
    if (state.canScrollForward) {
        drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent), startY = size.height - px, endY = size.height), blendMode = BlendMode.DstIn)
    }
    if (state.canScrollBackward) {
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black), startY = 0f, endY = px), blendMode = BlendMode.DstIn)
    }
}

@Composable
private fun SourceRow(
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    leading: @Composable () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(rounded(14.dp))
            .background(if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f) else Color.Transparent),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 6.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading()
            Spacer(Modifier.width(10.dp))
            content()
        }
    }
}

@Composable
private fun Status(
    state: String,
    action: String,
    colors: SurfaceDarkColors,
) {
    Row {
        Text("$state · ", style = typo().bodySmall, color = colors.subtitle)
        Text(action, style = typo().bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
    }
}

/** `− value +` in a pill; the ends go dead rather than wrapping. Shared with the text size control. */
@Composable
internal fun Stepper(
    label: String,
    highlighted: Boolean,
    canDown: Boolean,
    canUp: Boolean,
    onDown: () -> Unit,
    onUp: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .clip(CircleShape)
            .border(1.dp, scheme.outlineVariant, CircleShape)
            .background(scheme.onSurface.copy(alpha = 0.04f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onDown, enabled = canDown, modifier = Modifier.size(34.dp)) {
            Icon(TopifyIcons.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Text(
            label,
            style = typo().labelSmall,
            color = if (highlighted) scheme.primary else scheme.onSurface,
            modifier = Modifier.width(58.dp),
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onUp, enabled = canUp, modifier = Modifier.size(34.dp)) {
            Icon(TopifyIcons.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

/** "+0.25", "-1.50", "0.00": signed, two decimals, like desktop's stepper. */
internal fun formatSeconds(ms: Int): String {
    val sign = if (ms > 0) "+" else if (ms < 0) "-" else ""
    val a = abs(ms)
    return "$sign${a / 1000}.${(a % 1000 / 10).toString().padStart(2, '0')}"
}
