package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.SupportMessage
import com.example.model.formatDateShort
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

private data class SupportConversationThread(
    val userId: String,
    val userName: String,
    val messages: List<SupportMessage>,
    val awaitingReply: Boolean,
    val lastTimestampNanos: Long
)

@Composable
fun AdminSupportDeskSection(
    supportMessages: List<SupportMessage>,
    isBusy: Boolean,
    onSendReply: (userId: String, userName: String, message: String) -> Unit
) {
    val glass = LocalVyronGlass.current
    val threads = remember(supportMessages) {
        supportMessages
            .groupBy { it.userId }
            .filterKeys { it.isNotBlank() }
            .map { (uid, msgs) ->
                val sorted = msgs.sortedBy {
                    it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds } ?: Long.MAX_VALUE
                }
                val last = sorted.last()
                SupportConversationThread(
                    userId = uid,
                    userName = sorted.lastOrNull { it.userName.isNotBlank() }?.userName ?: "VYRON User",
                    messages = sorted,
                    awaitingReply = last.senderRole == "USER",
                    lastTimestampNanos = last.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds } ?: 0L
                )
            }
            .sortedWith(compareByDescending<SupportConversationThread> { it.awaitingReply }.thenByDescending { it.lastTimestampNanos })
    }

    var selectedUserId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(threads) {
        if (selectedUserId == null || threads.none { it.userId == selectedUserId }) {
            selectedUserId = threads.firstOrNull()?.userId
        }
    }

    val activeThread = threads.firstOrNull { it.userId == selectedUserId }
    var replyDraft by remember(selectedUserId) { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        LiquidGlassCard(elevated = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = VyronMagenta)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Support Agent Desk",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary
                    )
                    Text(
                        text = "${threads.size} active threads • Real-time Firestore sync",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }

            if (threads.isEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "No customer support messages yet. Incoming user messages appear here in real time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary
                )
            } else {
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(threads, key = { it.userId }) { thread ->
                        val selected = thread.userId == activeThread?.userId
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) VyronMagenta.copy(alpha = 0.16f) else glass.glassFill,
                            border = BorderStroke(
                                1.dp,
                                if (selected) VyronMagenta else glass.glassBorder
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedUserId = thread.userId }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (thread.awaitingReply) StatusAmber else StatusEmerald)
                                )
                                Spacer(Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = thread.userName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = thread.messages.last().message,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.width(130.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeThread != null) {
            LiquidGlassCard(elevated = true, padding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeThread.userName, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                        Text("UID: ${activeThread.userId.take(12)}...", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                    StatusBadge(if (activeThread.awaitingReply) "PENDING" else "ACTIVE")
                }

                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeThread.messages.takeLast(25).forEach { msg ->
                        val isSupport = msg.senderRole == "SUPPORT"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isSupport) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSupport) VyronMagenta else glass.glassFillElevated,
                                border = if (isSupport) null else BorderStroke(1.dp, glass.glassBorder)
                            ) {
                                Text(
                                    text = msg.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isSupport) Color.White else glass.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Text(
                                text = "${if (isSupport) "Agent" else activeThread.userName} • ${formatDateShort(msg.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.textSecondary,
                                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                val quickReplies = listOf(
                    "আপনার অর্ডারটি যাচাই করা হচ্ছে।",
                    "Payment verified! Please refresh your screen.",
                    "Thank you for contacting VYRON Support."
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickReplies) { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { replyDraft = preset },
                            label = { Text(preset, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = replyDraft,
                    onValueChange = { replyDraft = it },
                    label = { Text("Reply as VYRON Support Agent") },
                    placeholder = { Text("Type live response...") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_support_reply_input")
                )
                Spacer(Modifier.height(10.dp))
                GlossyCapsuleButton(
                    text = "Send Live Reply",
                    icon = Icons.AutoMirrored.Rounded.Send,
                    loading = isBusy,
                    enabled = replyDraft.isNotBlank() && !isBusy,
                    tag = "admin_support_send_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val text = replyDraft.trim()
                        if (text.isNotEmpty()) {
                            onSendReply(activeThread.userId, activeThread.userName, text)
                            replyDraft = ""
                        }
                    }
                )
            }
        }
    }
}
