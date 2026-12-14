package com.example.ui.screens.bots

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.BotEntity
import com.example.data.local.GroupChatEntity
import com.example.data.local.MemoryNoteEntity
import com.example.data.local.ScratchpadItemEntity
import com.example.data.model.BotAccessory
import com.example.data.model.BotColor
import com.example.data.model.BotTemplateSpec
import com.example.data.model.ComputerScope
import com.example.data.model.RakazoCatalog
import com.example.data.model.ThinkingLevel
import com.example.ui.components.BotAvatar
import com.example.ui.components.RakazoCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.screens.inbox.TextInputDialog
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RakazoThemeTokens
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewBotScreen(
    onBack: () -> Unit,
    onOpenTemplates: () -> Unit,
    onCreateBot: (
        name: String,
        roleSummary: String,
        colorId: String,
        accessoryId: String,
        modelId: String,
        thinkingLevel: String,
        instructions: String,
        computerScope: String
    ) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by rememberSaveable { mutableStateOf("") }
    var roleSummary by rememberSaveable { mutableStateOf("") }
    var colorId by rememberSaveable { mutableStateOf("cobalt") }
    var accessoryId by rememberSaveable { mutableStateOf("default") }
    var modelId by rememberSaveable { mutableStateOf("claude-sonnet-4") }
    var thinking by rememberSaveable { mutableStateOf("medium") }
    var instructions by rememberSaveable { mutableStateOf("") }
    var computerScope by rememberSaveable { mutableStateOf("team") }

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
                title = { Text("New Bot") },
                actions = {
                    TextButton(onClick = onOpenTemplates) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text("Templates", color = tokens.foreground)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                BotAvatar(colorId = colorId, accessoryId = accessoryId, size = 64.dp)
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Bot name") },
                        placeholder = { Text("e.g. Ada") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_bot_name_input")
                    )
                }
            }

            OutlinedTextField(
                value = roleSummary,
                onValueChange = { roleSummary = it },
                label = { Text("Job / Role") },
                placeholder = { Text("e.g. Weekly product metrics & triage") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SectionLabel("Identity color")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(BotColor.entries) { c ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(c.color)
                            .border(
                                width = if (c.id == colorId) 2.5.dp else 0.dp,
                                color = if (c.id == colorId) tokens.foreground else c.color,
                                shape = CircleShape
                            )
                            .clickable { colorId = c.id },
                        contentAlignment = Alignment.Center
                    ) {
                        if (c.id == colorId) {
                            Icon(Icons.Outlined.Check, contentDescription = c.label, tint = tokens.eyeLight, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            SectionLabel("Accessory")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BotAccessory.entries.forEach { acc ->
                    FilterChip(
                        selected = acc.id == accessoryId,
                        onClick = { accessoryId = acc.id },
                        label = { Text(acc.label) }
                    )
                }
            }

            SectionLabel("Model")
            val models = RakazoCatalog.providers.flatMap { it.models }.distinct()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                models.take(6).forEach { m ->
                    FilterChip(
                        selected = m == modelId,
                        onClick = { modelId = m },
                        label = { Text(m.substringAfter('/')) }
                    )
                }
            }

            SectionLabel("Thinking level")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThinkingLevel.entries.forEach { lvl ->
                    FilterChip(
                        selected = lvl.id == thinking,
                        onClick = { thinking = lvl.id },
                        label = { Text(lvl.label) }
                    )
                }
            }

            SectionLabel("Computer mode")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ComputerScope.entries.forEach { sc ->
                    FilterChip(
                        selected = sc.id == computerScope,
                        onClick = { computerScope = sc.id },
                        label = { Text(sc.label) }
                    )
                }
            }

            OutlinedTextField(
                value = instructions,
                onValueChange = { instructions = it },
                label = { Text("Instructions") },
                placeholder = { Text("Describe responsibilities, tone, and boundaries…") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onCreateBot(name, roleSummary, colorId, accessoryId, modelId, thinking, instructions, computerScope)
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_bot_submit")
            ) {
                Text("Create Bot")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    existingBots: List<BotEntity>,
    onBack: () -> Unit,
    onCreateFromTemplate: (BotTemplateSpec) -> Unit,
    onOpenBot: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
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
                title = { Text("Bot Templates") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(RakazoCatalog.botTemplates, key = { it.id }) { tpl ->
                val created = existingBots.find { it.templateId == tpl.id }
                RakazoCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BotAvatar(tpl.colorId, tpl.accessoryId, size = 44.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tpl.name, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            Text(tpl.roleSummary, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(tpl.description, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(text = tpl.defaultModel, color = tokens.statusWorking)
                        StatusPill(text = tpl.defaultRoutineName, color = tokens.success)
                    }
                    Spacer(Modifier.height(12.dp))
                    if (created != null) {
                        OutlinedButton(
                            onClick = { onOpenBot(created.id) },
                            border = BorderStroke(1.dp, tokens.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Open ${created.name}", color = tokens.foreground)
                        }
                    } else {
                        Button(
                            onClick = { onCreateFromTemplate(tpl) },
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create from template")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewGroupScreen(
    bots: List<BotEntity>,
    onBack: () -> Unit,
    onCreateGroup: (name: String, botIds: List<String>) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by rememberSaveable { mutableStateOf("") }
    var selectedIds by rememberSaveable { mutableStateOf(bots.take(2).map { it.id }.toSet()) }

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
                title = { Text("New Group Chat") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Group name") },
                placeholder = { Text("e.g. Launch Readiness") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            SectionLabel("Select teammates (${selectedIds.size})")
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(bots, key = { it.id }) { bot ->
                    val checked = bot.id in selectedIds
                    RakazoCard(
                        onClick = {
                            selectedIds = if (checked) selectedIds - bot.id else selectedIds + bot.id
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            BotAvatar(bot.colorId, bot.accessoryId, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bot.name, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                                Text(bot.roleSummary, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                            }
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedIds = if (checked) selectedIds - bot.id else selectedIds + bot.id
                                }
                            )
                        }
                    }
                }
            }
            Button(
                onClick = { onCreateGroup(name, selectedIds.toList()) },
                enabled = selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Create Group")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BotSettingsScreen(
    bot: BotEntity,
    scratchpad: List<ScratchpadItemEntity>,
    memoryNotes: List<MemoryNoteEntity>,
    onBack: () -> Unit,
    onUpdateBot: (BotEntity) -> Unit,
    onOpenComputer: () -> Unit,
    onOpenRoutines: () -> Unit,
    onSaveScratchpad: (ScratchpadItemEntity) -> Unit,
    onDeleteScratchpad: (String) -> Unit,
    onSaveMemory: (MemoryNoteEntity) -> Unit,
    onClearChat: () -> Unit,
    onDeleteBot: () -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by remember(bot.id) { mutableStateOf(bot.name) }
    var instructions by remember(bot.id) { mutableStateOf(bot.instructions) }
    var showAddWork by remember { mutableStateOf(false) }
    var showAddNote by remember { mutableStateOf(false) }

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
                title = { Text("${bot.name} Settings") },
                actions = {
                    TextButton(onClick = {
                        onUpdateBot(bot.copy(name = name.trim().ifEmpty { bot.name }, instructions = instructions))
                        onBack()
                    }) {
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
                RakazoCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        BotAvatar(bot.colorId, bot.accessoryId, size = 52.dp, working = bot.working)
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = bot.emailAddress,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.mutedForeground
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onOpenComputer,
                        border = BorderStroke(1.dp, tokens.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Computer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Computer", color = tokens.foreground)
                    }
                    OutlinedButton(
                        onClick = onOpenRoutines,
                        border = BorderStroke(1.dp, tokens.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Routines", color = tokens.foreground)
                    }
                }
            }

            item {
                RakazoCard {
                    SectionLabel("Model & Thinking")
                    val models = RakazoCatalog.providers.flatMap { it.models }.distinct().take(6)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        models.forEach { m ->
                            FilterChip(
                                selected = bot.modelId == m,
                                onClick = { onUpdateBot(bot.copy(modelId = m)) },
                                label = { Text(m.substringAfter('/')) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThinkingLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = bot.thinkingLevel == lvl.id,
                                onClick = { onUpdateBot(bot.copy(thinkingLevel = lvl.id)) },
                                label = { Text(lvl.label) }
                            )
                        }
                    }
                }
            }

            item {
                RakazoCard {
                    SectionLabel("System instructions")
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                RakazoCard {
                    ToggleRow("Notifications", bot.notificationsEnabled) {
                        onUpdateBot(bot.copy(notificationsEnabled = it))
                    }
                    HorizontalDivider(color = tokens.border, modifier = Modifier.padding(vertical = 8.dp))
                    ToggleRow("Share Space memory", bot.sharedMemoryEnabled) {
                        onUpdateBot(bot.copy(sharedMemoryEnabled = it))
                    }
                    HorizontalDivider(color = tokens.border, modifier = Modifier.padding(vertical = 8.dp))
                    ToggleRow("Read replies aloud", bot.readAloudEnabled) {
                        onUpdateBot(bot.copy(readAloudEnabled = it))
                    }
                    HorizontalDivider(color = tokens.border, modifier = Modifier.padding(vertical = 8.dp))
                    ToggleRow("Allow collaborating with other bots", bot.canDelegateToBots) {
                        onUpdateBot(bot.copy(canDelegateToBots = it))
                    }
                }
            }

            // Open work scratchpad
            item {
                RakazoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Open work", style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                        IconButton(onClick = { showAddWork = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = "Add open work", tint = tokens.foreground)
                        }
                    }
                    if (scratchpad.isEmpty()) {
                        Text("No open tasks", style = MaterialTheme.typography.bodySmall, color = tokens.faintForeground)
                    } else {
                        scratchpad.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.done,
                                    onCheckedChange = { onSaveScratchpad(item.copy(done = !item.done)) }
                                )
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (item.done) tokens.faintForeground else tokens.foreground,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteScratchpad(item.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Remove", modifier = Modifier.size(16.dp), tint = tokens.faintForeground)
                                }
                            }
                        }
                    }
                }
            }

            // Bot Memory notes
            item {
                RakazoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${bot.name} memory notes", style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                        IconButton(onClick = { showAddNote = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.Add, contentDescription = "Add memory note", tint = tokens.foreground)
                        }
                    }
                    if (memoryNotes.isEmpty()) {
                        Text("No bot-specific notes yet.", style = MaterialTheme.typography.bodySmall, color = tokens.faintForeground)
                    } else {
                        memoryNotes.forEach { note ->
                            Text(note.path, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = tokens.statusWorking)
                            Text(note.content, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onClearChat,
                        border = BorderStroke(1.dp, tokens.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear conversation", color = tokens.foreground)
                    }
                    OutlinedButton(
                        onClick = onDeleteBot,
                        border = BorderStroke(1.dp, tokens.destructive.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete ${bot.name}", color = tokens.destructive)
                    }
                }
            }
        }
    }

    if (showAddWork) {
        TextInputDialog(
            title = "Add open work",
            label = "Task title",
            onDismiss = { showAddWork = false },
            onConfirm = { title ->
                onSaveScratchpad(
                    ScratchpadItemEntity(
                        id = "sp_${UUID.randomUUID().toString().take(8)}",
                        spaceId = bot.spaceId,
                        botId = bot.id,
                        title = title
                    )
                )
                showAddWork = false
            }
        )
    }

    if (showAddNote) {
        TextInputDialog(
            title = "Add memory note",
            label = "Fact or preference",
            onDismiss = { showAddNote = false },
            onConfirm = { text ->
                onSaveMemory(
                    MemoryNoteEntity(
                        id = "mem_${UUID.randomUUID().toString().take(8)}",
                        spaceId = bot.spaceId,
                        botId = bot.id,
                        path = "${bot.name.lowercase()}/note.md",
                        content = "- $text"
                    )
                )
                showAddNote = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSettingsScreen(
    group: GroupChatEntity,
    allBots: List<BotEntity>,
    onBack: () -> Unit,
    onUpdateGroup: (GroupChatEntity) -> Unit,
    onClearChat: () -> Unit,
    onDeleteGroup: () -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by remember(group.id) { mutableStateOf(group.name) }
    var memberIds by remember(group.id) { mutableStateOf(group.memberBotIdsCsv.split(",").filter { it.isNotBlank() }.toSet()) }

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
                title = { Text("Group Settings") },
                actions = {
                    TextButton(onClick = {
                        onUpdateGroup(
                            group.copy(
                                name = name.trim().ifEmpty { group.name },
                                memberBotIdsCsv = memberIds.joinToString(",")
                            )
                        )
                        onBack()
                    }) {
                        Text("Save", color = tokens.foreground)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Group name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            SectionLabel("Members")
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(allBots, key = { it.id }) { bot ->
                    val checked = bot.id in memberIds
                    RakazoCard(onClick = { memberIds = if (checked) memberIds - bot.id else memberIds + bot.id }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BotAvatar(bot.colorId, bot.accessoryId, size = 34.dp)
                            Text(bot.name, style = MaterialTheme.typography.titleSmall, color = tokens.foreground, modifier = Modifier.weight(1f))
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { memberIds = if (checked) memberIds - bot.id else memberIds + bot.id }
                            )
                        }
                    }
                }
            }
            OutlinedButton(onClick = onClearChat, border = BorderStroke(1.dp, tokens.border), modifier = Modifier.fillMaxWidth()) {
                Text("Clear group history", color = tokens.foreground)
            }
            OutlinedButton(
                onClick = onDeleteGroup,
                border = BorderStroke(1.dp, tokens.destructive.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Delete group", color = tokens.destructive)
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = RakazoThemeTokens.colors.foreground)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
