package com.example.ui.screens.inbox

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BotEntity
import com.example.data.local.ChatSectionEntity
import com.example.data.local.GroupChatEntity
import com.example.data.local.MessageEntity
import com.example.data.local.RoutineRunEntity
import com.example.data.local.SpaceEntity
import com.example.ui.components.BotAvatar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GroupAvatar
import com.example.ui.components.RakazoCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.RakazoThemeTokens

data class ChatListEntry(
    val kind: String, // "bot" | "group"
    val id: String,
    val title: String,
    val subtitle: String,
    val preview: String,
    val draft: String,
    val pinned: Boolean,
    val unreadCount: Int,
    val working: Boolean,
    val archived: Boolean,
    val snoozedUntil: Long,
    val sectionId: String?,
    val lastActivityAt: Long,
    val bot: BotEntity? = null,
    val groupBots: List<BotEntity> = emptyList()
)

@Composable
fun InboxScreen(
    spaces: List<SpaceEntity>,
    activeSpaceId: String,
    bots: List<BotEntity>,
    groups: List<GroupChatEntity>,
    sections: List<ChatSectionEntity>,
    collapsedSections: Set<String>,
    pendingAsks: List<MessageEntity>,
    recentRuns: List<RoutineRunEntity>,
    selectedChatKey: String?,
    onSwitchSpace: (String) -> Unit,
    onCreateSpace: (String) -> Unit,
    onOpenChat: (kind: String, id: String) -> Unit,
    onOpenNewBot: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenNewGroup: () -> Unit,
    onCreateSection: (String) -> Unit,
    onToggleSection: (String) -> Unit,
    onDeleteSection: (String) -> Unit,
    onPinChat: (String, String, Boolean) -> Unit,
    onMarkUnread: (String, String, Boolean) -> Unit,
    onSnoozeChat: (String, String, Long) -> Unit,
    onMoveToSection: (String, String, String?) -> Unit,
    onArchiveChat: (String, String, Boolean) -> Unit,
    onDeleteChat: (String, String) -> Unit,
    onDuplicateBot: (String) -> Unit,
    onSearchMessages: suspend (String) -> List<MessageEntity>
) {
    val tokens = RakazoThemeTokens.colors
    var activityMode by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var messageHits by remember { mutableStateOf<List<MessageEntity>>(emptyList()) }
    var showSpaceMenu by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showNewSpaceDialog by remember { mutableStateOf(false) }
    var showNewSectionDialog by remember { mutableStateOf(false) }
    var showArchived by rememberSaveable { mutableStateOf(false) }
    var showSnoozed by rememberSaveable { mutableStateOf(false) }

    val now = System.currentTimeMillis()
    val activeSpace = spaces.find { it.id == activeSpaceId } ?: spaces.firstOrNull()

    LaunchedEffect(query, searching) {
        messageHits = if (searching && query.trim().length >= 2) {
            onSearchMessages(query.trim())
        } else {
            emptyList()
        }
    }

    val entries = remember(bots, groups) {
        val botEntries = bots.map { b ->
            ChatListEntry(
                kind = "bot",
                id = b.id,
                title = b.name,
                subtitle = b.roleSummary,
                preview = b.lastPreview,
                draft = b.draftText,
                pinned = b.pinned,
                unreadCount = b.unreadCount,
                working = b.working,
                archived = b.archived,
                snoozedUntil = b.snoozedUntil,
                sectionId = b.sectionId,
                lastActivityAt = b.lastActivityAt,
                bot = b
            )
        }
        val groupEntries = groups.map { g ->
            val memberIds = g.memberBotIdsCsv.split(",").toSet()
            val members = bots.filter { it.id in memberIds }
            ChatListEntry(
                kind = "group",
                id = g.id,
                title = g.name,
                subtitle = "${members.size} bots",
                preview = g.lastPreview,
                draft = g.draftText,
                pinned = g.pinned,
                unreadCount = g.unreadCount,
                working = g.working,
                archived = g.archived,
                snoozedUntil = g.snoozedUntil,
                sectionId = g.sectionId,
                lastActivityAt = g.lastActivityAt,
                groupBots = members
            )
        }
        (botEntries + groupEntries).sortedByDescending { it.lastActivityAt }
    }

    val filteredEntries = remember(entries, query, searching) {
        if (!searching || query.isBlank()) entries
        else entries.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.preview.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true)
        }
    }

    val activeEntries = filteredEntries.filter { !it.archived && (it.snoozedUntil == 0L || it.snoozedUntil <= now) }
    val snoozedEntries = filteredEntries.filter { !it.archived && it.snoozedUntil > now }
    val archivedEntries = filteredEntries.filter { it.archived }

    val pinnedEntries = activeEntries.filter { it.pinned }
    val unpinnedEntries = activeEntries.filter { !it.pinned }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
    ) {
        // Header bar: Space selector + Search + New menu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box {
                Surface(
                    onClick = { showSpaceMenu = true },
                    color = tokens.card,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, tokens.border),
                    modifier = Modifier.testTag("space_switcher_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activeSpace?.name ?: "Space",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.foreground
                        )
                        Icon(
                            imageVector = Icons.Outlined.ExpandMore,
                            contentDescription = "Switch Space",
                            tint = tokens.mutedForeground,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                DropdownMenu(
                    expanded = showSpaceMenu,
                    onDismissRequest = { showSpaceMenu = false },
                    containerColor = tokens.popover
                ) {
                    spaces.forEach { space ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = space.name,
                                    fontWeight = if (space.id == activeSpaceId) FontWeight.SemiBold else FontWeight.Normal,
                                    color = tokens.foreground
                                )
                            },
                            onClick = {
                                showSpaceMenu = false
                                onSwitchSpace(space.id)
                            }
                        )
                    }
                    HorizontalDivider(color = tokens.border)
                    DropdownMenuItem(
                        text = { Text("New Space…", color = tokens.foreground) },
                        leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                        onClick = {
                            showSpaceMenu = false
                            showNewSpaceDialog = true
                        }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        searching = !searching
                        if (!searching) query = ""
                    },
                    modifier = Modifier.testTag("inbox_search_button")
                ) {
                    Icon(
                        imageVector = if (searching) Icons.Outlined.Close else Icons.Outlined.Search,
                        contentDescription = "Search chats",
                        tint = tokens.foreground
                    )
                }
                Box {
                    IconButton(
                        onClick = { showAddMenu = true },
                        modifier = Modifier.testTag("inbox_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Create",
                            tint = tokens.foreground
                        )
                    }
                    DropdownMenu(
                        expanded = showAddMenu,
                        onDismissRequest = { showAddMenu = false },
                        containerColor = tokens.popover
                    ) {
                        DropdownMenuItem(
                            text = { Text("New Bot", color = tokens.foreground) },
                            leadingIcon = { Icon(Icons.Outlined.SmartToy, contentDescription = null) },
                            onClick = {
                                showAddMenu = false
                                onOpenNewBot()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("From Template", color = tokens.foreground) },
                            leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                            onClick = {
                                showAddMenu = false
                                onOpenTemplates()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("New Group Chat", color = tokens.foreground) },
                            leadingIcon = { Icon(Icons.Outlined.GroupAdd, contentDescription = null) },
                            onClick = {
                                showAddMenu = false
                                onOpenNewGroup()
                            }
                        )
                        HorizontalDivider(color = tokens.border)
                        DropdownMenuItem(
                            text = { Text("New Section", color = tokens.foreground) },
                            leadingIcon = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null) },
                            onClick = {
                                showAddMenu = false
                                showNewSectionDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Inbox / Activity segmented control (per PRODUCT.md: Activity replaces the regular list)
        Surface(
            color = tokens.muted,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                SegmentTab(
                    label = "Chats",
                    selected = !activityMode,
                    badgeCount = 0,
                    onClick = { activityMode = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_chats")
                )
                SegmentTab(
                    label = "Activity",
                    selected = activityMode,
                    badgeCount = pendingAsks.size,
                    onClick = { activityMode = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_activity")
                )
            }
        }

        if (searching) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search bots, groups, or messages…") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("inbox_search_input")
            )
        } else {
            Spacer(Modifier.height(8.dp))
        }

        if (activityMode) {
            ActivityFeed(
                pendingAsks = pendingAsks,
                recentRuns = recentRuns,
                bots = bots,
                onOpenThread = onOpenChat
            )
        } else {
            if (entries.isEmpty()) {
                EmptyStateView(
                    icon = Icons.AutoMirrored.Outlined.Chat,
                    title = stringResource(R.string.empty_inbox_title),
                    subtitle = stringResource(R.string.empty_inbox_subtitle),
                    actionLabel = "Create Bot",
                    onAction = onOpenNewBot,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (pinnedEntries.isNotEmpty()) {
                        item(key = "hdr_pinned") {
                            Text(
                                text = "Pinned",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.mutedForeground,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        items(pinnedEntries, key = { "pin_${it.kind}_${it.id}" }) { entry ->
                            ChatRow(
                                entry = entry,
                                selected = selectedChatKey == "${entry.kind}:${entry.id}",
                                sections = sections,
                                onClick = { onOpenChat(entry.kind, entry.id) },
                                onPin = { onPinChat(entry.kind, entry.id, !entry.pinned) },
                                onMarkUnread = { onMarkUnread(entry.kind, entry.id, entry.unreadCount == 0) },
                                onSnooze = { wake -> onSnoozeChat(entry.kind, entry.id, wake) },
                                onMoveToSection = { sec -> onMoveToSection(entry.kind, entry.id, sec) },
                                onDuplicate = { if (entry.kind == "bot") onDuplicateBot(entry.id) },
                                onArchive = { onArchiveChat(entry.kind, entry.id, true) },
                                onDelete = { onDeleteChat(entry.kind, entry.id) }
                            )
                        }
                    }

                    // Sections
                    sections.forEach { section ->
                        val sectionItems = unpinnedEntries.filter { it.sectionId == section.id }
                        val collapseKey = "$activeSpaceId:${section.id}"
                        val isCollapsed = collapseKey in collapsedSections
                        item(key = "sec_hdr_${section.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleSection(section.id) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isCollapsed) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,
                                        contentDescription = null,
                                        tint = tokens.mutedForeground,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = section.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.mutedForeground
                                    )
                                    Text(
                                        text = "${sectionItems.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.faintForeground
                                    )
                                }
                                if (sectionItems.isEmpty()) {
                                    Text(
                                        text = "Remove",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.faintForeground,
                                        modifier = Modifier.clickable { onDeleteSection(section.id) }
                                    )
                                }
                            }
                        }
                        if (!isCollapsed) {
                            items(sectionItems, key = { "sec_${section.id}_${it.kind}_${it.id}" }) { entry ->
                                ChatRow(
                                    entry = entry,
                                    selected = selectedChatKey == "${entry.kind}:${entry.id}",
                                    sections = sections,
                                    onClick = { onOpenChat(entry.kind, entry.id) },
                                    onPin = { onPinChat(entry.kind, entry.id, !entry.pinned) },
                                    onMarkUnread = { onMarkUnread(entry.kind, entry.id, entry.unreadCount == 0) },
                                    onSnooze = { wake -> onSnoozeChat(entry.kind, entry.id, wake) },
                                    onMoveToSection = { sec -> onMoveToSection(entry.kind, entry.id, sec) },
                                    onDuplicate = { if (entry.kind == "bot") onDuplicateBot(entry.id) },
                                    onArchive = { onArchiveChat(entry.kind, entry.id, true) },
                                    onDelete = { onDeleteChat(entry.kind, entry.id) }
                                )
                            }
                        }
                    }

                    // Unsectioned chats
                    val unsectioned = unpinnedEntries.filter { entry ->
                        entry.sectionId == null || sections.none { it.id == entry.sectionId }
                    }
                    if (unsectioned.isNotEmpty()) {
                        item(key = "hdr_other") {
                            Text(
                                text = if (sections.isEmpty()) "Teammates" else "Other",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.mutedForeground,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        items(unsectioned, key = { "unsec_${it.kind}_${it.id}" }) { entry ->
                            ChatRow(
                                entry = entry,
                                selected = selectedChatKey == "${entry.kind}:${entry.id}",
                                sections = sections,
                                onClick = { onOpenChat(entry.kind, entry.id) },
                                onPin = { onPinChat(entry.kind, entry.id, !entry.pinned) },
                                onMarkUnread = { onMarkUnread(entry.kind, entry.id, entry.unreadCount == 0) },
                                onSnooze = { wake -> onSnoozeChat(entry.kind, entry.id, wake) },
                                onMoveToSection = { sec -> onMoveToSection(entry.kind, entry.id, sec) },
                                onDuplicate = { if (entry.kind == "bot") onDuplicateBot(entry.id) },
                                onArchive = { onArchiveChat(entry.kind, entry.id, true) },
                                onDelete = { onDeleteChat(entry.kind, entry.id) }
                            )
                        }
                    }

                    // Message search hits
                    if (searching && messageHits.isNotEmpty()) {
                        item(key = "hdr_hits") {
                            Text(
                                text = "Messages",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.mutedForeground,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            )
                        }
                        items(messageHits, key = { "hit_${it.id}" }) { hit ->
                            Surface(
                                onClick = { onOpenChat(hit.threadKind, hit.threadId) },
                                color = tokens.card,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = hit.senderName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.foreground
                                    )
                                    Text(
                                        text = hit.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.mutedForeground,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Snoozed shelf
                    if (snoozedEntries.isNotEmpty()) {
                        item(key = "shelf_snoozed") {
                            ShelfHeader(
                                label = "Snoozed (${snoozedEntries.size})",
                                expanded = showSnoozed,
                                onToggle = { showSnoozed = !showSnoozed }
                            )
                        }
                        if (showSnoozed) {
                            items(snoozedEntries, key = { "snz_${it.kind}_${it.id}" }) { entry ->
                                ChatRow(
                                    entry = entry,
                                    selected = selectedChatKey == "${entry.kind}:${entry.id}",
                                    sections = sections,
                                    onClick = { onOpenChat(entry.kind, entry.id) },
                                    onPin = { onPinChat(entry.kind, entry.id, !entry.pinned) },
                                    onMarkUnread = { onMarkUnread(entry.kind, entry.id, entry.unreadCount == 0) },
                                    onSnooze = { wake -> onSnoozeChat(entry.kind, entry.id, wake) },
                                    onMoveToSection = { sec -> onMoveToSection(entry.kind, entry.id, sec) },
                                    onDuplicate = { if (entry.kind == "bot") onDuplicateBot(entry.id) },
                                    onArchive = { onArchiveChat(entry.kind, entry.id, true) },
                                    onDelete = { onDeleteChat(entry.kind, entry.id) }
                                )
                            }
                        }
                    }

                    // Archived shelf
                    if (archivedEntries.isNotEmpty()) {
                        item(key = "shelf_archived") {
                            ShelfHeader(
                                label = "Archived (${archivedEntries.size})",
                                expanded = showArchived,
                                onToggle = { showArchived = !showArchived }
                            )
                        }
                        if (showArchived) {
                            items(archivedEntries, key = { "arc_${it.kind}_${it.id}" }) { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenChat(entry.kind, entry.id) }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = tokens.mutedForeground
                                    )
                                    Row {
                                        IconButton(onClick = { onArchiveChat(entry.kind, entry.id, false) }) {
                                            Icon(Icons.Outlined.Unarchive, contentDescription = "Restore", tint = tokens.foreground)
                                        }
                                        IconButton(onClick = { onDeleteChat(entry.kind, entry.id) }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = tokens.destructive)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSpaceDialog) {
        TextInputDialog(
            title = "New Space",
            label = "Space name",
            onDismiss = { showNewSpaceDialog = false },
            onConfirm = { name ->
                onCreateSpace(name)
                showNewSpaceDialog = false
            }
        )
    }

    if (showNewSectionDialog) {
        TextInputDialog(
            title = "New Section",
            label = "Section name",
            onDismiss = { showNewSectionDialog = false },
            onConfirm = { name ->
                onCreateSection(name)
                showNewSectionDialog = false
            }
        )
    }
}

@Composable
private fun SegmentTab(
    label: String,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = RakazoThemeTokens.colors
    Surface(
        onClick = onClick,
        color = if (selected) tokens.dialog else tokens.muted,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.height(34.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) tokens.foreground else tokens.mutedForeground
            )
            if (badgeCount > 0) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tokens.unread)
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.chatUserForeground
                    )
                }
            }
        }
    }
}

@Composable
private fun ShelfHeader(label: String, expanded: Boolean, onToggle: () -> Unit) {
    val tokens = RakazoThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
            contentDescription = null,
            tint = tokens.mutedForeground,
            modifier = Modifier.size(16.dp)
        )
        Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.mutedForeground)
    }
}

