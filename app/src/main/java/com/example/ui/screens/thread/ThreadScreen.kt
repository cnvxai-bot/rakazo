package com.example.ui.screens.thread

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BotEntity
import com.example.data.local.GroupChatEntity
import com.example.data.local.MessageEntity
import com.example.data.model.AskOption
import com.example.data.model.ThreadStep
import com.example.ui.components.BotAvatar
import com.example.ui.components.FormattedMessageText
import com.example.ui.components.GroupAvatar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RakazoThemeTokens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(
    kind: String,
    id: String,
    bot: BotEntity?,
    group: GroupChatEntity?,
    groupMemberBots: List<BotEntity>,
    messages: List<MessageEntity>,
    showToolActivity: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenComputer: (String) -> Unit,
    onOpenRoutines: (String) -> Unit,
    onOpenPage: (String) -> Unit,
    onSaveDraft: (String) -> Unit,
    onSendMessage: (text: String, attachmentUri: String?, attachmentLabel: String?, replyToText: String?) -> Unit,
    onAnswerAskCard: (messageId: String, optionId: String, optionLabel: String) -> Unit,
    onToggleReaction: (messageId: String, emoji: String) -> Unit,
    onTogglePin: (messageId: String) -> Unit,
    onExportMarkdown: suspend () -> String,
    onShowNotice: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val initialDraft = bot?.draftText ?: group?.draftText ?: ""
    var composerText by remember(id) { mutableStateOf(initialDraft) }
    var pendingAttachmentUri by remember(id) { mutableStateOf<Uri?>(null) }
    var replyToText by remember(id) { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pendingAttachmentUri = uri
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val title = bot?.name ?: group?.name ?: "Chat"
    val subtitle = when {
        bot != null -> "${bot.modelId} • ${if (bot.working) "working…" else bot.roleSummary}"
        group != null -> groupMemberBots.joinToString(", ") { it.name }
        else -> ""
    }
    val working = bot?.working == true || group?.working == true

    // Group @mention suggestions
    val mentionQuery = remember(composerText, kind) {
        if (kind == "group") {
            val afterAt = composerText.substringAfterLast('@', "")
            if (composerText.contains('@') && !afterAt.contains(' ')) afterAt else null
        } else null
    }
    val mentionMatches = remember(mentionQuery, groupMemberBots) {
        if (mentionQuery == null) emptyList()
        else groupMemberBots.filter { it.name.contains(mentionQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
            .imePadding()
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = tokens.background,
                titleContentColor = tokens.foreground
            ),
            navigationIcon = {
                if (showBackButton) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("thread_back_button")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                }
            },
            title = {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenSettings)
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bot != null) {
                        BotAvatar(bot.colorId, bot.accessoryId, size = 34.dp, working = working)
                    } else {
                        GroupAvatar(groupMemberBots, size = 34.dp, working = working)
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (working) tokens.workingDot else tokens.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            actions = {
                if (bot != null) {
                    IconButton(
                        onClick = { onOpenComputer(bot.id) },
                        modifier = Modifier.testTag("thread_computer_button")
                    ) {
                        Icon(Icons.Outlined.Computer, contentDescription = "Bot Computer", tint = tokens.foreground)
                    }
                    IconButton(
                        onClick = { onOpenRoutines(bot.id) },
                        modifier = Modifier.testTag("thread_routines_button")
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = "Routines", tint = tokens.foreground)
                    }
                }
                IconButton(
                    onClick = {
                        scope.launch {
                            val md = onExportMarkdown()
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Rakazo Chat", md))
                            onShowNotice("Exported chat Markdown to clipboard")
                        }
                    },
                    modifier = Modifier.testTag("thread_export_button")
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Export Markdown", tint = tokens.mutedForeground)
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("thread_settings_button")
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Chat settings", tint = tokens.mutedForeground)
                }
            }
        )

        HorizontalDivider(color = tokens.border)

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val senderBot = groupMemberBots.find { it.id == msg.senderBotId } ?: bot
                MessageBlockRow(
                    msg = msg,
                    senderBot = senderBot,
                    isGroup = kind == "group",
                    showToolActivity = showToolActivity,
                    onOpenPage = onOpenPage,
                    onAnswerAsk = { optId, optLabel -> onAnswerAskCard(msg.id, optId, optLabel) },
                    onReply = { replyToText = msg.text.take(80) },
                    onReact = { emoji -> onToggleReaction(msg.id, emoji) },
                    onTogglePin = { onTogglePin(msg.id) },
                    onCopy = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Message", msg.text))
                        onShowNotice("Copied")
                    }
                )
            }
        }

        // Group @mention suggestion bar
        AnimatedVisibility(visible = mentionMatches.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.sidebar)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mentionMatches, key = { it.id }) { member ->
                    Surface(
                        onClick = {
                            val prefix = composerText.substringBeforeLast('@')
                            composerText = "$prefix@${member.name} "
                            onSaveDraft(composerText)
                        },
                        color = tokens.card,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, tokens.border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BotAvatar(member.colorId, member.accessoryId, size = 20.dp)
                            Text("@${member.name}", style = MaterialTheme.typography.bodySmall, color = tokens.foreground)
                        }
                    }
                }
            }
        }

        // Composer bar
        Surface(
            color = tokens.background,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (replyToText != null) {
                    Surface(
                        color = tokens.card,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Replying to: $replyToText",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { replyToText = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = "Cancel reply", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (pendingAttachmentUri != null) {
                    Row(
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.card)
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = pendingAttachmentUri,
                            contentDescription = "Selected attachment",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Text("Image attached", style = MaterialTheme.typography.bodySmall, color = tokens.foreground)
                        IconButton(onClick = { pendingAttachmentUri = null }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove attachment", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("composer_attach_button")
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Attach photo", tint = tokens.mutedForeground)
                    }

                    OutlinedTextField(
                        value = composerText,
                        onValueChange = {
                            composerText = it
                            onSaveDraft(it)
                        },
                        placeholder = {
                            Text(
                                if (kind == "group") "Message group or @mention a bot…" else "Message $title…",
                                color = tokens.faintForeground
                            )
                        },
                        maxLines = 5,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = tokens.input,
                            unfocusedBorderColor = tokens.border,
                            focusedContainerColor = tokens.card,
                            unfocusedContainerColor = tokens.card,
                            focusedTextColor = tokens.foreground,
                            unfocusedTextColor = tokens.foreground
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("composer_input")
                    )

                    val canSend = composerText.isNotBlank() || pendingAttachmentUri != null
                    Surface(
                        onClick = {
                            if (canSend) {
                                onSendMessage(
                                    composerText,
                                    pendingAttachmentUri?.toString(),
                                    if (pendingAttachmentUri != null) "Photo" else null,
                                    replyToText
                                )
                                composerText = ""
                                pendingAttachmentUri = null
                                replyToText = null
                            }
                        },
                        enabled = canSend,
                        shape = CircleShape,
                        color = if (canSend) tokens.primary else tokens.card,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("composer_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = "Send",
                                tint = if (canSend) tokens.primaryForeground else tokens.faintForeground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBlockRow(
    msg: MessageEntity,
    senderBot: BotEntity?,
    isGroup: Boolean,
    showToolActivity: Boolean,
    onOpenPage: (String) -> Unit,
    onAnswerAsk: (optionId: String, optionLabel: String) -> Unit,
    onReply: () -> Unit,
    onReact: (String) -> Unit,
    onTogglePin: () -> Unit,
    onCopy: () -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    val isUser = msg.senderRole == "user"
    var actionsExpanded by remember { mutableStateOf(false) }
    var stepsExpanded by remember { mutableStateOf(false) }

    val steps = remember(msg.stepsJson) {
        ThreadStep.decodeList(msg.stepsJson)
    }
    val askOptions = remember(msg.askOptionsJson) {
        AskOption.decodeList(msg.askOptionsJson)
    }

    if (msg.blockKind == "routine_event") {
        Surface(
            color = tokens.muted,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = tokens.statusWorking, modifier = Modifier.size(16.dp))
                FormattedMessageText(msg.text, tokens.mutedForeground, modifier = Modifier.weight(1f))
                Text(formatRelativeTime(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
            }
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser && isGroup) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                if (senderBot != null) {
                    BotAvatar(senderBot.colorId, senderBot.accessoryId, size = 18.dp)
                }
                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = tokens.mutedForeground)
            }
        }

        // Collapsible tool steps disclosure
        if (!isUser && showToolActivity && steps.isNotEmpty()) {
            Surface(
                onClick = { stepsExpanded = !stepsExpanded },
                color = tokens.muted,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Outlined.Terminal, contentDescription = null, tint = tokens.mutedForeground, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Used ${steps.size} ${if (steps.size == 1) "tool" else "tools"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedForeground
                        )
                        Icon(
                            imageVector = if (stepsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = tokens.faintForeground,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    AnimatedVisibility(visible = stepsExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            steps.forEach { step ->
                                Text(
                                    text = "• ${step.tool}: ${step.summary}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.faintForeground
                                )
                            }
                        }
                    }
                }
            }
        }

        when (msg.blockKind) {
            "ask" -> {
                Surface(
                    color = tokens.card,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (msg.askStatus == "pending") tokens.warning.copy(alpha = 0.6f) else tokens.border
                    ),
                    modifier = Modifier.widthIn(max = 460.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (msg.askStatus == "pending") "Approval needed" else "Resolved",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (msg.askStatus == "pending") tokens.warning else tokens.success
                            )
                            if (msg.askToolName.isNotBlank()) {
                                StatusPill(
                                    text = msg.askToolName,
                                    color = if (msg.askStatus == "pending") tokens.warning else tokens.mutedForeground
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = tokens.foreground)

                        if (msg.askStatus == "pending") {
                            Spacer(Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                askOptions.forEach { opt ->
                                    val isDeny = opt.id == "deny"
                                    val isPrimary = opt.id == "allow_once"
                                    if (isPrimary) {
                                        Button(
                                            onClick = { onAnswerAsk(opt.id, opt.label) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = tokens.primary,
                                                contentColor = tokens.primaryForeground
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("ask_option_${opt.id}")
                                        ) {
                                            Text(opt.label)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onAnswerAsk(opt.id, opt.label) },
                                            border = BorderStroke(1.dp, if (isDeny) tokens.destructive.copy(alpha = 0.5f) else tokens.border),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("ask_option_${opt.id}")
                                        ) {
                                            Text(
                                                text = opt.label,
                                                color = if (isDeny) tokens.destructive else tokens.foreground
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = if (msg.askStatus == "dismissed") tokens.destructive else tokens.success,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = msg.askAnswer,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.mutedForeground
                                )
                            }
                        }
                    }
                }
            }

            "page" -> {
                Surface(
                    onClick = { msg.linkedPageId?.let(onOpenPage) },
                    color = tokens.card,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, tokens.border),
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .testTag("thread_page_card_${msg.linkedPageId}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(tokens.muted, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Description, contentDescription = null, tint = tokens.foreground)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = msg.linkedPageTitle ?: "Page",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.foreground
                            )
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.mutedForeground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        StatusPill(text = "Open", color = tokens.statusWorking)
                    }
                }
            }

            else -> {
                Surface(
                    onClick = { actionsExpanded = !actionsExpanded },
                    color = if (isUser) tokens.chatUser else tokens.card,
                    shape = RoundedCornerShape(16.dp),
                    border = if (isUser) null else BorderStroke(1.dp, tokens.border),
                    modifier = Modifier.widthIn(max = 460.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        if (!msg.replyToText.isNullOrBlank()) {
                            Text(
                                text = "↪ ${msg.replyToText}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUser) tokens.chatUserForeground.copy(alpha = 0.7f) else tokens.mutedForeground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        if (!msg.attachmentUri.isNullOrBlank()) {
                            AsyncImage(
                                model = msg.attachmentUri,
                                contentDescription = msg.attachmentLabel ?: "Attachment",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .padding(bottom = 8.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                        FormattedMessageText(
                            text = msg.text,
                            textColor = if (isUser) tokens.chatUserForeground else tokens.foreground
                        )
                        if (msg.pinned || !msg.reactionEmoji.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!msg.reactionEmoji.isNullOrBlank()) {
                                    Text(msg.reactionEmoji, style = MaterialTheme.typography.labelSmall)
                                }
                                if (msg.pinned) {
                                    Text("Pinned", style = MaterialTheme.typography.labelSmall, color = tokens.statusWorking)
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = actionsExpanded) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(onClick = { onReact("👍"); actionsExpanded = false }, modifier = Modifier.size(32.dp)) {
                            Text("👍")
                        }
                        IconButton(onClick = { onReply(); actionsExpanded = false }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Outlined.Reply, contentDescription = "Reply", modifier = Modifier.size(16.dp), tint = tokens.mutedForeground)
                        }
                        IconButton(onClick = { onTogglePin(); actionsExpanded = false }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.PushPin, contentDescription = "Pin message", modifier = Modifier.size(16.dp), tint = tokens.mutedForeground)
                        }
                        IconButton(onClick = { onCopy(); actionsExpanded = false }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy message", modifier = Modifier.size(16.dp), tint = tokens.mutedForeground)
                        }
                    }
                }
            }
        }
    }
}
