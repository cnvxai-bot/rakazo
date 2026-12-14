package com.example.ui.screens.routines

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.BotEntity
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineRunEntity
import com.example.data.model.RakazoCatalog
import com.example.data.model.RoutineRunMode
import com.example.ui.components.EmptyStateView
import com.example.ui.components.RakazoCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.RakazoThemeTokens
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutinesScreen(
    bot: BotEntity,
    routines: List<RoutineEntity>,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onOpenRoutine: (String) -> Unit,
    onToggleActive: (RoutineEntity) -> Unit,
    onRunNow: (RoutineEntity) -> Unit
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
                title = { Text("${bot.name} Routines") },
                actions = {
                    IconButton(onClick = onCreateNew, modifier = Modifier.testTag("new_routine_button")) {
                        Icon(Icons.Outlined.Add, contentDescription = "New routine")
                    }
                }
            )
        }
    ) { padding ->
        if (routines.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.Schedule,
                title = "No routines yet",
                subtitle = "Run ${bot.name} on a schedule, from an inbound email, or from a webhook.",
                actionLabel = "Create routine",
                onAction = onCreateNew,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(routines, key = { it.id }) { routine ->
                    RakazoCard(onClick = { onOpenRoutine(routine.id) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(routine.name, style = MaterialTheme.typography.titleMedium, color = tokens.foreground)
                                Text(routine.scheduleLabel, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                            }
                            Switch(
                                checked = routine.active,
                                onCheckedChange = { onToggleActive(routine) }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(routine.prompt, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground, maxLines = 2)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(
                                    text = if (routine.runMode == "in_chat") "In chat" else "Alongside",
                                    color = tokens.statusWorking
                                )
                                if (routine.lastRunAt > 0L) {
                                    StatusPill(
                                        text = "Ran ${formatRelativeTime(routine.lastRunAt)}",
                                        color = tokens.success
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { onRunNow(routine) },
                                border = BorderStroke(1.dp, tokens.border),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("run_routine_${routine.id}")
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = tokens.foreground)
                                Spacer(Modifier.size(4.dp))
                                Text("Run now", style = MaterialTheme.typography.labelMedium, color = tokens.foreground)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoutineEditorScreen(
    spaceId: String,
    botId: String,
    existing: RoutineEntity?,
    runs: List<RoutineRunEntity>,
    onBack: () -> Unit,
    onSave: (RoutineEntity) -> Unit,
    onRunNow: (RoutineEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var prompt by remember(existing?.id) { mutableStateOf(existing?.prompt ?: "") }
    var schedule by remember(existing?.id) { mutableStateOf(existing?.scheduleLabel ?: RakazoCatalog.routinePresets.first()) }
    var runMode by remember(existing?.id) { mutableStateOf(existing?.runMode ?: "alongside") }
    var endDate by remember(existing?.id) { mutableStateOf(existing?.endDateLabel ?: "") }
    var active by remember(existing?.id) { mutableStateOf(existing?.active ?: true) }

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
                title = { Text(if (existing == null) "New Routine" else existing.name) },
                actions = {
                    if (existing != null) {
                        IconButton(onClick = { onDelete(existing.id); onBack() }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete routine", tint = tokens.destructive)
                        }
                    }
                    TextButton(
                        enabled = name.isNotBlank() && prompt.isNotBlank(),
                        onClick = {
                            val entity = RoutineEntity(
                                id = existing?.id ?: "rt_${UUID.randomUUID().toString().take(8)}",
                                spaceId = spaceId,
                                botId = botId,
                                name = name.trim(),
                                prompt = prompt.trim(),
                                scheduleLabel = schedule.trim(),
                                runMode = runMode,
                                active = active,
                                endDateLabel = endDate.trim(),
                                lastRunAt = existing?.lastRunAt ?: 0L,
                                lastStatus = existing?.lastStatus ?: "idle"
                            )
                            onSave(entity)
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
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Instruction prompt") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                SectionLabel("Schedule or trigger")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RakazoCatalog.routinePresets.forEach { preset ->
                        FilterChip(
                            selected = schedule == preset,
                            onClick = { schedule = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = schedule,
                    onValueChange = { schedule = it },
                    label = { Text("Custom schedule / cron") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                SectionLabel("Execution mode")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RoutineRunMode.entries.forEach { mode ->
                        FilterChip(
                            selected = runMode == mode.id,
                            onClick = { runMode = mode.id },
                            label = { Text(mode.label) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("Optional end date (e.g. Friday)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Enabled", style = MaterialTheme.typography.bodyMedium, color = tokens.foreground)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
            }
            if (existing != null) {
                item {
                    Button(
                        onClick = { onRunNow(existing) },
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Run now")
                    }
                }
                if (runs.isNotEmpty()) {
                    item { SectionLabel("Run history") }
                    items(runs, key = { it.id }) { run ->
                        RakazoCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StatusPill(text = run.status, color = tokens.success)
                                Text(formatRelativeTime(run.startedAt), style = MaterialTheme.typography.labelSmall, color = tokens.faintForeground)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(run.summary, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                        }
                    }
                }
            }
        }
    }
}
