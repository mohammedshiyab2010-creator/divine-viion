package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun BrowserAiOverlay(
    viewModel: BrowserViewModel,
    onClose: () -> Unit
) {
    val aiMessages by viewModel.aiMessages.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiError by viewModel.aiError.collectAsState()
    val currentTab by viewModel.selectedTab.collectAsState()
    val isPrivateMode by viewModel.isPrivateMode.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    var inputText by remember { mutableStateOf("") }

    // Scroll to bottom when new message arrives
    LaunchedEffect(aiMessages.size) {
        if (aiMessages.isNotEmpty()) {
            listState.animateScrollToItem(aiMessages.size - 1)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        color = if (isPrivateMode) Color(0xFF161320) else Color(0xFF0F111A), // Futuristic deep tech theme
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Space
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF6356E5),
                                Color(0xFF9E43E5)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Icon",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Divine AI Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Powered by Gemini 3.5 Flash",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.clearAiChat() },
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Clear Conversation"
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close AI Companion"
                        )
                    }
                }
            }

            // Chat Messages Feed area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(aiMessages) { message ->
                        AiBubble(message = message)
                    }

                    if (isAiLoading) {
                        item {
                            AiWritingIndicator()
                        }
                    }

                    if (aiError != null) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .background(
                                        Color(0xFF3B1E1E).copy(alpha = 0.6f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(1.dp, Color(0xFFEF5350).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = "API Error",
                                        tint = Color(0xFFEF5350),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = aiError ?: "Unknown error occurs",
                                        color = Color(0xFFEF5350),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions & Suggestions Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(vertical = 12.dp)
            ) {
                val hasWebpage = currentTab != null && 
                                 currentTab!!.url != "about:home" && 
                                 currentTab!!.url.isNotBlank() && 
                                 !currentTab!!.url.startsWith("about:")

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasWebpage) {
                        SuggestionChip(
                            label = "📝 Summarize live page",
                            onClick = {
                                viewModel.askAiToSummarizeWebpage()
                            }
                        )
                    }
                    SuggestionChip(
                        label = "💡 Tell me a fun fact",
                        onClick = {
                            inputText = ""
                            focusManager.clearFocus()
                            viewModel.sendAiMessage("Tell me an interesting fun fact about technology or astronomy!")
                        }
                    )
                    SuggestionChip(
                        label = "🚀 Browse ideas",
                        onClick = {
                            inputText = ""
                            focusManager.clearFocus()
                            viewModel.sendAiMessage("What are some interesting websites or creative online projects I should explore today?")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Input Box Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                "Ask Divine AI anything...",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 14.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF20202E),
                            unfocusedContainerColor = Color(0xFF171722),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank() && !isAiLoading) {
                                    val query = inputText
                                    inputText = ""
                                    focusManager.clearFocus()
                                    viewModel.sendAiMessage(query)
                                }
                            }
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = "Prompt Input",
                                tint = Color(0xFFD0BCFF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() && !isAiLoading) {
                                val query = inputText
                                inputText = ""
                                focusManager.clearFocus()
                                viewModel.sendAiMessage(query)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isAiLoading,
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                Brush.horizontalGradient(
                                    colors = if (inputText.isNotBlank() && !isAiLoading) {
                                        listOf(Color(0xFF6356E5), Color(0xFF9E43E5))
                                    } else {
                                        listOf(Color(0xFF3A3A4A), Color(0xFF3A3A4A))
                                    }
                                ),
                                shape = CircleShape
                            ),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Message",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiBubble(message: BrowserViewModel.AiMessage) {
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val containerColor = if (message.isUser) {
        Color(0xFF5145DC) // user message is royal purple
    } else {
        Color(0xFF222538) // intelligence message is neat slate grey-purple
    }
    
    val bubbleShape = if (message.isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    val textColor = Color.White

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .background(containerColor, bubbleShape)
                .border(
                    width = 0.5.dp,
                    color = if (message.isUser) Color.Transparent else Color(0xFF8B80F9).copy(alpha = 0.25f),
                    shape = bubbleShape
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFD0BCFF),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "DIVINE COMPANION",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD0BCFF)
                        )
                    }
                }

                MarkdownHelperText(
                    text = message.text,
                    textColor = textColor,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun MarkdownHelperText(
    text: String,
    textColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit
) {
    // Basic Markdown Parser (simplistic but beautifully formatted block output)
    Column {
        val lines = text.split("\n")
        lines.forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("###") -> {
                    Text(
                        text = trimmed.removePrefix("###").trim(),
                        color = Color(0xFFD0BCFF),
                        fontSize = (fontSize.value + 2).sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                    )
                }
                trimmed.startsWith("##") -> {
                    Text(
                        text = trimmed.removePrefix("##").trim(),
                        color = Color(0xFFEADDFF),
                        fontSize = (fontSize.value + 4).sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                trimmed.startsWith("#") -> {
                    Text(
                        text = trimmed.removePrefix("#").trim(),
                        color = Color.White,
                        fontSize = (fontSize.value + 6).sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                    )
                }
                trimmed.startsWith("*") || trimmed.startsWith("-") -> {
                    // Extract bold segment within list items
                    val content = trimmed.substring(1).trim()
                    Row(modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)) {
                        Text(text = "• ", color = Color(0xFF9E80F9), fontWeight = FontWeight.Bold, fontSize = fontSize)
                        Text(text = content, color = textColor, fontSize = fontSize, lineHeight = 19.sp)
                    }
                }
                trimmed.startsWith("`") && trimmed.endsWith("`") -> {
                    // Code segment format
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = trimmed.replace("`", ""),
                            color = Color(0xFFA5D6A7),
                            fontFamily = FontFamily.Monospace,
                            fontSize = (fontSize.value - 1).sp
                        )
                    }
                }
                else -> {
                    // Simple bold handling parser if contains **
                    if (trimmed.contains("**")) {
                        val segments = trimmed.split("**")
                        Row {
                            segments.forEachIndexed { i, segment ->
                                val isBoldPart = i % 2 == 1
                                Text(
                                    text = segment,
                                    fontSize = fontSize,
                                    color = textColor,
                                    fontWeight = if (isBoldPart) FontWeight.Bold else FontWeight.Normal,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    } else {
                        Text(
                            text = trimmed,
                            color = textColor,
                            fontSize = fontSize,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiWritingIndicator() {
    Row(
        modifier = Modifier
            .background(Color(0xFF222538), RoundedCornerShape(12.dp))
            .border(
                width = 0.5.dp,
                color = Color(0xFF8B80F9).copy(alpha = 0.25f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = Color(0xFFD0BCFF),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Divine Companion is thinking...",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun SuggestionChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(Color(0xFF2E2C4D).copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            .border(0.5.dp, Color(0xFFD0BCFF).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = Color(0xFFEADDFF),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
