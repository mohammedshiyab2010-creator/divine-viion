package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

// Quick Links
data class QuickLink(val title: String, val url: String, val icon: ImageVector, val color: Color)

private val listQuickLinks = listOf(
    QuickLink("Google", "https://www.google.com", Icons.Default.Search, Color(0xFF4285F4)),
    QuickLink("YouTube", "https://www.youtube.com", Icons.Default.PlayArrow, Color(0xFFFF0000)),
    QuickLink("GitHub", "https://www.github.com", Icons.Default.Code, Color(0xFF24292E)),
    QuickLink("Wikipedia", "https://en.wikipedia.org", Icons.Default.MenuBook, Color(0xFF6C757D)),
    QuickLink("Reddit", "https://www.reddit.com", Icons.Default.Forum, Color(0xFFFF4500)),
    QuickLink("Stack Overflow", "https://stackoverflow.com", Icons.Default.Help, Color(0xFFF48024))
)

@Composable
fun BrowserHome(
    viewModel: BrowserViewModel,
    onOpenAi: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPrivateMode by viewModel.isPrivateMode.collectAsState()
    val currentIcon by viewModel.currentIcon.collectAsState()
    val focusManager = LocalFocusManager.current
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(enabled = true, onClick = { focusManager.clearFocus() }) // Clear search focus on empty click
    ) {
        // High-fidelity futuristic background with cascading lights and 3D digital wireframe terrain
        Image(
            painter = painterResource(id = R.drawable.home_background_1781502232395),
            contentDescription = "Home screen background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay scrim gradient for outstanding text contrast and depth integration
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isPrivateMode) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xDC1A1230), // 86% deep dark purple-incognito charcoal
                                Color(0xF4120D1F)  // 96% deep cosmic black
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x55010614), // 33% dark space overlay at top
                                Color(0xCD030816)  // 80% rich dark obsidian at bottom
                            )
                        )
                    }
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(56.dp))
            
            if (isPrivateMode) {
                PrivateHomeHeader()
            } else {
                RegularHomeHeader(currentIcon = currentIcon)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Embedded search bar card
            SearchCard(viewModel, onOpenVoiceAssistant)

            Spacer(modifier = Modifier.height(16.dp))

            // Embedded Divine AI Action Widget Card
            AiHomeWidget(onClick = onOpenAi)

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Links Grid Section
            Text(
                text = "Quick Links",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isPrivateMode) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            val chunkedLinks = listQuickLinks.chunked(3)
            chunkedLinks.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { link ->
                        Box(modifier = Modifier.weight(1f)) {
                            QuickLinkItem(link = link, isPrivate = isPrivateMode) {
                                focusManager.clearFocus()
                                viewModel.navigateToUrl(link.url)
                            }
                        }
                    }
                    if (rowItems.size < 3) {
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            
            if (isPrivateMode) {
                Spacer(modifier = Modifier.height(24.dp))
                PrivateWarningSection()
            }
            
            Spacer(modifier = Modifier.height(20.dp))

            // Gaming-centric GX corner containing Jikan seasonals and Tech news feeds
            GxCornerWidget(viewModel = viewModel)

            Spacer(modifier = Modifier.height(28.dp))
            
            // Elegant Creator Signature Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = "Code badge",
                        tint = Color(0xFFD0BCFF).copy(alpha = 0.5f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Divine Web Engine v1.5",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Crafted with ♥ by Mohammed Shiyab",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF9E80F9).copy(alpha = 0.65f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RegularHomeHeader(currentIcon: com.example.ui.theme.AppIcon) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = currentIcon.drawableResId),
            contentDescription = "Divine Browser Logo",
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Divine Browser",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Fast, clean, and secure surfing",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun PrivateHomeHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF3C3F41), Color(0xFF2B2B2B))
                    ),
                    shape = CircleShape
                )
                .border(2.dp, Color(0xFFF2994A), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PrivacyTip,
                contentDescription = "Incognito Logo",
                tint = Color(0xFFF2994A),
                modifier = Modifier.size(38.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Private Browsing On",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Your browsing activities remain local and secure",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF9E9E9E)
        )
    }
}

