package com.khudi.chat

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khudi.chat.ui.theme.*
import kotlinx.coroutines.launch

/**
 * The main chat screen composable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val currentUser by viewModel.currentUser
    val messages = viewModel.messages
    val inputText by viewModel.inputText
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Animate top bar color based on active user
    val topBarColor by animateColorAsState(
        targetValue = if (currentUser == User.USER_A) Blue700 else Grey800,
        animationSpec = tween(durationMillis = 400),
        label = "topBarColor"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // User avatar indicator
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (currentUser == User.USER_A)
                                        Brush.linearGradient(listOf(Color(0xFF42A5F5), Color(0xFF1565C0)))
                                    else
                                        Brush.linearGradient(listOf(Color(0xFF9E9E9E), Color(0xFF616161)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (currentUser == User.USER_A) "A" else "B",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Khudi Chat",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Chatting as ${currentUser.displayName}",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                actions = {
                    // Toggle user button
                    IconButton(onClick = { viewModel.toggleUser() }) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Switch User",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarColor
                )
            )
        },
        containerColor = AppBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // User toggle pill
            UserTogglePill(
                currentUser = currentUser,
                onToggle = { viewModel.toggleUser() }
            )

            // Messages list container
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
                    contentPadding = PaddingValues(bottom = 8.dp, top = 8.dp, start = 12.dp, end = 12.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        ChatBubble(message = message)
                    }
                }

                if (messages.isEmpty()) {
                    EmptyState()
                }
            }

            // Auto-scroll to bottom when new message arrives or list changes
            LaunchedEffect(messages.size) {
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }

            // Input bar
            MessageInputBar(
                text = inputText,
                currentUser = currentUser,
                onTextChange = { viewModel.onInputChanged(it) },
                onSend = { viewModel.sendMessage() }
            )
        }
    }
}

/**
 * Toggle pill showing which user is active.
 */
@Composable
fun UserTogglePill(currentUser: User, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onToggle,
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.height(40.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User A side
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (currentUser == User.USER_A) UserABubble else Color.Transparent
                        )
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "User A",
                        color = if (currentUser == User.USER_A) Color.White else Grey400,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // User B side
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (currentUser == User.USER_B) Grey800 else Color.Transparent
                        )
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "User B",
                        color = if (currentUser == User.USER_B) Color.White else Grey400,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

/**
 * A single chat message bubble.
 */
@Composable
fun ChatBubble(message: ChatMessage) {
    val isUserA = message.sender == User.USER_A

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUserA) Alignment.End else Alignment.Start
    ) {
        // Sender label
        Text(
            text = message.sender.displayName,
            fontSize = 11.sp,
            color = Grey400,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(
                start = if (!isUserA) 14.dp else 0.dp,
                end = if (isUserA) 14.dp else 0.dp,
                bottom = 2.dp
            )
        )

        // Bubble
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUserA) 18.dp else 4.dp,
                bottomEnd = if (isUserA) 4.dp else 18.dp
            ),
            color = if (isUserA) UserABubble else UserBBubble,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 10.dp
                )
            ) {
                Text(
                    text = message.text,
                    color = if (isUserA) TextOnBlue else TextOnGrey,
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.formattedTime(),
                    color = if (isUserA) Color.White.copy(alpha = 0.7f) else Grey400,
                    fontSize = 10.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

/**
 * Empty state shown when no messages exist yet.
 */
@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 120.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Chat icon circle
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Blue500.copy(alpha = 0.15f),
                            Blue700.copy(alpha = 0.1f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "💬",
                fontSize = 36.sp
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "No messages yet",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Grey800
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Start a conversation!\nToggle between users to chat.",
            fontSize = 14.sp,
            color = Grey400,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}

/**
 * Bottom message input bar with text field and send button.
 */
@Composable
fun MessageInputBar(
    text: String,
    currentUser: User,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    val sendButtonColor by animateColorAsState(
        targetValue = if (currentUser == User.USER_A) UserABubble else Grey800,
        animationSpec = tween(300),
        label = "sendBtnColor"
    )

    Surface(
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text input
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                placeholder = {
                    Text(
                        text = "Type a message...",
                        color = Grey400,
                        fontSize = 14.sp
                    )
                },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = sendButtonColor,
                    unfocusedBorderColor = Grey300,
                    focusedContainerColor = Grey50,
                    unfocusedContainerColor = Grey100
                ),
                maxLines = 4,
                singleLine = false
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Send button
            FilledIconButton(
                onClick = onSend,
                enabled = text.isNotBlank(),
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = sendButtonColor,
                    contentColor = Color.White,
                    disabledContainerColor = Grey300,
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
