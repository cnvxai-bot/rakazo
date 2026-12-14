package com.example.ui.screens.board

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ViewKanban
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BotEntity
import com.example.data.local.TicketCommentEntity
import com.example.data.local.TicketEntity
import com.example.data.model.TicketPriority
import com.example.data.model.TicketStatus
import com.example.ui.components.BotAvatar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.RakazoCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RakazoThemeTokens

@Composable
fun BoardScreen(
    tickets: List<TicketEntity>,
    bots: List<BotEntity>,
    onOpenTicket: (String) -> Unit,
    onCreateTicket: (title: String, description: String, priority: String, assigneeBotId: String) -> Unit,
    onUpdateTicket: (TicketEntity) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var statusFilter by rememberSaveable { mutableStateOf("all") }
    var showCreate by remember { mutableStateOf(false) }

    val visibleTickets = remember(tickets, statusFilter) {
        if (statusFilter == "all") tickets.filter { it.status != "archived" }
        else tickets.filter { it.status == statusFilter }
    }

    Scaffold(
        containerColor = tokens.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreate = true },
                containerColor = tokens.primary,
                contentColor = tokens.primaryForeground,
                modifier = Modifier.testTag("board_new_ticket_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Create ticket")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Board", style = MaterialTheme.typography.headlineMedium, color = tokens.foreground)
                Text("${visibleTickets.size} tickets", style = MaterialTheme.typography.labelMedium, color = tokens.mutedForeground)
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = statusFilter == "all",
                        onClick = { statusFilter = "all" },
                        label = { Text("Active") }
                    )
                }
                items(TicketStatus.entries) { st ->
                    FilterChip(
                        selected = statusFilter == st.id,
                        onClick = { statusFilter = st.id },
                        label = { Text(st.label) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (visibleTickets.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.ViewKanban,
                    title = stringResource(R.string.empty_board_title),
                    subtitle = stringResource(R.string.empty_board_subtitle),
                    actionLabel = "New Ticket",
                    onAction = { showCreate = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleTickets, key = { it.id }) { ticket ->
                        val assignee = bots.find { it.id == ticket.assigneeBotId }
                        val status = TicketStatus.fromId(ticket.status)
                        val priority = TicketPriority.fromId(ticket.priority)
                        var statusMenu by remember { mutableStateOf(false) }

                        RakazoCard(
                            onClick = { onOpenTicket(ticket.id) },
                            modifier = Modifier.testTag("ticket_card_${ticket.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = ticket.refCode,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.faintForeground
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(text = priority.label, color = priorityColor(priority))
                                    Box {
                                        OutlinedButton(
                                            onClick = { statusMenu = true },
                                            border = BorderStroke(1.dp, tokens.border),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text(status.label, style = MaterialTheme.typography.labelSmall, color = tokens.foreground)
                                        }
                                        DropdownMenu(
                                            expanded = statusMenu,
                                            onDismissRequest = { statusMenu = false },
                                            containerColor = tokens.popover
                                        ) {
                                            TicketStatus.entries.forEach { st ->
                                                DropdownMenuItem(
                                                    text = { Text(st.label, color = tokens.foreground) },
                                                    onClick = {
                                                        statusMenu = false
                                                        onUpdateTicket(ticket.copy(status = st.id))
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(ticket.title, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            if (ticket.description.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground, maxLines = 2)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (assignee != null) {
                                        BotAvatar(assignee.colorId, assignee.accessoryId, size = 22.dp)
                                        Text(assignee.name, style = MaterialTheme.typography.labelSmall, color = tokens.mutedForeground)
                                    }
                                }
                                Text(formatRelativeTime(ticket.updatedAt), style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateTicketDialog(
            bots = bots,
            onDismiss = { showCreate = false },
            onCreate = { title, desc, priority, botId ->
                onCreateTicket(title, desc, priority, botId)
                showCreate = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TicketDetailScreen(
    ticket: TicketEntity,
    bots: List<BotEntity>,
    comments: List<TicketCommentEntity>,
    onBack: () -> Unit,
    onUpdateTicket: (TicketEntity) -> Unit,
    onDeleteTicket: (String) -> Unit,
    onAddComment: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var title by remember(ticket.id) { mutableStateOf(ticket.title) }
    var description by remember(ticket.id) { mutableStateOf(ticket.description) }
    var commentText by remember { mutableStateOf("") }

    Scaffold(
        containerColor = tokens.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = tokens.background, titleContentColor = tokens.foreground),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(ticket.refCode, fontFamily = JetBrainsMonoFontFamily) },
                actions = {
                    IconButton(onClick = { onDeleteTicket(ticket.id); onBack() }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete ticket", tint = tokens.destructive)
                    }
                    TextButton(
                        onClick = {
                            onUpdateTicket(
                                ticket.copy(
                                    title = title.trim().ifEmpty { ticket.title },
                                    description = description.trim()
                                )
                            )
                            onBack()
                        }
                    ) {
                        Text("Save", color = tokens.foreground)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                SectionLabel("Status")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TicketStatus.entries.forEach { st ->
                        FilterChip(
                            selected = ticket.status == st.id,
                            onClick = { onUpdateTicket(ticket.copy(status = st.id)) },
                            label = { Text(st.label) }
                        )
                    }
                }
            }
            item {
                SectionLabel("Priority")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TicketPriority.entries.forEach { p ->
                        FilterChip(
                            selected = ticket.priority == p.id,
                            onClick = { onUpdateTicket(ticket.copy(priority = p.id)) },
                            label = { Text(p.label) }
                        )
                    }
                }
            }
            if (bots.isNotEmpty()) {
                item {
                    SectionLabel("Assignee")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        bots.forEach { bot ->
                            FilterChip(
                                selected = ticket.assigneeBotId == bot.id,
                                onClick = { onUpdateTicket(ticket.copy(assigneeBotId = bot.id)) },
                                leadingIcon = { BotAvatar(bot.colorId, bot.accessoryId, size = 18.dp) },
                                label = { Text(bot.name) }
                            )
                        }
                    }
                }
            }
            item {
                SectionLabel("Comments (${comments.size})")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a note…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = commentText.isNotBlank(),
                        onClick = {
                            onAddComment(commentText)
                            commentText = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Post")
                    }
                }
            }
            items(comments, key = { it.id }) { comment ->
                RakazoCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(comment.authorName, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                        Text(formatRelativeTime(comment.createdAt), style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(comment.body, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateTicketDialog(
    bots: List<BotEntity>,
    onDismiss: () -> Unit,
    onCreate: (title: String, description: String, priority: String, assigneeBotId: String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("medium") }
    var assigneeId by remember { mutableStateOf(bots.firstOrNull()?.id ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text("New Ticket", color = tokens.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.testTag("ticket_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2
                )
                Text("Priority", style = MaterialTheme.typography.labelMedium, color = tokens.mutedForeground)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TicketPriority.entries.forEach { p ->
                        FilterChip(selected = priority == p.id, onClick = { priority = p.id }, label = { Text(p.label) })
                    }
                }
                if (bots.isNotEmpty()) {
                    Text("Assignee", style = MaterialTheme.typography.labelMedium, color = tokens.mutedForeground)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        bots.forEach { bot ->
                            FilterChip(
                                selected = assigneeId == bot.id,
                                onClick = { assigneeId = bot.id },
                                label = { Text(bot.name) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = { onCreate(title, description, priority, assigneeId) },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.mutedForeground) }
        }
    )
}

@Composable
private fun priorityColor(priority: TicketPriority): Color {
    val tokens = RakazoThemeTokens.colors
    return when (priority) {
        TicketPriority.URGENT -> tokens.destructive
        TicketPriority.HIGH -> tokens.warning
        TicketPriority.MEDIUM -> tokens.statusWorking
        TicketPriority.LOW -> tokens.mutedForeground
    }
}
