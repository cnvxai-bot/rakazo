package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.ApprovalRuleEntity
import com.example.data.local.BotEntity
import com.example.data.local.MemoryNoteEntity
import com.example.data.local.ModelConnectionEntity
import com.example.data.local.SpaceEntity
import com.example.data.local.UserSessionState
import com.example.data.local.VaultItemEntity
import com.example.data.model.ApprovalMode
import com.example.data.model.RakazoCatalog
import com.example.data.model.ThemeScheme
import com.example.data.model.ToolRulePolicy
import com.example.data.model.VaultKind
import com.example.ui.components.RakazoCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.screens.inbox.TextInputDialog
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RakazoThemeTokens
import java.util.UUID
import kotlin.math.roundToInt

private val settingsCategories = listOf("General", "Models", "Approvals", "Vault", "Memory", "Spaces")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    session: UserSessionState,
    spaces: List<SpaceEntity>,
    bots: List<BotEntity>,
    modelConnections: List<ModelConnectionEntity>,
    approvalRules: List<ApprovalRuleEntity>,
    vaultItems: List<VaultItemEntity>,
    memoryNotes: List<MemoryNoteEntity>,
    onSetThemeScheme: (String) -> Unit,
    onSetShowToolActivity: (Boolean) -> Unit,
    onSetSendWithEnter: (Boolean) -> Unit,
    onSetShowBoard: (Boolean) -> Unit,
    onSetUserName: (String) -> Unit,
    onSetApprovalMode: (String) -> Unit,
    onSetSpendingLimit: (Double) -> Unit,
    onSetApprovalRule: (toolOrSite: String, policy: String) -> Unit,
    onDeleteApprovalRule: (String) -> Unit,
    onSaveModelConnection: (ModelConnectionEntity) -> Unit,
    onDeleteModelConnection: (String) -> Unit,
    onSaveVaultItem: (VaultItemEntity) -> Unit,
    onDeleteVaultItem: (String) -> Unit,
    onSaveMemoryNote: (MemoryNoteEntity) -> Unit,
    onDeleteMemoryNote: (String) -> Unit,
    onSwitchSpace: (String) -> Unit,
    onCreateSpace: (String) -> Unit,
    onRenameSpace: (String, String) -> Unit,
    onDeleteSpace: (String) -> Unit,
    onSignOut: () -> Unit,
    onShowNotice: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    val context = LocalContext.current
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }

    var showAddModel by remember { mutableStateOf(false) }
    var showAddRule by remember { mutableStateOf(false) }
    var showAddVault by remember { mutableStateOf(false) }
    var showAddMemory by remember { mutableStateOf(false) }
    var showNewSpace by remember { mutableStateOf(false) }
    var renamingSpace by remember { mutableStateOf<SpaceEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = tokens.foreground)
            StatusPill(
                text = if (session.isDemo) "Demo Workspace" else "Connected",
                color = if (session.isDemo) tokens.statusWorking else tokens.success
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(settingsCategories) { idx, label ->
                FilterChip(
                    selected = categoryIndex == idx,
                    onClick = { categoryIndex = idx },
                    label = { Text(label) },
                    modifier = Modifier.testTag("settings_tab_${label.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (categoryIndex) {
                0 -> {
                    item {
                        RakazoCard {
                            SectionLabel("Appearance")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ThemeScheme.entries.forEach { scheme ->
                                    FilterChip(
                                        selected = session.themeScheme == scheme.id,
                                        onClick = { onSetThemeScheme(scheme.id) },
                                        label = { Text(scheme.label) },
                                        modifier = Modifier.testTag("theme_chip_${scheme.id}")
                                    )
                                }
                            }
                        }
                    }
                    item {
                        RakazoCard {
                            SectionLabel("Workspace behavior")
                            SettingsToggle("Show tool activity in chat", session.showToolActivity, onSetShowToolActivity)
                            HorizontalDivider(color = tokens.border, modifier = Modifier.padding(vertical = 8.dp))
                            SettingsToggle("Send with Enter", session.sendWithEnter, onSetSendWithEnter)
                            HorizontalDivider(color = tokens.border, modifier = Modifier.padding(vertical = 8.dp))
                            SettingsToggle("Show Board tab", session.showBoard, onSetShowBoard)
                        }
                    }
                    item {
                        var nameDraft by remember(session.userName) { mutableStateOf(session.userName) }
                        RakazoCard {
                            SectionLabel("Profile & server")
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = { nameDraft = it },
                                label = { Text("Display name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${session.userEmail} • ${session.serverUrl}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.mutedForeground,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    if (nameDraft.isNotBlank()) {
                                        onSetUserName(nameDraft.trim())
                                        onShowNotice("Profile updated")
                                    }
                                }) {
                                    Text("Save", color = tokens.foreground)
                                }
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, tokens.destructive.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_sign_out_button")
                        ) {
                            Icon(Icons.Outlined.Logout, contentDescription = null, tint = tokens.destructive, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Sign out", color = tokens.destructive)
                        }
                    }
                }

                1 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Model providers", style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            OutlinedButton(onClick = { showAddModel = true }, border = BorderStroke(1.dp, tokens.border)) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Add provider", color = tokens.foreground)
                            }
                        }
                    }
                    items(modelConnections, key = { it.id }) { conn ->
                        RakazoCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(conn.label, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                                        if (conn.isDefaultChat) StatusPill(text = "Default", color = tokens.success)
                                    }
                                    Text(conn.defaultModel, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = tokens.mutedForeground)
                                    if (conn.endpointUrl.isNotBlank()) {
                                        Text(conn.endpointUrl, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
                                    }
                                }
                                Switch(
                                    checked = conn.connected,
                                    onCheckedChange = { onSaveModelConnection(conn.copy(connected = !conn.connected)) }
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!conn.isDefaultChat && conn.connected) {
                                    TextButton(onClick = {
                                        modelConnections.forEach { other ->
                                            onSaveModelConnection(other.copy(isDefaultChat = other.id == conn.id))
                                        }
                                    }) {
                                        Text("Set default", color = tokens.foreground)
                                    }
                                }
                                if (modelConnections.size > 1) {
                                    TextButton(onClick = { onDeleteModelConnection(conn.id) }) {
                                        Text("Remove", color = tokens.destructive)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        RakazoCard {
                            SectionLabel("Approval posture")
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ApprovalMode.entries.forEach { mode ->
                                    FilterChip(
                                        selected = session.approvalMode == mode.id,
                                        onClick = { onSetApprovalMode(mode.id) },
                                        label = { Text(mode.label) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            val current = ApprovalMode.entries.find { it.id == session.approvalMode } ?: ApprovalMode.ASK
                            Text(current.description, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        }
                    }
                    item {
                        RakazoCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Monthly spending limit", style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                                Text("$${session.monthlySpendingLimitUsd.roundToInt()}/mo", fontFamily = JetBrainsMonoFontFamily, color = tokens.statusWorking)
                            }
                            Slider(
                                value = session.monthlySpendingLimitUsd.toFloat(),
                                onValueChange = { onSetSpendingLimit(it.toDouble()) },
                                valueRange = 5f..500f
                            )
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Tool & site rules (${approvalRules.size})", style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            OutlinedButton(onClick = { showAddRule = true }, border = BorderStroke(1.dp, tokens.border)) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("Add rule", color = tokens.foreground)
                            }
                        }
                    }
                    items(approvalRules, key = { it.id }) { rule ->
                        RakazoCard {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rule.toolOrSite, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                                    val color = when (rule.policy) {
                                        "allow" -> tokens.success
                                        "block" -> tokens.destructive
                                        else -> tokens.warning
                                    }
                                    StatusPill(text = rule.policy.uppercase(), color = color)
                                }
                                IconButton(onClick = { onDeleteApprovalRule(rule.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete rule", tint = tokens.destructive)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        VaultSection(
                            vaultItems = vaultItems,
                            onAddClick = { showAddVault = true },
                            onSaveVaultItem = onSaveVaultItem,
                            onDeleteVaultItem = onDeleteVaultItem,
                            onShowNotice = onShowNotice
                        )
                    }
                }

                4 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Space & Bot Memory", style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(onClick = {
                                    val md = memoryNotes.joinToString("\n\n") { "## ${it.path}\n${it.content}" }
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Rakazo Memory", md))
                                    onShowNotice("Exported memory Markdown")
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Export memory", tint = tokens.foreground)
                                }
                                OutlinedButton(onClick = { showAddMemory = true }, border = BorderStroke(1.dp, tokens.border)) {
                                    Text("Add note", color = tokens.foreground)
                                }
                            }
                        }
                    }
                    items(memoryNotes, key = { it.id }) { note ->
                        val ownerName = note.botId?.let { id -> bots.find { it.id == id }?.name } ?: "Space shared"
                        RakazoCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(note.path, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                                    Text("$ownerName • v${note.revision} • ${formatRelativeTime(note.updatedAt)}", style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
                                }
                                IconButton(onClick = { onDeleteMemoryNote(note.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete note", tint = tokens.destructive)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(note.content, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        }
                    }
                }

                else -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Spaces", style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            OutlinedButton(onClick = { showNewSpace = true }, border = BorderStroke(1.dp, tokens.border)) {
                                Text("New Space", color = tokens.foreground)
                            }
                        }
                    }
                    items(spaces, key = { it.id }) { sp ->
                        val active = sp.id == session.activeSpaceId
                        RakazoCard(onClick = { onSwitchSpace(sp.id) }) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(sp.name, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                                        if (active) StatusPill(text = "Active", color = tokens.success)
                                    }
                                    Text("${sp.organizationName} • ${sp.ticketPrefix}", style = MaterialTheme.typography.labelSmall, color = tokens.mutedForeground)
                                }
                                Row {
                                    TextButton(onClick = { renamingSpace = sp }) {
                                        Text("Rename", color = tokens.foreground)
                                    }
                                    if (spaces.size > 1) {
                                        IconButton(onClick = { onDeleteSpace(sp.id) }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Delete space", tint = tokens.destructive)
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

    if (showAddModel) {
        AddModelDialog(
            spaceId = session.activeSpaceId,
            onDismiss = { showAddModel = false },
            onSave = { conn -> onSaveModelConnection(conn); showAddModel = false }
        )
    }
    if (showAddRule) {
        AddApprovalRuleDialog(
            onDismiss = { showAddRule = false },
            onSave = { tool, pol -> onSetApprovalRule(tool, pol); showAddRule = false }
        )
    }
    if (showAddVault) {
        AddVaultItemDialog(
            spaceId = session.activeSpaceId,
            onDismiss = { showAddVault = false },
            onSave = { item -> onSaveVaultItem(item); showAddVault = false }
        )
    }
    if (showAddMemory) {
        TextInputDialog(
            title = "Add Space Memory",
            label = "Durable note or preference",
            onDismiss = { showAddMemory = false },
            onConfirm = { text ->
                onSaveMemoryNote(
                    MemoryNoteEntity(
                        id = "mem_${UUID.randomUUID().toString().take(8)}",
                        spaceId = session.activeSpaceId,
                        botId = null,
                        path = "MEMORY.md",
                        content = "- $text"
                    )
                )
                showAddMemory = false
            }
        )
    }
    if (showNewSpace) {
        TextInputDialog(
            title = "New Space",
            label = "Space name",
            onDismiss = { showNewSpace = false },
            onConfirm = { name -> onCreateSpace(name); showNewSpace = false }
        )
    }
    renamingSpace?.let { target ->
        TextInputDialog(
            title = "Rename Space",
            label = "Space name",
            initialValue = target.name,
            onDismiss = { renamingSpace = null },
            onConfirm = { newName -> onRenameSpace(target.id, newName); renamingSpace = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VaultSection(
    vaultItems: List<VaultItemEntity>,
    onAddClick: () -> Unit,
    onSaveVaultItem: (VaultItemEntity) -> Unit,
    onDeleteVaultItem: (String) -> Unit,
    onShowNotice: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var selectedKind by rememberSaveable { mutableStateOf("all") }
    var revealedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmRevealItem by remember { mutableStateOf<VaultItemEntity?>(null) }

    val filtered = remember(vaultItems, selectedKind) {
        if (selectedKind == "all") vaultItems else vaultItems.filter { it.kind == selectedKind }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Credential Vault", style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
            OutlinedButton(onClick = onAddClick, border = BorderStroke(1.dp, tokens.border)) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text("Add item", color = tokens.foreground)
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = selectedKind == "all", onClick = { selectedKind = "all" }, label = { Text("All") })
            VaultKind.entries.forEach { k ->
                FilterChip(selected = selectedKind == k.id, onClick = { selectedKind = k.id }, label = { Text(k.label) })
            }
        }
        filtered.forEach { item ->
            val revealed = item.id in revealedIds
            RakazoCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, color = tokens.foreground)
                        Text(item.originOrKey, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = tokens.mutedForeground)
                    }
                    Row {
                        IconButton(onClick = {
                            if (revealed) revealedIds = revealedIds - item.id else confirmRevealItem = item
                        }) {
                            Icon(
                                imageVector = if (revealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (revealed) "Hide secret" else "Reveal secret",
                                tint = tokens.foreground
                            )
                        }
                        IconButton(onClick = { onDeleteVaultItem(item.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete item", tint = tokens.destructive)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (revealed) item.secretValue else "••••••••••••••••",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (revealed) tokens.warning else tokens.faintForeground
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = if (item.allBots) "All bots" else "Restricted",
                        color = if (item.allBots) tokens.success else tokens.mutedForeground
                    )
                    TextButton(onClick = {
                        onSaveVaultItem(item.copy(allBots = !item.allBots))
                        onShowNotice(if (!item.allBots) "Shared with all bots" else "Restricted access")
                    }) {
                        Text("Toggle bot scope", color = tokens.foreground)
                    }
                }
            }
        }
    }

    confirmRevealItem?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmRevealItem = null },
            containerColor = tokens.dialog,
            title = { Text("Reveal secret?", color = tokens.foreground) },
            text = { Text("Show the stored credential for \"${target.title}\" on screen?", color = tokens.mutedForeground) },
            confirmButton = {
                Button(
                    onClick = {
                        revealedIds = revealedIds + target.id
                        confirmRevealItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
                ) { Text("Reveal") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRevealItem = null }) { Text("Cancel", color = tokens.mutedForeground) }
            }
        )
    }
}

@Composable
private fun SettingsToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = RakazoThemeTokens.colors.foreground)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddModelDialog(spaceId: String, onDismiss: () -> Unit, onSave: (ModelConnectionEntity) -> Unit) {
    val tokens = RakazoThemeTokens.colors
    var provider by remember { mutableStateOf(RakazoCatalog.providers.first()) }
    var model by remember(provider.id) { mutableStateOf(provider.models.first()) }
    var endpoint by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text("Add Model Provider", color = tokens.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RakazoCatalog.providers.forEach { p ->
                        FilterChip(selected = provider.id == p.id, onClick = { provider = p }, label = { Text(p.name) })
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    provider.models.forEach { m ->
                        FilterChip(selected = model == m, onClick = { model = m }, label = { Text(m.substringAfter('/')) })
                    }
                }
                if (!provider.requiresApiKey) {
                    OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, label = { Text("Endpoint URL") }, placeholder = { Text("http://127.0.0.1:11434/v1") }, singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ModelConnectionEntity(
                            id = "mc_${UUID.randomUUID().toString().take(8)}",
                            spaceId = spaceId,
                            providerId = provider.id,
                            label = provider.name,
                            defaultModel = model,
                            connected = true,
                            endpointUrl = endpoint.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
            ) { Text("Connect") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.mutedForeground) } }
    )
}