@Composable
fun SearchCard(viewModel: BrowserViewModel, onOpenVoiceAssistant: () -> Unit) {
    var searchInput by remember { mutableStateOf("") }
    val isPrivateMode by viewModel.isPrivateMode.collectAsState()
    val focusManager = LocalFocusManager.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPrivateMode) Color(0xFF251F35) else Color(0xFF1E2025).copy(alpha = 0.82f)
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isPrivateMode) Color(0xFF4F378B).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = searchInput,
                onValueChange = { searchInput = it },
                placeholder = {
                    Text(
                        "Search Google or type URL",
                        color = if (isPrivateMode) Color(0xFF9E9DB5) else Color.White.copy(alpha = 0.5f)
                    )
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search icon",
                        tint = if (isPrivateMode) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.7f)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = onOpenVoiceAssistant) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Assistant",
                            tint = if (isPrivateMode) Color(0xFFD0BCFF) else Color.White.copy(alpha = 0.7f)
                        )
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            
            Button(
                onClick = {
                    if (searchInput.isNotBlank()) {
                        focusManager.clearFocus()
                        viewModel.navigateToInput(searchInput)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPrivateMode) Color(0xFF7A59DF) else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Go", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun QuickLinkItem(
    link: QuickLink,
    isPrivate: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    if (isPrivate) Color(0xFF2C2545) else Color(0xFF1E2025).copy(alpha = 0.6f),
                    shape = CircleShape
                )
                .border(
                    width = 1.dp,
                    color = if (isPrivate) Color(0xFFD0BCFF).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.12f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = link.icon,
                contentDescription = link.title,
                tint = if (isPrivate) Color(0xFFD0BCFF) else link.color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = link.title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PrivateWarningSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E20)),
        border = BorderStroke(1.dp, Color(0xFF2A2A2E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    tint = Color(0xFFF2994A),
                    contentDescription = "Shield"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Incognito Safeguards Active",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            val bulletColor = Color(0xFF9E9E9E)
            val textStyle = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFD1D1D6))
            
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row {
                    Text("• ", color = bulletColor)
                    Text("Browsing history and searches are never stored on this device.", style = textStyle)
                }
                Row {
                    Text("• ", color = bulletColor)
                    Text("Cookies, site cache, and local state are cleared on closing private mode.", style = textStyle)
                }
                Row {
                    Text("• ", color = bulletColor)
                    Text("Automatic ad blocking runs continuously to eliminate tracking scripts.", style = textStyle)
                }
                Row {
                    Text("• ", color = bulletColor)
                    Text("Form inputs and passwords will never be saved or auto-filled.", style = textStyle)
                }
            }
        }
    }
}

