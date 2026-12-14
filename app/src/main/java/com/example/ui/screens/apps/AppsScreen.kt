package com.example.ui.screens.apps

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ApprovalRuleEntity
import com.example.data.local.IntegrationEntity
import com.example.data.local.McpServerEntity
import com.example.data.local.SkillEntity
import com.example.data.model.ToolRulePolicy
import com.example.ui.components.EmptyStateView
import com.example.ui.components.RakazoCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RakazoThemeTokens
import java.util.UUID

@Composable
fun AppsScreen(
    spaceId: String,
    integrations: List<IntegrationEntity>,
    approvalRules: List<ApprovalRuleEntity>,
    mcpServers: List<McpServerEntity>,
    skills: List<SkillEntity>,
    onToggleIntegration: (IntegrationEntity) -> Unit,
    onSetApprovalRule: (toolOrSite: String, policy: String) -> Unit,
    onSaveMcpServer: (McpServerEntity) -> Unit,
    onDeleteMcpServer: (String) -> Unit,
    onSaveSkill: (SkillEntity) -> Unit,
    onDeleteSkill: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddMcp by remember { mutableStateOf(false) }
    var showAddSkill by remember { mutableStateOf(false) }
    var editingSkill by remember { mutableStateOf<SkillEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Capabilities", style = MaterialTheme.typography.headlineMedium, color = tokens.foreground)
            if (selectedTab == 1 || selectedTab == 2) {
                IconButton(
                    onClick = { if (selectedTab == 1) showAddMcp = true else showAddSkill = true },
                    modifier = Modifier.testTag("apps_add_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add", tint = tokens.foreground)
                }
            }
        }

        // Sub-tab switcher: Apps | MCP | Skills
        Surface(
            color = tokens.muted,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Apps", "MCP", "Skills").forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        color = if (selected) tokens.dialog else tokens.muted,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("apps_tab_${label.lowercase()}")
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
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (selectedTab) {
            0 -> AppsCatalogList(
                integrations = integrations,
                approvalRules = approvalRules,
                onToggleIntegration = onToggleIntegration,
                onSetApprovalRule = onSetApprovalRule
            )
            1 -> McpServersList(
                servers = mcpServers,
                onToggleEnabled = { srv -> onSaveMcpServer(srv.copy(enabled = !srv.enabled)) },
                onCheckHealth = { srv ->
                    onSaveMcpServer(
                        srv.copy(
                            healthStatus = if (srv.endpoint.startsWith("https://") || srv.transport == "stdio") "healthy" else "unreachable",
                            lastCheckedAt = System.currentTimeMillis()
                        )
                    )
                },
                onDelete = onDeleteMcpServer,
                onAdd = { showAddMcp = true }
            )
            else -> SkillsList(
                skills = skills,
                onEdit = { editingSkill = it },
                onToggleShared = { sk -> onSaveSkill(sk.copy(sharedWithOrg = !sk.sharedWithOrg)) },
                onDelete = onDeleteSkill,
                onAdd = { showAddSkill = true }
            )
        }
    }

    if (showAddMcp) {
        McpServerDialog(
            spaceId = spaceId,
            onDismiss = { showAddMcp = false },
            onSave = { srv ->
                onSaveMcpServer(srv)
                showAddMcp = false
            }
        )
    }

    if (showAddSkill || editingSkill != null) {
        SkillDialog(
            spaceId = spaceId,
            existing = editingSkill,
            onDismiss = {
                showAddSkill = false
                editingSkill = null
            },
            onSave = { sk ->
                onSaveSkill(sk)
                showAddSkill = false
                editingSkill = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppsCatalogList(
    integrations: List<IntegrationEntity>,
    approvalRules: List<ApprovalRuleEntity>,
    onToggleIntegration: (IntegrationEntity) -> Unit,
    onSetApprovalRule: (String, String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var expandedId by remember { mutableStateOf<String?>(null) }

    if (integrations.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.Extension,
            title = "No integrations configured",
            subtitle = "Connect workspace apps to give your bots tool access."
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(integrations, key = { it.id }) { item ->
            val expanded = expandedId == item.id
            val tools = remember(item.toolsCsv) { item.toolsCsv.split(",").filter { it.isNotBlank() } }
            RakazoCard(
                onClick = { expandedId = if (expanded) null else item.id },
                modifier = Modifier.testTag("app_card_${item.key}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                            StatusPill(
                                text = if (item.connected) "Connected" else item.category,
                                color = if (item.connected) tokens.success else tokens.mutedForeground
                            )
                        }
                        if (item.connected && item.accountLabel.isNotBlank()) {
                            Text(item.accountLabel, style = MaterialTheme.typography.labelSmall, color = tokens.statusWorking)
                        }
                    }
                    Switch(
                        checked = item.connected,
                        onCheckedChange = { onToggleIntegration(item) },
                        modifier = Modifier.testTag("app_toggle_${item.key}")
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)

                AnimatedVisibility(visible = expanded && tools.isNotEmpty()) {
                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalDivider(color = tokens.border)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(14.dp), tint = tokens.mutedForeground)
                            Text("Tool approval rules", style = MaterialTheme.typography.labelMedium, color = tokens.mutedForeground)
                        }
                        tools.forEach { toolName ->
                            val currentPolicy = approvalRules.find { it.toolOrSite == toolName }?.policy ?: "ask"
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = toolName,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.foreground
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ToolRulePolicy.entries.forEach { policy ->
                                        FilterChip(
                                            selected = currentPolicy == policy.id,
                                            onClick = { onSetApprovalRule(toolName, policy.id) },
                                            label = { Text(policy.label) }
                                        )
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

@Composable
private fun McpServersList(
    servers: List<McpServerEntity>,
    onToggleEnabled: (McpServerEntity) -> Unit,
    onCheckHealth: (McpServerEntity) -> Unit,
    onDelete: (String) -> Unit,
    onAdd: () -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    if (servers.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.Dns,
            title = "No MCP servers",
            subtitle = "Attach external Model Context Protocol servers over HTTPS or local stdio.",
            actionLabel = "Add MCP Server",
            onAction = onAdd
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(servers, key = { it.id }) { srv ->
            RakazoCard(modifier = Modifier.testTag("mcp_card_${srv.id}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(srv.name, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                        Text(
                            text = srv.endpoint,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.mutedForeground
                        )
                    }
                    Switch(checked = srv.enabled, onCheckedChange = { onToggleEnabled(srv) })
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(
                            text = srv.healthStatus,
                            color = if (srv.healthStatus == "healthy") tokens.success else tokens.destructive
                        )
                        StatusPill(text = "${srv.toolCount} tools • ${srv.transport}", color = tokens.mutedForeground)
                    }
                    Row {
                        OutlinedButton(
                            onClick = { onCheckHealth(srv) },
                            border = BorderStroke(1.dp, tokens.border),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("Test", style = MaterialTheme.typography.labelSmall, color = tokens.foreground)
                        }
                        IconButton(onClick = { onDelete(srv.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete MCP server", tint = tokens.destructive)
                        }
                    }
                }
                Text(
                    text = "Checked ${formatRelativeTime(srv.lastCheckedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.faintForeground
                )
            }
        }
    }
}

@Composable
private fun SkillsList(
    skills: List<SkillEntity>,
    onEdit: (SkillEntity) -> Unit,
    onToggleShared: (SkillEntity) -> Unit,
    onDelete: (String) -> Unit,
    onAdd: () -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    if (skills.isEmpty()) {
        EmptyStateView(
            icon = Icons.Outlined.Psychology,
            title = "No skills yet",
            subtitle = "Create reusable playbooks and workflows for your bots.",
            actionLabel = "Create Skill",
            onAction = onAdd
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(skills, key = { it.id }) { skill ->
            RakazoCard(
                onClick = { onEdit(skill) },
                modifier = Modifier.testTag("skill_card_${skill.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = skill.name,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            color = tokens.foreground
                        )
                        Text(skill.description, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                    }
                    if (!skill.builtIn) {
                        IconButton(onClick = { onDelete(skill.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete skill", tint = tokens.destructive)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(skill.playbook, style = MaterialTheme.typography.bodySmall, color = tokens.faintForeground, maxLines = 3)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (skill.builtIn) StatusPill(text = "Built-in", color = tokens.statusWorking)
                        if (skill.sharedWithOrg) StatusPill(text = "Shared", color = tokens.success)
                    }
                    TextButton(onClick = { onToggleShared(skill) }) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.foreground)
                        Spacer(Modifier.size(4.dp))
                        Text(if (skill.sharedWithOrg) "Make private" else "Share with org", color = tokens.foreground)
                    }
                }
            }
        }
    }
}

@Composable
private fun McpServerDialog(
    spaceId: String,
    onDismiss: () -> Unit,
    onSave: (McpServerEntity) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("https://") }
    var transport by remember { mutableStateOf("https") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text("Add MCP Server", color = tokens.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Server name") }, singleLine = true)
                OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, label = { Text("Endpoint URL or command") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("https", "stdio").forEach { t ->
                        FilterChip(selected = transport == t, onClick = { transport = t }, label = { Text(t.uppercase()) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && endpoint.isNotBlank(),
                onClick = {
                    onSave(
                        McpServerEntity(
                            id = "mcp_${UUID.randomUUID().toString().take(8)}",
                            spaceId = spaceId,
                            name = name.trim(),
                            endpoint = endpoint.trim(),
                            transport = transport,
                            enabled = true,
                            toolCount = 5,
                            healthStatus = "healthy"
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.mutedForeground) }
        }
    )
}

@Composable
private fun SkillDialog(
    spaceId: String,
    existing: SkillEntity?,
    onDismiss: () -> Unit,
    onSave: (SkillEntity) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var playbook by remember { mutableStateOf(existing?.playbook ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.dialog,
        title = { Text(if (existing == null) "New Skill" else "Edit Skill", color = tokens.foreground) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Slug name") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, singleLine = true)
                OutlinedTextField(value = playbook, onValueChange = { playbook = it }, label = { Text("Playbook steps") }, minLines = 3)
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && playbook.isNotBlank(),
                onClick = {
                    onSave(
                        SkillEntity(
                            id = existing?.id ?: "sk_${UUID.randomUUID().toString().take(8)}",
                            spaceId = spaceId,
                            name = name.trim().lowercase().replace(' ', '-'),
                            description = description.trim().ifEmpty { "Custom Space skill" },
                            playbook = playbook.trim(),
                            builtIn = existing?.builtIn ?: false,
                            sharedWithOrg = existing?.sharedWithOrg ?: false
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = tokens.mutedForeground) }
        }
    )
}
