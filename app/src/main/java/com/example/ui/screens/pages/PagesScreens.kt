package com.example.ui.screens.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BotEntity
import com.example.data.local.PageCommentEntity
import com.example.data.local.PageEntity
import com.example.data.model.PageVisibility
import com.example.ui.components.BotAvatar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FormattedMessageText
import com.example.ui.components.RakazoCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.RakazoThemeTokens

@Composable
fun PagesScreen(
    pages: List<PageEntity>,
    bots: List<BotEntity>,
    onOpenPage: (String) -> Unit,
    onTogglePin: (PageEntity) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Pages", style = MaterialTheme.typography.headlineMedium, color = tokens.foreground)
            Text("${pages.size}", style = MaterialTheme.typography.labelMedium, color = tokens.mutedForeground)
        }

        if (pages.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.Description,
                title = stringResource(R.string.empty_pages_title),
                subtitle = stringResource(R.string.empty_pages_subtitle),
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(pages, key = { it.id }) { page ->
                    val bot = bots.find { it.id == page.botId }
                    val visLabel = PageVisibility.entries.find { it.id == page.visibility }?.label ?: "Space"
                    RakazoCard(
                        onClick = { onOpenPage(page.id) },
                        modifier = Modifier.testTag("page_card_${page.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                if (bot != null) BotAvatar(bot.colorId, bot.accessoryId, size = 30.dp)
                                Column {
                                    Text(page.title, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                                    Text(
                                        text = "${bot?.name ?: "Bot"} • ${formatRelativeTime(page.updatedAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.faintForeground
                                    )
                                }
                            }
                            IconButton(onClick = { onTogglePin(page.copy(pinned = !page.pinned)) }) {
                                Icon(
                                    imageVector = Icons.Outlined.PushPin,
                                    contentDescription = "Pin page",
                                    tint = if (page.pinned) tokens.statusWorking else tokens.faintForeground
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(page.summary, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        Spacer(Modifier.height(8.dp))
                        StatusPill(text = visLabel, color = tokens.mutedForeground)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PageViewScreen(
    page: PageEntity,
    bot: BotEntity?,
    comments: List<PageCommentEntity>,
    onBack: () -> Unit,
    onSavePage: (PageEntity) -> Unit,
    onDeletePage: (String) -> Unit,
    onAddComment: (section: String, body: String) -> Unit,
    onToggleResolve: (PageCommentEntity) -> Unit,
    onShowNotice: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var commentText by remember { mutableStateOf("") }
    var showShare by remember { mutableStateOf(false) }

    val metrics = remember(page.metricsCsv) {
        page.metricsCsv.split("|")
            .filter { it.contains(":") }
            .map { it.substringBefore(":") to it.substringAfter(":") }
    }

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
                title = { Text(page.title, maxLines = 1) },
                actions = {
                    IconButton(onClick = { showShare = !showShare }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share settings", tint = tokens.foreground)
                    }
                    IconButton(onClick = { onDeletePage(page.id); onBack() }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete page", tint = tokens.destructive)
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
            if (showShare) {
                item {
                    RakazoCard {
                        SectionLabel("Visibility & sharing")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PageVisibility.entries.forEach { vis ->
                                FilterChip(
                                    selected = page.visibility == vis.id,
                                    onClick = {
                                        onSavePage(page.copy(visibility = vis.id))
                                        onShowNotice("Visibility set to ${vis.label}")
                                    },
                                    label = { Text(vis.label) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (bot != null) BotAvatar(bot.colorId, bot.accessoryId, size = 24.dp)
                    Text(
                        text = "Built by ${bot?.name ?: "Bot"} • Updated ${formatRelativeTime(page.updatedAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.mutedForeground
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(page.summary, style = MaterialTheme.typography.bodyMedium, color = tokens.mutedForeground)
            }

            if (metrics.isNotEmpty()) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        metrics.forEach { (label, value) ->
                            Surface(
                                color = tokens.card,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, tokens.border)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = tokens.mutedForeground)
                                    Text(value, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                                }
                            }
                        }
                    }
                }
            }

            item {
                RakazoCard {
                    FormattedMessageText(text = page.markdownBody, textColor = tokens.foreground)
                }
            }

            item {
                SectionLabel("Review comments (${comments.size})")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a review note…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                onAddComment("Overview", commentText)
                                commentText = ""
                            }
                        },
                        enabled = commentText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Post")
                    }
                }
            }

            items(comments, key = { it.id }) { comment ->
                RakazoCard(onClick = { onToggleResolve(comment) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(comment.authorName, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (comment.resolved) tokens.success else tokens.faintForeground,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (comment.resolved) "Resolved" else "Tap to resolve",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (comment.resolved) tokens.success else tokens.mutedForeground
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(comment.body, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                }
            }
        }
    }
}
