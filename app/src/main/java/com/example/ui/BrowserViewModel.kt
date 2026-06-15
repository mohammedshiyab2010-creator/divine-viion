package com.example.ui

import android.content.Context
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Bookmark
import com.example.data.BrowserDatabase
import com.example.data.BrowserRepository
import com.example.data.HistoryEntry
import com.example.ui.theme.AppTheme
import com.example.ui.theme.AppIcon
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.UUID

data class TabInfo(
    val id: String,
    val url: String = "about:home",
    val inputUrl: String = "",
    val title: String = "Start Page",
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isPrivate: Boolean = false
)

class BrowserViewModel(private val repository: BrowserRepository) : ViewModel() {

    // Central state for all open tabs
    val tabs = MutableStateFlow<List<TabInfo>>(emptyList())
    val selectedTabId = MutableStateFlow<String?>(null)

    // Dynamic app theme and customizable icon flows
    val currentTheme = MutableStateFlow(AppTheme.COSMIC_DARK)
    val currentIcon = MutableStateFlow(AppIcon.DEFAULT)

    val webViewActionFlow = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 8)

    fun triggerWebViewAction(action: String) {
        viewModelScope.launch {
            webViewActionFlow.emit(action)
        }
    }

    fun initThemeAndIcon(context: Context) {
        val prefs = context.getSharedPreferences("divine_browser_prefs", Context.MODE_PRIVATE)
        val savedThemeId = prefs.getString("selected_theme", AppTheme.COSMIC_DARK.id)
        val savedIconId = prefs.getString("selected_icon", AppIcon.DEFAULT.id)
        
        currentTheme.value = AppTheme.values().find { it.id == savedThemeId } ?: AppTheme.COSMIC_DARK
        currentIcon.value = AppIcon.values().find { it.id == savedIconId } ?: AppIcon.DEFAULT
    }

    fun selectTheme(context: Context, theme: AppTheme) {
        currentTheme.value = theme
        context.getSharedPreferences("divine_browser_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("selected_theme", theme.id)
            .apply()
    }

    fun selectIcon(context: Context, appIcon: AppIcon) {
        currentIcon.value = appIcon
        context.getSharedPreferences("divine_browser_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("selected_icon", appIcon.id)
            .apply()

        // Enable matching activity-alias launcher:
        val packageManager = context.packageManager
        
        val components = mapOf(
            AppIcon.DEFAULT to "com.example.SplashActivity",
            AppIcon.PURPLE to "com.example.SplashActivityPurple",
            AppIcon.GOLD to "com.example.SplashActivityGold",
            AppIcon.EMERALD to "com.example.SplashActivityEmerald"
        )

        components.forEach { (icon, className) ->
            val componentName = android.content.ComponentName(context, className)
            val state = if (icon == appIcon) {
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            try {
                packageManager.setComponentEnabledSetting(
                    componentName,
                    state,
                    android.content.pm.PackageManager.DONT_KILL_APP
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Derived reactive flows for the selected tab
    val selectedTab: StateFlow<TabInfo?> = combine(tabs, selectedTabId) { list, id ->
        list.find { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentUrl: StateFlow<String> = selectedTab.map { it?.url ?: "about:home" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "about:home")

    val inputUrl: StateFlow<String> = selectedTab.map { it?.inputUrl ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val pageTitle: StateFlow<String> = selectedTab.map { it?.title ?: "Start Page" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Start Page")

    val isLoading: StateFlow<Boolean> = selectedTab.map { it?.isLoading ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val progress: StateFlow<Float> = selectedTab.map { it?.progress ?: 0f }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    val canGoBack: StateFlow<Boolean> = selectedTab.map { it?.canGoBack ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val canGoForward: StateFlow<Boolean> = selectedTab.map { it?.canGoForward ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isPrivateMode: StateFlow<Boolean> = selectedTab.map { it?.isPrivate ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isAdBlockerEnabled = MutableStateFlow(true)

    // Last regular URL to restore when returning from private browsing (legacy fallback check)
    private var lastRegularUrl = "about:home"

    // Flows for Bookmarks and History
    val bookmarksList: StateFlow<List<Bookmark>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyList: StateFlow<List<HistoryEntry>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tracks if current page is bookmarked
    val isCurrentPageBookmarked: StateFlow<Boolean> = combine(currentUrl, bookmarksList) { url, bookmarks ->
        bookmarks.any { it.url == url }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // --- Daily and Anime News Feature State + Anime Hub Persistence ---
    enum class NewsTab { ANIME, DAILY }
    val activeNewsTab = MutableStateFlow(NewsTab.ANIME)
    val animeNewsList = MutableStateFlow<List<com.example.data.JikanAnime>>(emptyList())
    val dailyNewsList = MutableStateFlow<List<com.example.data.OkSurfNewsItem>>(emptyList())
    val isNewsLoading = MutableStateFlow(false)
    val newsErrorState = MutableStateFlow<String?>(null)

    // Expanded Anime Hub States
    val topAnimeList = MutableStateFlow<List<com.example.data.JikanAnime>>(emptyList())
    val scheduleAnimeList = MutableStateFlow<List<com.example.data.JikanAnime>>(emptyList())
    val searchAnimeList = MutableStateFlow<List<com.example.data.JikanAnime>>(emptyList())
    val animeSearchQuery = MutableStateFlow("")
    val selectedScheduleDay = MutableStateFlow("monday") // monday, tuesday, wednesday, thursday, friday, saturday, sunday
    val isAnimeActionLoading = MutableStateFlow(false)

    // Room persistence watchlist flow mapping
    val watchlistAnime = repository.allTrackers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun setNewsTab(tab: NewsTab) {
        activeNewsTab.value = tab
    }

    fun setScheduleDay(day: String) {
        selectedScheduleDay.value = day
        fetchSchedule(day)
    }

    fun fetchSchedule(day: String) {
        viewModelScope.launch {
            try {
                val response = com.example.data.NewsClient.jikanApi.getAnimeSchedule(day)
                scheduleAnimeList.value = response.data ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun searchAnime(query: String) {
        animeSearchQuery.value = query
        if (query.trim().isBlank()) {
            searchAnimeList.value = emptyList()
            return
        }
        viewModelScope.launch {
            isAnimeActionLoading.value = true
            try {
                val response = com.example.data.NewsClient.jikanApi.searchAnime(query)
                searchAnimeList.value = response.data ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isAnimeActionLoading.value = false
            }
        }
    }

    fun fetchTopAnime() {
        viewModelScope.launch {
            try {
                val response = com.example.data.NewsClient.jikanApi.getTopAnime()
                topAnimeList.value = response.data ?: emptyList()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleWatchlist(anime: com.example.data.JikanAnime, status: String = "Plan to Watch") {
        viewModelScope.launch {
            val existing = watchlistAnime.value.find { it.malId == anime.mal_id }
            if (existing != null) {
                repository.deleteTracker(existing)
            } else {
                val img = anime.images?.jpg?.large_image_url ?: anime.images?.jpg?.image_url ?: anime.images?.webp?.image_url
                repository.insertTracker(com.example.data.AnimeTracker(
                    malId = anime.mal_id,
                    title = anime.title,
                    imageUrl = img,
                    score = anime.score,
                    trackerStatus = status,
                    userNotes = ""
                ))
            }
        }
    }

    fun updateWatchlistNotes(malId: Int, notes: String, status: String) {
        viewModelScope.launch {
            val existing = watchlistAnime.value.find { it.malId == malId } ?: return@launch
            repository.insertTracker(existing.copy(userNotes = notes, trackerStatus = status))
        }
    }

    fun removeFromWatchlist(malId: Int) {
        viewModelScope.launch {
            val existing = watchlistAnime.value.find { it.malId == malId } ?: return@launch
            repository.deleteTracker(existing)
        }
    }

    fun fetchNews() {
        viewModelScope.launch {
            isNewsLoading.value = true
            newsErrorState.value = null
            try {
                // Fetch current season anime for anime updates/news
                val jikanResponse = com.example.data.NewsClient.jikanApi.getCurrentSeasonAnime()
                animeNewsList.value = jikanResponse.data ?: emptyList()
                
                // Fetch standard daily tech news
                val surfResponse = com.example.data.NewsClient.okSurfApi.getNewsFeed()
                // Combine key categories for rich daily updates
                val aggregatedNews = mutableListOf<com.example.data.OkSurfNewsItem>()
                surfResponse.Technology?.let { aggregatedNews.addAll(it.take(15)) }
                surfResponse.Entertainment?.let { aggregatedNews.addAll(it.take(10)) }
                surfResponse.World?.let { aggregatedNews.addAll(it.take(10)) }
                
                dailyNewsList.value = aggregatedNews.shuffled()
            } catch (e: Exception) {
                e.printStackTrace()
                newsErrorState.value = "Failed to update latest feeds: ${e.localizedMessage ?: "Connection error"}"
            } finally {
                isNewsLoading.value = false
            }
        }
    }

    init {
        // Initialize with one default tab
        createNewTab(url = "about:home", isPrivate = false)
        fetchNews()
        fetchSchedule("monday")
        fetchTopAnime()
    }

    fun createNewTab(url: String = "about:home", isPrivate: Boolean = false): String {
        val newId = UUID.randomUUID().toString()
        val newTab = TabInfo(
            id = newId,
            url = url,
            inputUrl = if (url == "about:home") "" else url,
            isPrivate = isPrivate
        )
        tabs.value = tabs.value + newTab
        selectedTabId.value = newId
        return newId
    }

    fun selectTab(tabId: String) {
        if (tabs.value.any { it.id == tabId }) {
            selectedTabId.value = tabId
        }
    }

    fun closeTab(tabId: String) {
        val tabList = tabs.value
        val tabToClose = tabList.find { it.id == tabId } ?: return

        val currentSelectedId = selectedTabId.value
        var newSelectedIndex = -1
        if (tabId == currentSelectedId) {
            val currentIndex = tabList.indexOfFirst { it.id == tabId }
            newSelectedIndex = if (currentIndex > 0) {
                currentIndex - 1
            } else if (tabList.size > 1) {
                1
            } else {
                -1
            }
        }

        if (tabToClose.isPrivate) {
            val remainingPrivateTabs = tabList.filter { it.id != tabId && it.isPrivate }
            if (remainingPrivateTabs.isEmpty()) {
                clearPrivateBrowsingSessionData()
            }
        }

        val newList = tabList.filter { it.id != tabId }
        if (newList.isEmpty()) {
            val defaultId = UUID.randomUUID().toString()
            tabs.value = listOf(TabInfo(id = defaultId))
            selectedTabId.value = defaultId
        } else {
            tabs.value = newList
            if (newSelectedIndex != -1) {
                selectedTabId.value = newList[if (newSelectedIndex >= newList.size) newList.size - 1 else newSelectedIndex].id
            }
        }
    }

    fun onUrlInputChanged(newInput: String) {
        updateSelectedTab { it.copy(inputUrl = newInput) }
    }

    fun navigateToInput(input: String) {
        if (input.isBlank()) return
        val formatted = formatUrlOrSearch(input)
        updateSelectedTab { it.copy(url = formatted, inputUrl = formatted) }
    }

    fun navigateToUrl(url: String) {
        updateSelectedTab {
            it.copy(
                url = url,
                inputUrl = if (url == "about:home") "" else url
            )
        }
    }

    fun togglePrivateMode() {
        val currentId = selectedTabId.value ?: return
        val isPrivateNow = isPrivateMode.value
        if (isPrivateNow) {
            val otherPrivateTabs = tabs.value.filter { it.id != currentId && it.isPrivate }
            if (otherPrivateTabs.isEmpty()) {
                clearPrivateBrowsingSessionData()
            }
        }
        updateSelectedTab { tab ->
            tab.copy(isPrivate = !tab.isPrivate)
        }
    }

    fun toggleAdBlocker() {
        isAdBlockerEnabled.value = !isAdBlockerEnabled.value
    }

    fun clearPrivateBrowsingSessionData() {
        // Clear Cookies
        val cookieManager = CookieManager.getInstance()
        cookieManager.removeAllCookies(null)
        cookieManager.flush()

        // Clear WebStorage (localStorage, etc.)
        WebStorage.getInstance().deleteAllData()
    }

    fun toggleBookmarkCurrentPage() {
        if (isPrivateMode.value) return // Disabled in incognito

        val url = currentUrl.value
        if (url == "about:home" || url.isBlank()) return

        viewModelScope.launch {
            if (isCurrentPageBookmarked.value) {
                repository.removeBookmark(url)
            } else {
                val title = pageTitle.value.ifBlank { url }
                repository.addBookmark(title, url)
            }
        }
    }

    fun removeBookmark(url: String) {
        viewModelScope.launch {
            repository.removeBookmark(url)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteHistory(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // Callbacks from WebViews
    fun onPageStarted(tabId: String, url: String) {
        updateTabById(tabId) {
            it.copy(
                isLoading = true,
                progress = 0f,
                url = url,
                inputUrl = if (url == "about:blank" || url == "about:home") "" else url
            )
        }
    }

    fun onPageFinished(tabId: String, url: String, title: String?) {
        updateTabById(tabId) { tab ->
            if (url != "about:blank" && url != "about:home") {
                val resolvedTitle = title ?: url
                // Record history ONLY if regular tab
                if (!tab.isPrivate) {
                    viewModelScope.launch {
                        repository.insertHistory(resolvedTitle, url)
                    }
                }
                tab.copy(
                    isLoading = false,
                    progress = 0f,
                    title = resolvedTitle
                )
            } else {
                tab.copy(
                    isLoading = false,
                    progress = 0f,
                    title = "Start Page"
                )
            }
        }
    }

    fun onProgressChanged(tabId: String, newProgress: Int) {
        updateTabById(tabId) { it.copy(progress = newProgress / 100f) }
    }

    fun updateBackForwardState(tabId: String, canBack: Boolean, canForward: Boolean) {
        updateTabById(tabId) {
            it.copy(
                canGoBack = canBack,
                canGoForward = canForward
            )
        }
    }

    fun updateTabTitle(tabId: String, title: String) {
        updateTabById(tabId) { it.copy(title = title) }
    }

    private fun updateSelectedTab(transform: (TabInfo) -> TabInfo) {
        val currentId = selectedTabId.value ?: return
        updateTabById(currentId, transform)
    }

    private fun updateTabById(tabId: String, transform: (TabInfo) -> TabInfo) {
        tabs.value = tabs.value.map { tab ->
            if (tab.id == tabId) transform(tab) else tab
        }
    }

    private fun formatUrlOrSearch(input: String): String {
        val trimmed = input.trim()

        val hasSchema = trimmed.startsWith("http://", ignoreCase = true) ||
                        trimmed.startsWith("https://", ignoreCase = true) ||
                        trimmed.startsWith("file://", ignoreCase = true) ||
                        trimmed.startsWith("about:", ignoreCase = true)

        if (hasSchema) return trimmed

        val hasDotNoSpace = trimmed.contains(".") && !trimmed.contains(" ")
        if (hasDotNoSpace) {
            return "https://$trimmed"
        }

        val query = try {
            URLEncoder.encode(trimmed, "UTF-8")
        } catch (e: Exception) {
            trimmed
        }
        return "https://www.google.com/search?q=$query"
    }

    // --- Divine AI Mode Chat Properties ---
    data class AiMessage(
        val isUser: Boolean,
        val text: String,
        val timestamp: Long = System.currentTimeMillis()
    )

    val aiMessages = MutableStateFlow<List<AiMessage>>(listOf(
        AiMessage(isUser = false, text = "Hello! I am your **Divine AI Companion**. Ask me anything, or let me assist you with summarizing web pages as you explore!")
    ))
    val isAiLoading = MutableStateFlow(false)
    val aiError = MutableStateFlow<String?>(null)

    fun sendAiMessage(messageText: String) {
        val trimmed = messageText.trim()
        if (trimmed.isEmpty()) return

        val userMessage = AiMessage(isUser = true, text = trimmed)
        aiMessages.value = aiMessages.value + userMessage
        isAiLoading.value = true
        aiError.value = null

        viewModelScope.launch {
            try {
                // Compile the full conversational contents for context awareness
                val contentsList = aiMessages.value.map { msg ->
                    com.example.data.GeminiContent(
                        parts = listOf(com.example.data.GeminiPart(text = msg.text)),
                        role = if (msg.isUser) "user" else "model"
                    )
                }

                val systemInst = com.example.data.GeminiContent(
                    parts = listOf(com.example.data.GeminiPart(
                        text = "You are the Divine AI Companion integrated inside Divine Browser. " +
                               "Provide clear, conversational, helpful responses. Support basic markdown like bullet points, " +
                               "bold text, or simple code blocks if needed. Avoid extreme length; be highly readable."
                    ))
                )

                val request = com.example.data.GeminiRequest(
                    contents = contentsList,
                    systemInstruction = systemInst
                )

                val response = com.example.data.GeminiApiClient.service.generateContent(
                    apiKey = com.example.data.GeminiApiClient.getApiKey(),
                    request = request
                )

                val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (replyText != null) {
                    aiMessages.value = aiMessages.value + AiMessage(isUser = false, text = replyText)
                } else {
                    aiError.value = "Empty response from AI engine."
                }
            } catch (e: Exception) {
                aiError.value = "Companion issue: ${e.localizedMessage ?: "Network error"}"
            } finally {
                isAiLoading.value = false
            }
        }
    }

    fun askAiToSummarizeWebpage() {
        val currentTab = selectedTab.value ?: return
        val url = currentTab.url
        val title = currentTab.title

        if (url == "about:home" || url.isBlank() || url.startsWith("about:")) {
            aiMessages.value = aiMessages.value + AiMessage(
                isUser = true,
                text = "Please summarize this start page."
            )
            aiMessages.value = aiMessages.value + AiMessage(
                isUser = false,
                text = "This is your starting page with quick access links. Let me know when you visit a webpage and I'll summarize its details!"
            )
            return
        }

        val requestPrompt = "Summarize the webpage titled \"$title\" ($url) and explain its core topic in a clean, user-friendly breakdown."

        val userPromptMessage = AiMessage(isUser = true, text = "Summarize: \"$title\"")
        aiMessages.value = aiMessages.value + userPromptMessage
        isAiLoading.value = true
        aiError.value = null

        viewModelScope.launch {
            try {
                val systemInst = com.example.data.GeminiContent(
                    parts = listOf(com.example.data.GeminiPart(
                        text = "You are the Divine AI Companion. Explain or summarize websites cleanly using simple structured bullets."
                    ))
                )

                val request = com.example.data.GeminiRequest(
                    contents = listOf(
                        com.example.data.GeminiContent(
                            parts = listOf(com.example.data.GeminiPart(text = requestPrompt)),
                            role = "user"
                        )
                    ),
                    systemInstruction = systemInst
                )

                val response = com.example.data.GeminiApiClient.service.generateContent(
                    apiKey = com.example.data.GeminiApiClient.getApiKey(),
                    request = request
                )

                val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (replyText != null) {
                    aiMessages.value = aiMessages.value + AiMessage(isUser = false, text = replyText)
                } else {
                    aiError.value = "Failed to summarize page."
                }
            } catch (e: Exception) {
                aiError.value = "Summarization query failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                isAiLoading.value = false
            }
        }
    }

    fun clearAiChat() {
        aiMessages.value = listOf(
            AiMessage(isUser = false, text = "Hello! I am your **Divine AI Companion**. Chat with me or summarize web pages as you explore!")
        )
        aiError.value = null
    }

    class Factory(private val repository: BrowserRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BrowserViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return BrowserViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
