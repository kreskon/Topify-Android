package com.kreskon.topify.link

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.eygraber.uri.toKmpUriOrNull
import com.kreskon.topify.MainActivity
import com.kreskon.topify.common.AppVisible
import com.kreskon.topify.ui.component.SharedLinkPrompt
import com.kreskon.topify.ui.theme.StoredAppTheme
import com.kreskon.topify.viewModel.songLinkVideoId
import kotlinx.coroutines.launch

/**
 * Handles YouTube links and shares from other apps over the calling app. Song links are queued with
 * a toast or prompted for in place; anything else, or any link while Topify is visible, goes to
 * MainActivity.
 */
class LinkActivity : ComponentActivity() {
    private val link: LinkViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            val uri = (intent.data ?: intent.getStringExtra(Intent.EXTRA_TEXT)?.toUri())?.toKmpUriOrNull()
            val videoId = uri?.let(::songLinkVideoId)
            if (videoId == null || AppVisible.state.value) return openInApp()
            link.start(videoId)
        } else if (!link.started) {
            // Restored after process death, with nothing left to ask about.
            return finish()
        }
        lifecycleScope.launch {
            link.step.collect { step ->
                when (step) {
                    is LinkViewModel.Step.Ask -> ask(step)
                    LinkViewModel.Step.OpenInApp -> openInApp()
                    LinkViewModel.Step.Done -> finish()
                    null -> Unit
                }
            }
        }
    }

    private fun ask(step: LinkViewModel.Step.Ask) {
        enableEdgeToEdge()
        setContent {
            StoredAppTheme(step.theme) {
                SharedLinkPrompt(id = step.id, onPlayNow = ::openTopify, onGone = ::finish)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // LinkViewModel.onCleared then cancels the dialog, or hands it to Topify.
        if (!isChangingConfigurations) finish()
    }

    /**
     * Play now opens Topify, like a saved Play now. MainActivity starts the playback service: a song
     * started from the background after a long pause gets no audio focus and is soon frozen.
     */
    private fun openTopify() {
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun openInApp() {
        startActivity(Intent(intent).setClass(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
}
