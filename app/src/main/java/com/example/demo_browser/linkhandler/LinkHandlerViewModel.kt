package com.example.demo_browser.linkhandler

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface LinkUiState {
    data object Home : LinkUiState

    data class Checking(val url: String) : LinkUiState

    data class ScamReport(val url: String, val matchedKeywords: List<String>) : LinkUiState
}

sealed interface LinkEffect {
    data class OpenBrowserChooser(val uri: Uri) : LinkEffect
}

class LinkHandlerViewModel : ViewModel() {

    private val _state = MutableStateFlow<LinkUiState>(LinkUiState.Home)
    val state = _state.asStateFlow()

    private val _effects = Channel<LinkEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var handleJob: Job? = null

    fun handleIncomingLink(uri: Uri) {
        handleJob?.cancel()
        _state.value = LinkUiState.Checking(uri.toString())
        handleJob = viewModelScope.launch {
            delay(CHECKING_DELAY_MS)
            val matched = findDemoScamMatches(uri.toString())
            if (matched.isNotEmpty()) {
                _state.value = LinkUiState.ScamReport(uri.toString(), matched)
            } else {
                _effects.send(LinkEffect.OpenBrowserChooser(uri))
            }
        }
    }

    companion object {
        private const val CHECKING_DELAY_MS = 400L
    }
}
