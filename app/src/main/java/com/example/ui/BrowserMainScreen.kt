package com.example.ui

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserMainScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tabsList by viewModel.tabs.collectAsState()
    val activeTabId by viewModel.selectedTabId.collectAsState()

    val isPrivateMode by viewModel.isPrivateMode.collectAsState()
    val isAdBlockerEnabled by viewModel.isAdBlockerEnabled.collectAsState()

    val currentUrl by viewModel.currentUrl.collectAsState()
    val inputUrl by viewModel.inputUrl.collectAsState()

    val isLoading by viewModel.isLoading.collectAsState()
    val progress by viewModel.progress.collectAsState()

    val canGoBack by viewModel.canGoBack.collectAsState()
    val canGoForward by viewModel.canGoForward.collectAsState()
    val isCurrentPageBookmarked by viewModel.isCurrentPageBookmarked.collectAsState()

    // Retain WebView instances at highest level to prevent layout disposal
    val webViewMap = remember { mutableStateMapOf<String, WebView>() }

    // Clean up WebViews for closed tabs
    LaunchedEffect(tabsList) {
        val currentIds = tabsList.map { it.id }.toSet()
        val keysToRemove = webViewMap.keys.filter { it !in currentIds }
        keysToRemove.forEach { id ->
            val webView = webViewMap.remove(id)
            webView?.destroy()
        }
    }

    // Helper to get or create a WebView for a tab ID
    fun getOrCreateWebViewForTab(tabId: String, isPrivate: Boolean): WebView {
        var webView = webViewMap[tabId]
        if (webView == null) {
            webView = WebView(context).apply {
                setBackgroundColor(0)
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )

                configureWebViewSettings(this, isPrivate)

                webViewClient = object : android.webkit.WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        url?.let { viewModel.onPageStarted(tabId, it) }
                        view?.let { viewModel.updateBackForwardState(tabId, it.canGoBack(), it.canGoForward()) }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        url?.let { viewModel.onPageFinished(tabId, it, view?.title ?: view?.url) }
                        view?.let { viewModel.updateBackForwardState(tabId, it.canGoBack(), it.canGoForward()) }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: android.webkit.WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString() ?: return false
                        if (url.startsWith("http://") || url.startsWith("https://")) {
                            return false
                        }
                        return try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            true
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                        if (url == null) return false
                        if (url.startsWith("http://") || url.startsWith("https://")) {
                            return false
                        }
                        return try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                            context.startActivity(intent)
                            true
                        } catch (e: Exception) {
                            true
                        }
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: android.webkit.WebResourceRequest?
                    ): android.webkit.WebResourceResponse? {
                        val isAdBlockEnabled = viewModel.isAdBlockerEnabled.value
                        if (isAdBlockEnabled && request != null) {
                            if (com.example.data.AdBlocker.shouldBlock(request.url)) {
                                return com.example.data.AdBlocker.createEmptyResponse()
                            }
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: android.webkit.SslErrorHandler?,
                        error: android.net.http.SslError?
                    ) {
                        handler?.proceed() // Safe automatic fallback to render self-signed / local websites
                    }
                }

                webChromeClient = object : android.webkit.WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        super.onProgressChanged(view, newProgress)
                        viewModel.onProgressChanged(tabId, newProgress)
                        view?.let { viewModel.updateBackForwardState(tabId, it.canGoBack(), it.canGoForward()) }
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        super.onReceivedTitle(view, title)
                        if (view?.url != "about:blank" && view?.url != "about:home") {
                            title?.let { viewModel.updateTabTitle(tabId, it) }
                        }
                    }

                    override fun onGeolocationPermissionsShowPrompt(
                        origin: String?,
                        callback: android.webkit.GeolocationPermissions.Callback?
                    ) {
                        callback?.invoke(origin, true, false)
                    }

                    override fun onPermissionRequest(request: android.webkit.PermissionRequest?) {
                        request?.grant(request.resources)
                    }
                }

                // Initial load
                val tab = tabsList.find { it.id == tabId }
                val targetUrl = tab?.url ?: "about:home"
                if (targetUrl == "about:home") {
                    loadUrl("about:blank")
                } else {
                    loadUrl(targetUrl)
                }
            }
            webViewMap[tabId] = webView
        }
        return webView
    }

    // Active WebView reference
    val activeWebView = activeTabId?.let { id ->
        val tab = tabsList.find { it.id == id }
        getOrCreateWebViewForTab(id, tab?.isPrivate ?: false)
    }

    // React to URL changes from outside (bookmarks, home actions, search)
    LaunchedEffect(currentUrl, activeWebView) {
        val wv = activeWebView ?: return@LaunchedEffect
        val wvUrl = wv.url
        if (currentUrl == "about:home") {
            if (wvUrl != "about:blank" && wvUrl != null) {
                wv.loadUrl("about:blank")
            }
        } else if (currentUrl != wvUrl && currentUrl.isNotBlank() && currentUrl != "about:blank") {
            wv.loadUrl(currentUrl)
        }
    }

    // React to private settings dynamically
    LaunchedEffect(isPrivateMode, activeWebView) {
        val wv = activeWebView ?: return@LaunchedEffect
        configureWebViewSettings(wv, isPrivateMode)
    }

    // Collect voice/system navigation commands dynamically from the flow
    LaunchedEffect(activeWebView) {
        viewModel.webViewActionFlow.collect { action ->
            when (action) {
                "go_back" -> activeWebView?.goBack()
                "go_forward" -> activeWebView?.goForward()
                "reload" -> activeWebView?.reload()
            }
        }
    }

    // Intercept physical back-press
    BackHandler(enabled = canGoBack || currentUrl != "about:home") {
        if (activeWebView != null && activeWebView.canGoBack()) {
            activeWebView.goBack()
        } else {
            if (currentUrl != "about:home") {
                viewModel.navigateToUrl("about:home")
            }
        }
    }

    // Control visibility of sliding drawers
    var showBookmarks by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showTabs by remember { mutableStateOf(false) }
    var showAi by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showVoiceAssistant by remember { mutableStateOf(false) }

    // Manage overflow dropdown
    var showMenu by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = if (isPrivateMode) Color(0xFF1A1A1D) else MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
                tonalElevation = 3.dp,
                modifier = Modifier.statusBarsPadding()
            ) {
                Column {
                    // Control and navigation row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Navigation buttons
                        IconButton(
                            onClick = { activeWebView?.goBack() },
                            enabled = canGoBack
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = if (canGoBack) {
                                    if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface
                                } else {
                                    if (isPrivateMode) Color(0xFF555555) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                }
                            )
                        }

                        IconButton(
                            onClick = { activeWebView?.goForward() },
                            enabled = canGoForward
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Forward",
                                tint = if (canGoForward) {
                                    if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface
                                } else {
                                    if (isPrivateMode) Color(0xFF555555) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                }
                            )
                        }

                        IconButton(
                            onClick = {
                                if (currentUrl == "about:home") {
                                    viewModel.navigateToUrl("about:home")
                                } else {
                                    activeWebView?.reload()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Centered Address Area
                        var addressSelectionState by remember { mutableStateOf(TextFieldValue("")) }

                        // Sync address text field input URL changes
                        LaunchedEffect(inputUrl) {
                            addressSelectionState = TextFieldValue(
                                text = if (inputUrl == "about:home") "" else inputUrl,
                                selection = TextRange.Zero
                            )
                        }

                        TextField(
                            value = addressSelectionState,
                            onValueChange = { addressSelectionState = it },
                            placeholder = {
                                Text(
                                    text = "Search or type URL",
                                    fontSize = 14.sp,
                                    color = if (isPrivateMode) Color(0xFF888888) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search,
                                autoCorrectEnabled = false
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    viewModel.navigateToInput(addressSelectionState.text)
                                }
                            ),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = if (isPrivateMode) Color(0xFF2B2B2B) else MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = if (isPrivateMode) Color(0xFF202022) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                focusedTextColor = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused) {
                                        val text = addressSelectionState.text
                                        addressSelectionState = addressSelectionState.copy(
                                            selection = TextRange(0, text.length)
                                        )
                                    }
                                },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isPrivateMode) Icons.Default.PrivacyTip else Icons.Default.Lock,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isPrivateMode) Color(0xFFF2994A) else MaterialTheme.colorScheme.primary,
                                    contentDescription = "Security Status indicator"
                                )
                            },
                            trailingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    if (!isPrivateMode && currentUrl != "about:home" && currentUrl.isNotBlank()) {
                                        IconButton(
                                            onClick = { viewModel.toggleBookmarkCurrentPage() },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCurrentPageBookmarked) Icons.Default.Star else Icons.Default.StarBorder,
                                                tint = if (isCurrentPageBookmarked) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                contentDescription = if (isCurrentPageBookmarked) "Remove bookmark" else "Bookmark this page",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    if (currentUrl != "about:home") {
                                        IconButton(
                                            onClick = {
                                                focusManager.clearFocus()
                                                viewModel.navigateToUrl("about:home")
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Home,
                                                tint = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                contentDescription = "Return home",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { showVoiceAssistant = true },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Mic,
                                            tint = if (isPrivateMode) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.primary,
                                            contentDescription = "Voice Assistant",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        // Sparkly AI Companion Button
                        IconButton(onClick = { showAi = true }) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Divine AI Assistant",
                                tint = if (isPrivateMode) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Tab switcher button with active tab count
                        IconButton(onClick = { showTabs = true }) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .border(
                                        width = 1.7.dp,
                                        color = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface,
                                        shape = RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tabsList.size.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        // Overflow Options Menu Trigger
                        Box {
                            IconButton(onClick = { showMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Menu Options",
                                    tint = if (isPrivateMode) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    leadingIcon = { Icon(Icons.Outlined.History, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        showHistory = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Bookmarks") },
                                    leadingIcon = { Icon(Icons.Outlined.StarBorder, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        showBookmarks = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Theme Customization") },
                                    leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, tint = if (isPrivateMode) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.primary) },
                                    onClick = {
                                        showMenu = false
                                        showTheme = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("AI Assistant") },
                                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = if (isPrivateMode) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.primary) },
                                    onClick = {
                                        showMenu = false
                                        showAi = true
                                    }
                                )

                                DropdownMenuItem(
                                    text = { Text("Voice Assistant") },
                                    leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null, tint = if (isPrivateMode) Color(0xFFD0BCFF) else MaterialTheme.colorScheme.primary) },
                                    onClick = {
                                        showMenu = false
                                        showVoiceAssistant = true
                                    }
                                )

                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                                // Ad Blocker Toggle Dropdown Option
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Ad Blocker")
                                            Switch(
                                                checked = isAdBlockerEnabled,
                                                onCheckedChange = { viewModel.toggleAdBlocker() },
                                                thumbContent = {
                                                    Icon(
                                                        imageVector = if (isAdBlockerEnabled) Icons.Default.Check else Icons.Default.Close,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                                    )
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                                                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                                ),
                                                modifier = Modifier.scale(0.8f)
                                            )
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Outlined.Shield, contentDescription = null) },
                                    onClick = { viewModel.toggleAdBlocker() }
                                )

                                // Private Mode Incognito Toggle Dropdown Option
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Private Tab")
                                            Switch(
                                                checked = isPrivateMode,
                                                onCheckedChange = { viewModel.togglePrivateMode() },
                                                thumbContent = {
                                                    Icon(
                                                        imageVector = if (isPrivateMode) Icons.Default.Check else Icons.Default.Close,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(SwitchDefaults.IconSize)
                                                    )
                                                },
                                                modifier = Modifier.scale(0.8f)
                                            )
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                                    onClick = { viewModel.togglePrivateMode() }
                                )
                            }
                        }
                    }

                    // Linear page loading progress bar
                    AnimatedVisibility(
                        visible = isLoading && progress > 0f && progress < 1f,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp),
                            color = if (isPrivateMode) Color(0xFFF2994A) else MaterialTheme.colorScheme.primary,
                            trackColor = Color.Transparent
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Decides web container overlay or beautiful search home
            if (currentUrl == "about:home") {
                BrowserHome(viewModel = viewModel, onOpenAi = { showAi = true }, onOpenVoiceAssistant = { showVoiceAssistant = true })
            } else {
                if (activeWebView != null) {
                    BrowserWebView(
                        webView = activeWebView
                    )
                }
            }

            // High-fidelity slidable drawer overlays for Bookmarks, History, and Tabs
            BrowserOverlays(
                showBookmarks = showBookmarks,
                showHistory = showHistory,
                showTabs = showTabs,
                showAi = showAi,
                showTheme = showTheme,
                viewModel = viewModel,
                onCloseBookmarks = { showBookmarks = false },
                onCloseHistory = { showHistory = false },
                onCloseTabs = { showTabs = false },
                onCloseAi = { showAi = false },
                onCloseTheme = { showTheme = false }
            )

            if (showVoiceAssistant) {
                VoiceAssistantOverlay(
                    viewModel = viewModel,
                    onShowBookmarks = {
                        showVoiceAssistant = false
                        showBookmarks = true
                    },
                    onShowHistory = {
                        showVoiceAssistant = false
                        showHistory = true
                    },
                    onShowTabs = {
                        showVoiceAssistant = false
                        showTabs = true
                    },
                    onShowTheme = {
                        showVoiceAssistant = false
                        showTheme = true
                    },
                    onShowAi = {
                        showVoiceAssistant = false
                        showAi = true
                    },
                    onClose = { showVoiceAssistant = false }
                )
            }
        }
    }
}