@Composable
private fun AddApprovalRuleDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    val tokens = RakazoThemeTokens.colors
    var tool by remember { mutableStateOf("") }
    var policy by remember { mutableStateOf("ask") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text("New Approval Rule", color = tokens.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = tool, onValueChange = { tool = it }, label = { Text("Tool or domain") }, placeholder = { Text("e.g. github.merge_pr") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ToolRulePolicy.entries.forEach { p ->
                        FilterChip(selected = policy == p.id, onClick = { policy = p.id }, label = { Text(p.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = tool.isNotBlank(),
                onClick = { onSave(tool, policy) },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.mutedForeground) } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddVaultItemDialog(spaceId: String, onDismiss: () -> Unit, onSave: (VaultItemEntity) -> Unit) {
    val tokens = RakazoThemeTokens.colors
    var kind by remember { mutableStateOf(VaultKind.API_KEY.id) }
    var title by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text("Add Vault Item", color = tokens.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VaultKind.entries.forEach { k ->
                        FilterChip(selected = kind == k.id, onClick = { kind = k.id }, label = { Text(k.label) })
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = key, onValueChange = { key = it }, label = { Text("Site or Key name") }, singleLine = true)
                OutlinedTextField(value = value, onValueChange = { value = it }, label = { Text("Secret value") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && value.isNotBlank(),
                onClick = {
                    onSave(
                        VaultItemEntity(
                            id = "v_${UUID.randomUUID().toString().take(8)}",
                            spaceId = spaceId,
                            kind = kind,
                            title = title.trim(),
                            originOrKey = key.trim().ifEmpty { title.trim() },
                            secretValue = value.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.mutedForeground) } }
    )
}
