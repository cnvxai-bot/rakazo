package com.example.ui.screens.computer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BotEntity
import com.example.data.model.ComputerScope
import com.example.data.repository.ComputerLeaseState
import com.example.ui.components.BotAvatar
import com.example.ui.components.RakazoCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StatusPill
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RakazoThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotComputerScreen(
    bot: BotEntity,
    lease: ComputerLeaseState?,
    onBack: () -> Unit,
    onTakeControl: () -> Unit,
    onHandBack: () -> Unit,
    onToggleScope: (String) -> Unit,
    onTogglePower: (Boolean) -> Unit
) {
    val tokens = RakazoThemeTokens.colors
    val hasControl = lease?.active == true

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
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BotAvatar(bot.colorId, bot.accessoryId, size = 28.dp, working = bot.computerOnline)
                        Text("${bot.name}'s Computer")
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
            RakazoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.PowerSettingsNew, contentDescription = null, tint = if (bot.computerOnline) tokens.success else tokens.mutedForeground)
                        Column {
                            Text(
                                text = if (bot.computerOnline) "Sandbox Running" else "Sandbox Sleeping",
                                style = MaterialTheme.typography.titleSmall,
                                color = tokens.foreground
                            )
                            Text(
                                text = if (hasControl) "Exclusive control held by ${lease?.holderName}" else "Lazy startup preserves home state",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasControl) tokens.warning else tokens.mutedForeground
                            )
                        }
                    }
                    Switch(checked = bot.computerOnline, onCheckedChange = onTogglePower)
                }
            }

            // Live Screen preview
            Surface(
                color = tokens.card,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (hasControl) tokens.warning else tokens.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_computer_preview),
                            contentDescription = "Bot Computer Desktop Preview",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusPill(
                                text = if (!bot.computerOnline) "Offline" else if (hasControl) "You are in control" else "Bot active",
                                color = if (!bot.computerOnline) tokens.mutedForeground else if (hasControl) tokens.warning else tokens.success
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.Public, contentDescription = null, tint = tokens.mutedForeground, modifier = Modifier.size(16.dp))
                            Text(
                                text = bot.computerUrl,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.foreground
                            )
                        }

                        if (bot.computerOnline) {
                            if (hasControl) {
                                Surface(
                                    color = tokens.background,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, tokens.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        lease?.terminalOutput?.forEach { line ->
                                            Text(
                                                text = line,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tokens.mutedForeground
                                            )
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = onHandBack,
                                    border = BorderStroke(1.dp, tokens.border),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("hand_back_control_button")
                                ) {
                                    Text("Hand back control", color = tokens.foreground)
                                }
                            } else {
                                Button(
                                    onClick = onTakeControl,
                                    colors = ButtonDefaults.buttonColors(containerColor = tokens.primary, contentColor = tokens.primaryForeground),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("take_control_button")
                                ) {
                                    Icon(Icons.Outlined.PanTool, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(8.dp))
                                    Text("Take control")
                                }
                            }
                        }
                    }
                }
            }

            RakazoCard {
                SectionLabel("Trust boundary")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComputerScope.entries.forEach { scope ->
                        FilterChip(
                            selected = bot.computerScope == scope.id,
                            onClick = { onToggleScope(scope.id) },
                            label = { Text(scope.label) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val activeScope = ComputerScope.entries.find { it.id == bot.computerScope } ?: ComputerScope.TEAM
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = tokens.mutedForeground, modifier = Modifier.size(16.dp))
                    Text(activeScope.summary, style = MaterialTheme.typography.bodySmall, color = tokens.mutedForeground)
                }
            }
        }
    }
}