@Composable
fun AiHomeWidget(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF13112E)
        ),
        border = BorderStroke(1.2.dp, Brush.horizontalGradient(listOf(Color(0xFF6356E5), Color(0xFF9E43E5)))),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF6356E5), Color(0xFF9E43E5))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Divine AI Companion",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
                Text(
                    text = "Summarize pages, draft ideas, or chat instantly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun GxCornerWidget(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val activeTab by viewModel.activeNewsTab.collectAsState()
    val animeList by viewModel.animeNewsList.collectAsState()
    val dailyList by viewModel.dailyNewsList.collectAsState()
    val isLoading by viewModel.isNewsLoading.collectAsState()
    val errorMsg by viewModel.newsErrorState.collectAsState()
    val isPrivateMode by viewModel.isPrivateMode.collectAsState()

    var selectedDetailAnime by remember { mutableStateOf<com.example.data.JikanAnime?>(null) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPrivateMode) Color(0xFF1F1B2E) else Color(0xFF13131A)
        ),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF9E00FF), // Neon Purple
                    Color(0xFFFF007F)  // Neon Pink/Magenta
                )
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // GX Corner Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = "GX Corner Icon",
                        tint = Color(0xFFFF007F),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GX CORNER PORTAL",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                }
                
                IconButton(
                    onClick = { viewModel.fetchNews() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh Feeds",
                        tint = Color(0xFF9E00FF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tab toggler capsule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F0F12), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Anime Tab
                val isAnime = activeTab == BrowserViewModel.NewsTab.ANIME
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (isAnime) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF9E00FF), Color(0xFFFF007F))))
                            else Modifier
                        )
                        .clickable { viewModel.setNewsTab(BrowserViewModel.NewsTab.ANIME) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MovieFilter,
                            contentDescription = null,
                            tint = if (isAnime) Color.White else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Anime Center",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAnime) Color.White else Color.Gray
                        )
                    }
                }

                // Daily News Tab
                val isDaily = activeTab == BrowserViewModel.NewsTab.DAILY
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (isDaily) Modifier.background(Brush.horizontalGradient(listOf(Color(0xFF9E00FF), Color(0xFFFF007F))))
                            else Modifier
                        )
                        .clickable { viewModel.setNewsTab(BrowserViewModel.NewsTab.DAILY) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Feed,
                            contentDescription = null,
                            tint = if (isDaily) Color.White else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Daily News",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDaily) Color.White else Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // State render: Loading, Error or Content
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = Color(0xFF9E00FF),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Streaming GX Feed...",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            } else if (errorMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = Color(0xFFFF007F).copy(alpha = 0.6f),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = errorMsg ?: "Failed to connect",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            } else {
                when (activeTab) {
                    BrowserViewModel.NewsTab.ANIME -> {
                        AnimeDashboardSection(viewModel = viewModel) { anime ->
                            selectedDetailAnime = anime
                        }
                    }
                    BrowserViewModel.NewsTab.DAILY -> {
                        if (dailyList.isEmpty()) {
                            Text(
                                "No news found. Tap refresh to fetch.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            // Show first 6 tech news items
                            dailyList.take(6).forEach { item ->
                                DailyNewsCard(item = item) {
                                    viewModel.navigateToUrl(item.link)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail modal dialog
    if (selectedDetailAnime != null) {
        AnimeDetailDialog(
            anime = selectedDetailAnime!!,
            viewModel = viewModel,
            onDismiss = { selectedDetailAnime = null }
        )
    }
}

enum class AnimeSubTab(val displayName: String, val icon: ImageVector) {
    SEASONAL("Seasonal", Icons.Default.Movie),
    SCHEDULE("Calendar", Icons.Default.CalendarToday),
    CHARTS("Lookup", Icons.Default.Search),
    WATCHLIST("Trackers", Icons.Default.Bookmark)
}

@Composable
fun AnimeDashboardSection(
    viewModel: BrowserViewModel,
    onAnimeSelect: (com.example.data.JikanAnime) -> Unit
) {
    var selectedSubTab by remember { mutableStateOf(AnimeSubTab.SEASONAL) }
    val animeList by viewModel.animeNewsList.collectAsState()

    // Sub tabs horizontal strip
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        AnimeSubTab.values().forEach { sub ->
            val isSel = selectedSubTab == sub
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSel) Color(0xFF9E00FF).copy(alpha = 0.15f) else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (isSel) Color(0xFF9E00FF) else Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { selectedSubTab = sub }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = sub.icon,
                        contentDescription = null,
                        tint = if (isSel) Color(0xFFFF007F) else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sub.displayName,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) Color.White else Color.Gray
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Switch container for active sub category
    when (selectedSubTab) {
        AnimeSubTab.SEASONAL -> {
            if (animeList.isEmpty()) {
                Text(
                    "No releases found. Tap refresh to fetch.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                animeList.take(6).forEach { anime ->
                    AnimeReleaseCard(anime = anime) {
                        onAnimeSelect(anime)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
        AnimeSubTab.SCHEDULE -> {
            val days = listOf("monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday")
            val selectedDay by viewModel.selectedScheduleDay.collectAsState()
            val scheduleList by viewModel.scheduleAnimeList.collectAsState()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                days.forEach { day ->
                    val isDaySel = selectedDay == day
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isDaySel) Color(0xFFFF007F) else Color(0xFF1E1E26))
                            .clickable { viewModel.setScheduleDay(day) }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.take(3).uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDaySel) Color.White else Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (scheduleList.isEmpty()) {
                Text(
                    "No anime scheduled releases for today.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                scheduleList.take(5).forEach { anime ->
                    AnimeReleaseCard(anime = anime) {
                        onAnimeSelect(anime)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
        AnimeSubTab.CHARTS -> {
            var searchQueryLocal by remember { mutableStateOf("") }
            val searchResults by viewModel.searchAnimeList.collectAsState()
            val topAnime by viewModel.topAnimeList.collectAsState()
            val isActionLoading by viewModel.isAnimeActionLoading.collectAsState()

            OutlinedTextField(
                value = searchQueryLocal,
                onValueChange = { 
                    searchQueryLocal = it
                    viewModel.searchAnime(it)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                },
                placeholder = { Text("Lookup MAL registry...", fontSize = 11.sp, color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFF9E00FF),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color(0xFF0F0F12),
                    unfocusedContainerColor = Color(0xFF0F0F12)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (searchQueryLocal.trim().isNotEmpty()) {
                Text(
                    text = "SEARCH RESULTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF007F),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                if (isActionLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF9E00FF), modifier = Modifier.size(24.dp))
                    }
                } else if (searchResults.isEmpty()) {
                    Text("No results for query.", fontSize = 11.sp, color = Color.Gray)
                } else {
                    searchResults.take(6).forEach { anime ->
                        AnimeReleaseCard(anime = anime) {
                            onAnimeSelect(anime)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            } else {
                Text(
                    text = "TOP RATED HIT CHARTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9E00FF),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                
                if (topAnime.isEmpty()) {
                    Text("Loading top rankings...", fontSize = 11.sp, color = Color.Gray)
                } else {
                    topAnime.take(6).forEach { anime ->
                        AnimeReleaseCard(anime = anime) {
                            onAnimeSelect(anime)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
        AnimeSubTab.WATCHLIST -> {
            val trackers by viewModel.watchlistAnime.collectAsState()

            if (trackers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = Color.Gray.copy(alpha = 0.4f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your Watchlist is Empty",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Browse releases or search to add notifications & customized release notes!",
                        fontSize = 10.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                Text(
                    text = "MY RELEASE WATCHLIST (${trackers.size})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF007F),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                trackers.forEach { tracker ->
                    val mappedAnime = tracker.toJikanAnime()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAnimeSelect(mappedAnime) },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E26)),
                        border = BorderStroke(1.dp, Color(0xFF9E00FF).copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            AsyncImage(
                                model = tracker.imageUrl,
                                contentDescription = tracker.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 48.dp, height = 64.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.DarkGray)
                            )
                            
                            Spacer(modifier = Modifier.width(10.dp))
                            
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = tracker.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (tracker.userNotes.isNotEmpty()) {
                                        Text(
                                            text = tracker.userNotes,
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.5f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    } else {
                                        Text(
                                            text = "Tap to add reminder / broadcast note",
                                            fontSize = 9.sp,
                                            color = Color.Gray,
                                            maxLines = 1
                                        )
                                    }
                                }
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tracker.trackerStatus.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF007F),
                                        modifier = Modifier
                                            .background(Color(0xFFFF007F).copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                    
                                    Text(
                                        text = "UPDATE NOTE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF9E00FF)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun TrackerStatusChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF9E00FF) else Color.White.copy(alpha = 0.05f))
            .border(
                width = 1.dp,
                color = if (isSelected) Color(0xFFFF007F) else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun AnimeDetailDialog(
    anime: com.example.data.JikanAnime,
    viewModel: BrowserViewModel,
    onDismiss: () -> Unit
) {
    val watchlist by viewModel.watchlistAnime.collectAsState()
    val isTracked = watchlist.any { it.malId == anime.mal_id }
    val tracker = watchlist.find { it.malId == anime.mal_id }

    var customNotes by remember(anime) { mutableStateOf(tracker?.userNotes ?: "") }
    var trackerStatus by remember(anime) { mutableStateOf(tracker?.trackerStatus ?: "Plan to Watch") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header image and basic statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    val imageUrl = anime.images?.jpg?.large_image_url
                        ?: anime.images?.jpg?.image_url
                        ?: anime.images?.webp?.image_url
                    
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = anime.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 90.dp, height = 130.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.DarkGray)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = anime.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (anime.score != null) "${anime.score} / 10" else "No score",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFD700)
                            )
                        }
                        
                        Text(
                            text = "Status: ${anime.status ?: "Unknown"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Episodes: ${anime.episodes ?: "Ongoing"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Type: ${anime.type ?: "N/A"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Synopsis
                Text(
                    text = "SYNOPSIS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF007F),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = anime.synopsis ?: "No synopsis available for this title.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    lineHeight = 18.sp
                )
                
                Divider(
                    color = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                
                // Watchlist Settings Panel
                Text(
                    text = "GX WATCHLIST TRACKER",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9E00FF),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                val statusOptions = listOf("Plan to Watch", "Watching", "Remind Me", "Completed")
                
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusOptions.take(2).forEach { status ->
                            val isSelected = trackerStatus == status && isTracked
                            Box(modifier = Modifier.weight(1f)) {
                                TrackerStatusChip(
                                    text = status,
                                    isSelected = isSelected,
                                    onClick = {
                                        trackerStatus = status
                                        if (!isTracked) {
                                            viewModel.toggleWatchlist(anime, status)
                                        } else {
                                            viewModel.updateWatchlistNotes(anime.mal_id, customNotes, status)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusOptions.drop(2).forEach { status ->
                            val isSelected = trackerStatus == status && isTracked
                            Box(modifier = Modifier.weight(1f)) {
                                TrackerStatusChip(
                                    text = status,
                                    isSelected = isSelected,
                                    onClick = {
                                        trackerStatus = status
                                        if (!isTracked) {
                                            viewModel.toggleWatchlist(anime, status)
                                        } else {
                                            viewModel.updateWatchlistNotes(anime.mal_id, customNotes, status)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Custom private user reminders and notes
                Text(
                    text = "Custom Release Reminder Notes",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = customNotes,
                    onValueChange = { customNotes = it },
                    placeholder = { Text("e.g., Episode 1 drops at Wednesday 11:00 AM AST!", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF007F),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                        focusedContainerColor = Color(0xFF0F0F12),
                        unfocusedContainerColor = Color(0xFF0F0F12)
                    )
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                if (isTracked) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateWatchlistNotes(anime.mal_id, customNotes, trackerStatus)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Tracker Details", fontSize = 11.sp, color = Color.White)
                        }
                        
                        Button(
                            onClick = {
                                viewModel.removeFromWatchlist(anime.mal_id)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF007F)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Remove", fontSize = 11.sp, color = Color.White)
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.toggleWatchlist(anime, trackerStatus)
                            viewModel.updateWatchlistNotes(anime.mal_id, customNotes, trackerStatus)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Add to GX Watchlist", fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    viewModel.navigateToUrl("https://myanimelist.net/anime/${anime.mal_id}")
                }
            ) {
                Text("Open MAL Page", color = Color(0xFFFF007F), fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close Portal", color = Color.Gray, fontSize = 12.sp)
            }
        },
        containerColor = Color(0xFF13131A),
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun AnimeReleaseCard(
    anime: com.example.data.JikanAnime,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E26)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            val imageUrl = anime.images?.jpg?.large_image_url ?: anime.images?.jpg?.image_url ?: anime.images?.webp?.image_url
            
            AsyncImage(
                model = imageUrl,
                contentDescription = anime.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 64.dp, height = 90.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.DarkGray)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(90.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = anime.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = anime.synopsis ?: "No summary available for this seasonal release.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Score",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (anime.score != null) anime.score.toString() else "N/A",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = anime.type ?: "TV",
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                    
                    Text(
                        text = "EXPLORE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9E00FF)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyNewsCard(
    item: com.example.data.OkSurfNewsItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E26)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            if (item.og != null) {
                AsyncImage(
                    model = item.og,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 72.dp, height = 72.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 72.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.source,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFFF007F)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "READ NOW",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9E00FF)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Launch,
                            contentDescription = null,
                            tint = Color(0xFF9E00FF),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }
        }
    }
}

fun com.example.data.AnimeTracker.toJikanAnime(): com.example.data.JikanAnime {
    return com.example.data.JikanAnime(
        mal_id = this.malId,
        title = this.title,
        images = com.example.data.JikanImages(
            jpg = com.example.data.JikanImageUrls(
                image_url = this.imageUrl,
                large_image_url = this.imageUrl,
                small_image_url = this.imageUrl
            )
        ),
        synopsis = "Locally added reminder tracker title.",
        score = this.score ?: 0f,
        episodes = null,
        status = this.trackerStatus,
        type = "Tracker"
    )
}


