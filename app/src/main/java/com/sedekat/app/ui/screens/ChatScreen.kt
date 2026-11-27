package com.sedekat.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sedekat.app.data.AppConfig
import com.sedekat.app.data.ChatMessage
import com.sedekat.app.ui.components.SedekatIcons
import com.sedekat.app.ui.components.tactileClickable
import com.sedekat.app.ui.theme.SedekatTheme
import com.sedekat.app.util.DeviceUtils

@Composable
fun ChatScreen(
    config: AppConfig,
    partnerName: String,
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit
) {
    val t = SedekatTheme.tokens
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.background)
            .imePadding()
    ) {
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(t.primarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SedekatIcons.ChatBubble,
                            contentDescription = null,
                            tint = t.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = "Belum Ada Obrolan",
                        color = t.textPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Kirim pesan pertama ke $partnerName",
                        color = t.textSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(messages, key = { _, item -> item.id }) { index, msg ->
                    val showDayHeader = index == 0 ||
                        DeviceUtils.formatDayHeader(messages[index - 1].createdAt) != DeviceUtils.formatDayHeader(msg.createdAt)

                    if (showDayHeader && msg.createdAt > 0L) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DeviceUtils.formatDayHeader(msg.createdAt),
                                color = t.textMuted,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(t.surfaceSoft)
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    val isMine = msg.senderRole == config.deviceRole
                    val isPing = msg.type == ChatMessage.TYPE_PING
                    val bubbleShape = RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isMine) 18.dp else 6.dp,
                        bottomEnd = if (isMine) 6.dp else 18.dp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 285.dp)
                                .clip(bubbleShape)
                                .background(
                                    when {
                                        isPing && isMine -> t.primary.copy(alpha = 0.9f)
                                        isPing -> t.primarySoft
                                        isMine -> t.primary
                                        else -> t.surface
                                    }
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isPing) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = SedekatIcons.SparkNudge,
                                        contentDescription = null,
                                        tint = if (isMine) t.onPrimary else t.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Colek",
                                        color = if (isMine) t.onPrimary.copy(alpha = 0.85f) else t.onPrimarySoft,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                            Text(
                                text = msg.text,
                                color = if (isMine) t.onPrimary else t.textPrimary,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = DeviceUtils.formatClock(msg.createdAt),
                                color = if (isMine) t.onPrimary.copy(alpha = 0.72f) else t.textMuted,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }

        // Floating message input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(t.surface)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        text = "Tulis pesan ke $partnerName...",
                        color = t.textMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = t.primary,
                    unfocusedBorderColor = t.divider,
                    focusedContainerColor = t.surfaceSoft.copy(alpha = 0.5f),
                    unfocusedContainerColor = t.surfaceSoft.copy(alpha = 0.5f),
                    focusedTextColor = t.textPrimary,
                    unfocusedTextColor = t.textPrimary
                )
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (draft.isNotBlank()) t.primary else t.surfaceSoft)
                    .tactileClickable(enabled = draft.isNotBlank()) {
                        val text = draft.trim()
                        if (text.isNotEmpty()) {
                            onSendMessage(text)
                            draft = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = SedekatIcons.SendArrow,
                    contentDescription = "Kirim",
                    tint = if (draft.isNotBlank()) t.onPrimary else t.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
