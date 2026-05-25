package com.example.demo_browser

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.demo_browser.linkhandler.LinkEffect
import com.example.demo_browser.linkhandler.LinkHandlerDialogContent
import com.example.demo_browser.linkhandler.LinkHandlerViewModel
import com.example.demo_browser.linkhandler.launchUrlWithBrowserChooser
import com.example.demo_browser.ui.theme.DemobrowserTheme
import kotlinx.coroutines.launch

/**
 * Handles [Intent.ACTION_VIEW] for http(s) links. Presents a dialog-style UI (not full-screen).
 */
class LinkHandlerActivity : ComponentActivity() {

    private val linkViewModel: LinkHandlerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uri = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.data
        if (uri == null || !isHttpOrHttps(uri)) {
            finish()
            return
        }

        val isFreshLaunch = savedInstanceState == null

        setContent {
            DemobrowserTheme {
                val state by linkViewModel.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) {
                    launch {
                        linkViewModel.effects.collect { effect ->
                            when (effect) {
                                is LinkEffect.OpenBrowserChooser -> {
                                    launchUrlWithBrowserChooser(this@LinkHandlerActivity, effect.uri)
                                    finish()
                                }
                            }
                        }
                    }
                    if (isFreshLaunch) {
                        linkViewModel.handleIncomingLink(uri)
                    }
                }
                LinkHandlerDialogContent(
                    state = state,
                    onDismissReport = { finish() },
                    onDismissBackdrop = { finish() },
                    onOpenReportInBrowser = { urlString ->
                        launchUrlWithBrowserChooser(
                            this@LinkHandlerActivity,
                            Uri.parse(urlString),
                        )
                        finish()
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val data = intent.data ?: return
        if (intent.action != Intent.ACTION_VIEW || !isHttpOrHttps(data)) return
        linkViewModel.handleIncomingLink(data)
    }

    private fun isHttpOrHttps(uri: Uri): Boolean {
        val scheme = uri.scheme ?: return false
        return scheme == "http" || scheme == "https"
    }
}