@Composable
private fun ChatRow(
    entry: ChatListEntry,
    selected: Boolean,
    sections: List<ChatSectionEntity>,
    onClick: () -> Unit,
    onPin: () -> Unit,
    onMarkUnread: () -> Unit,
    onSnooze: (Long) -> Unit,
    onMoveToSection: (String?) -> Unit,
    onDuplicate: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        onClick = onClick,
        color = if (selected) tokens.card else tokens.background,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_row_${entry.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (entry.bot != null) {
                BotAvatar(
                    colorId = entry.bot.colorId,
                    accessoryId = entry.bot.accessoryId,
                    size = 42.dp,
                    working = entry.working
                )
            } else {
                GroupAvatar(
                    bots = entry.groupBots,
                    size = 42.dp,
                    working = entry.working
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (entry.unreadCount > 0) FontWeight.SemiBold else FontWeight.Medium,
                        color = tokens.foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatRelativeTime(entry.lastActivityAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.unreadCount > 0) tokens.unread else tokens.faintForeground
                    )
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val previewLine = when {
                        entry.draft.isNotBlank() -> "Draft: ${entry.draft}"
                        entry.preview.isNotBlank() -> entry.preview
                        else -> entry.subtitle
                    }
                    Text(
                        text = previewLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (entry.draft.isNotBlank()) tokens.warning else tokens.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (entry.unreadCount > 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(tokens.unread)
                        )
                    }
                }
            }

            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Chat actions",
                        tint = tokens.faintForeground,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = tokens.popover
                ) {
                    DropdownMenuItem(
                        text = { Text(if (entry.pinned) "Unpin" else "Pin", color = tokens.foreground) },
                        leadingIcon = { Icon(Icons.Outlined.PushPin, contentDescription = null) },
                        onClick = { menuOpen = false; onPin() }
                    )
                    DropdownMenuItem(
                        text = { Text(if (entry.unreadCount > 0) "Mark read" else "Mark unread", color = tokens.foreground) },
                        leadingIcon = { Icon(Icons.Outlined.MarkChatUnread, contentDescription = null) },
                        onClick = { menuOpen = false; onMarkUnread() }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (entry.snoozedUntil > 0L) "Clear snooze" else "Snooze 1 hour",
                                color = tokens.foreground
                            )
                        },
                        leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            val next = if (entry.snoozedUntil > 0L) 0L else System.currentTimeMillis() + 3_600_000L
                            onSnooze(next)
                        }
                    )
                    if (sections.isNotEmpty()) {
                        sections.forEach { sec ->
                            if (sec.id != entry.sectionId) {
                                DropdownMenuItem(
                                    text = { Text("Move to ${sec.name}", color = tokens.foreground) },
                                    onClick = { menuOpen = false; onMoveToSection(sec.id) }
                                )
                            }
                        }
                    }
                    if (entry.kind == "bot") {
                        DropdownMenuItem(
                            text = { Text("Duplicate bot", color = tokens.foreground) },
                            onClick = { menuOpen = false; onDuplicate() }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Archive", color = tokens.foreground) },
                        leadingIcon = { Icon(Icons.Outlined.Archive, contentDescription = null) },
                        onClick = { menuOpen = false; onArchive() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = tokens.destructive) },
                        leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = tokens.destructive) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityFeed(
    pendingAsks: List<MessageEntity>,
    recentRuns: List<RoutineRunEntity>,
    bots: List<BotEntity>,
    onOpenThread: (kind: String, id: String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    if (pendingAsks.isEmpty() && recentRuns.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.Bolt,
            title = stringResource(R.string.empty_activity_title),
            subtitle = stringResource(R.string.empty_activity_subtitle)
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (pendingAsks.isNotEmpty()) {
            item {
                Text(
                    text = "Awaiting approval",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.warning
                )
            }
            items(pendingAsks, key = { "ask_${it.id}" }) { ask ->
                RakazoCard(onClick = { onOpenThread(ask.threadKind, ask.threadId) }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = tokens.warning
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ask.senderName, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                            Text(ask.text, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        }
                        if (ask.askToolName.isNotBlank()) {
                            StatusPill(text = ask.askToolName, color = tokens.warning)
                        }
                    }
                }
            }
        }

        if (recentRuns.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Recent routine runs",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.mutedForeground
                )
            }
            items(recentRuns, key = { "run_${it.id}" }) { run ->
                val bot = bots.find { it.id == run.botId }
                RakazoCard(onClick = { onOpenThread("bot", run.botId) }) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (bot != null) {
                            BotAvatar(bot.colorId, bot.accessoryId, size = 34.dp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(bot?.name ?: "Bot", style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                                Text(formatRelativeTime(run.startedAt), style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
                            }
                            Text(run.summary, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TextInputDialog(
    title: String,
    label: String,
    initialValue: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var value by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text(title, color = tokens.foreground) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (value.isNotBlank()) onConfirm(value.trim()) },
                enabled = value.isNotBlank()
            ) {
                Text("Save", color = tokens.foreground)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = tokens.mutedForeground)
            }
        }
    )
}
