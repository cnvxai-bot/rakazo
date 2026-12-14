package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewKanban
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.EmptyStateView
import com.example.ui.screens.apps.AppsScreen
import com.example.ui.screens.auth.SignInScreen
import com.example.ui.screens.board.BoardScreen
import com.example.ui.screens.board.TicketDetailScreen
import com.example.ui.screens.bots.BotSettingsScreen
import com.example.ui.screens.bots.GroupSettingsScreen
import com.example.ui.screens.bots.NewBotScreen
import com.example.ui.screens.bots.NewGroupScreen
import com.example.ui.screens.bots.TemplatesScreen
import com.example.ui.screens.computer.BotComputerScreen
import com.example.ui.screens.inbox.InboxScreen
import com.example.ui.screens.pages.PageViewScreen
import com.example.ui.screens.pages.PagesScreen
import com.example.ui.screens.routines.RoutineEditorScreen
import com.example.ui.screens.routines.RoutinesScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.thread.ThreadScreen
import com.example.ui.theme.RakazoTheme
import com.example.ui.theme.RakazoThemeTokens

private data class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun RakazoApp(viewModel: RakazoViewModel = viewModel()) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val spaces by viewModel.spaces.collectAsStateWithLifecycle()
    val bots by viewModel.bots.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val sections by viewModel.sections.collectAsStateWithLifecycle()
    val pendingAsks by viewModel.pendingAsks.collectAsStateWithLifecycle()
    val recentRuns by viewModel.spaceRoutineRuns.collectAsStateWithLifecycle()
    val memoryNotes by viewModel.memoryNotes.collectAsStateWithLifecycle()
    val pages by viewModel.pages.collectAsStateWithLifecycle()
    val integrations by viewModel.integrations.collectAsStateWithLifecycle()
    val approvalRules by viewModel.approvalRules.collectAsStateWithLifecycle()
    val mcpServers by viewModel.mcpServers.collectAsStateWithLifecycle()
    val skills by viewModel.skills.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val vaultItems by viewModel.vaultItems.collectAsStateWithLifecycle()
    val modelConnections by viewModel.modelConnections.collectAsStateWithLifecycle()
    val computerLeases by viewModel.computerLeases.collectAsStateWithLifecycle()
    val notice by viewModel.notice.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(notice) {
        val msg = notice ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearNotice()
    }

    RakazoTheme(themeScheme = session.themeScheme) {
        val tokens = RakazoThemeTokens.colors
        if (!session.signedIn) {
            SignInScreen(
                busy = authBusy,
                error = authError,
                onDemoSignIn = viewModel::signInDemo,
                onServerSignIn = viewModel::signInWithServer,
                onClearError = viewModel::clearAuthError
            )
            return@RakazoTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val tabs = remember(session.showBoard) {
            buildList {
                add(TopTab("inbox", "Chats", Icons.AutoMirrored.Outlined.Chat))
                add(TopTab("pages", "Pages", Icons.Outlined.Description))
                add(TopTab("apps", "Apps", Icons.Outlined.Extension))
                if (session.showBoard) add(TopTab("board", "Board", Icons.Outlined.ViewKanban))
                add(TopTab("settings", "Settings", Icons.Outlined.Settings))
            }
        }
        val topRoutes = remember(tabs) { tabs.map { it.route }.toSet() }
        val isTopLevel = currentRoute in topRoutes

        // Split-pane selection state for wide screens
        var wideSelectedKind by rememberSaveable { mutableStateOf<String?>(null) }
        var wideSelectedId by rememberSaveable { mutableStateOf<String?>(null) }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(tokens.background)
        ) {
            val isWide = maxWidth >= 720.dp

            Scaffold(
                containerColor = tokens.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isWide && isTopLevel) {
                        NavigationBar(containerColor = tokens.sidebar) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = tokens.foreground,
                                        selectedTextColor = tokens.foreground,
                                        unselectedIconColor = tokens.mutedForeground,
                                        unselectedTextColor = tokens.mutedForeground,
                                        indicatorColor = tokens.card
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide && isTopLevel) {
                        NavigationRail(containerColor = tokens.sidebar) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = tokens.foreground,
                                        selectedTextColor = tokens.foreground,
                                        unselectedIconColor = tokens.mutedForeground,
                                        unselectedTextColor = tokens.mutedForeground,
                                        indicatorColor = tokens.card
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                        VerticalDivider(color = tokens.border)
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "inbox",
                        modifier = Modifier.weight(1f)
                    ) {
                        composable("inbox") {
                            val selectedKey = if (isWide && wideSelectedKind != null && wideSelectedId != null) {
                                "$wideSelectedKind:$wideSelectedId"
                            } else null

                            val inboxContent: @Composable (Modifier) -> Unit = { mod ->
                                Box(modifier = mod) {
                                    InboxScreen(
                                        spaces = spaces,
                                        activeSpaceId = session.activeSpaceId,
                                        bots = bots,
                                        groups = groups,
                                        sections = sections,
                                        collapsedSections = session.collapsedSections,
                                        pendingAsks = pendingAsks,
                                        recentRuns = recentRuns,
                                        selectedChatKey = selectedKey,
                                        onSwitchSpace = viewModel::switchSpace,
                                        onCreateSpace = { name -> viewModel.createSpace(name) },
                                        onOpenChat = { kind, id ->
                                            if (isWide) {
                                                wideSelectedKind = kind
                                                wideSelectedId = id
                                            } else {
                                                navController.navigate("chat/$kind/$id")
                                            }
                                        },
                                        onOpenNewBot = { navController.navigate("new_bot") },
                                        onOpenTemplates = { navController.navigate("templates") },
                                        onOpenNewGroup = { navController.navigate("new_group") },
                                        onCreateSection = viewModel::createSection,
                                        onToggleSection = viewModel::toggleSectionCollapse,
                                        onDeleteSection = viewModel::deleteSection,
                                        onPinChat = viewModel::pinChat,
                                        onMarkUnread = viewModel::markUnread,
                                        onSnoozeChat = viewModel::snoozeChat,
                                        onMoveToSection = viewModel::moveChatToSection,
                                        onArchiveChat = viewModel::archiveChat,
                                        onDeleteChat = { k, id ->
                                            if (wideSelectedKind == k && wideSelectedId == id) {
                                                wideSelectedKind = null
                                                wideSelectedId = null
                                            }
                                            viewModel.deleteChat(k, id)
                                        },
                                        onDuplicateBot = { botId -> viewModel.duplicateBot(botId) },
                                        onSearchMessages = viewModel::searchMessages
                                    )
                                }
                            }

                            if (isWide) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    inboxContent(Modifier.width(350.dp).fillMaxHeight())
                                    VerticalDivider(color = tokens.border)
                                    val wKind = wideSelectedKind
                                    val wId = wideSelectedId
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                        if (wKind != null && wId != null) {
                                            ThreadRouteContent(
                                                kind = wKind,
                                                id = wId,
                                                viewModel = viewModel,
                                                showToolActivity = session.showToolActivity,
                                                showBackButton = false,
                                                onBack = {
                                                    wideSelectedKind = null
                                                    wideSelectedId = null
                                                },
                                                onNavigate = { route -> navController.navigate(route) }
                                            )
                                        } else {
                                            EmptyStateView(
                                                icon = Icons.AutoMirrored.Outlined.Chat,
                                                title = stringResource(R.string.choose_chat_placeholder),
                                                subtitle = "Select a bot or group chat from your inbox to view messages and approvals.",
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            } else {
                                inboxContent(Modifier.fillMaxSize())
                            }
                        }

                        composable(
                            route = "chat/{kind}/{id}",
                            arguments = listOf(
                                navArgument("kind") { type = NavType.StringType },
                                navArgument("id") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val kind = entry.arguments?.getString("kind") ?: "bot"
                            val id = entry.arguments?.getString("id") ?: ""
                            ThreadRouteContent(
                                kind = kind,
                                id = id,
                                viewModel = viewModel,
                                showToolActivity = session.showToolActivity,
                                showBackButton = true,
                                onBack = { navController.popBackStack() },
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        composable("new_bot") {
                            NewBotScreen(
                                onBack = { navController.popBackStack() },
                                onOpenTemplates = { navController.navigate("templates") },
                                onCreateBot = { name, role, color, acc, model, thinking, instr, scope ->
                                    viewModel.createBot(name, role, color, acc, model, thinking, instr, scope) { botId ->
                                        navController.popBackStack()
                                        if (isWide) {
                                            wideSelectedKind = "bot"
                                            wideSelectedId = botId
                                        } else {
                                            navController.navigate("chat/bot/$botId")
                                        }
                                    }
                                }
                            )
                        }

                        composable("templates") {
                            TemplatesScreen(
                                existingBots = bots,
                                onBack = { navController.popBackStack() },
                                onCreateFromTemplate = { spec ->
                                    viewModel.createFromTemplate(spec) { botId ->
                                        navController.popBackStack()
                                        if (isWide) {
                                            wideSelectedKind = "bot"
                                            wideSelectedId = botId
                                        } else {
                                            navController.navigate("chat/bot/$botId")
                                        }
                                    }
                                },
                                onOpenBot = { botId ->
                                    navController.popBackStack()
                                    navController.navigate("chat/bot/$botId")
                                }
                            )
                        }

                        composable("new_group") {
                            NewGroupScreen(
                                bots = bots,
                                onBack = { navController.popBackStack() },
                                onCreateGroup = { name, botIds ->
                                    viewModel.createGroupChat(name, botIds) { grpId ->
                                        navController.popBackStack()
                                        if (isWide) {
                                            wideSelectedKind = "group"
                                            wideSelectedId = grpId
                                        } else {
                                            navController.navigate("chat/group/$grpId")
                                        }
                                    }
                                }
                            )
                        }

                        composable(
                            route = "bot_settings/{botId}",
                            arguments = listOf(navArgument("botId") { type = NavType.StringType })
                        ) { entry ->
                            val botId = entry.arguments?.getString("botId") ?: ""
                            val bot by viewModel.observeBot(botId).collectAsStateWithLifecycle(initialValue = null)
                            val scratchpad by viewModel.observeScratchpad(botId).collectAsStateWithLifecycle(initialValue = emptyList())
                            val botNotes by viewModel.observeBotMemoryNotes(botId).collectAsStateWithLifecycle(initialValue = emptyList())
                            bot?.let { currentBot ->
                                BotSettingsScreen(
                                    bot = currentBot,
                                    scratchpad = scratchpad,
                                    memoryNotes = botNotes,
                                    onBack = { navController.popBackStack() },
                                    onUpdateBot = viewModel::updateBot,
                                    onOpenComputer = { navController.navigate("bot_computer/$botId") },
                                    onOpenRoutines = { navController.navigate("bot_routines/$botId") },
                                    onSaveScratchpad = viewModel::saveScratchpadItem,
                                    onDeleteScratchpad = viewModel::deleteScratchpadItem,
                                    onSaveMemory = viewModel::saveMemoryNote,
                                    onClearChat = { viewModel.clearThread("bot", botId) },
                                    onDeleteBot = {
                                        viewModel.deleteChat("bot", botId)
                                        navController.popBackStack("inbox", inclusive = false)
                                    }
                                )
                            }
                        }

                        composable(
                            route = "group_settings/{groupId}",
                            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
                        ) { entry ->
                            val groupId = entry.arguments?.getString("groupId") ?: ""
                            val group by viewModel.observeGroup(groupId).collectAsStateWithLifecycle(initialValue = null)
                            group?.let { currentGroup ->
                                GroupSettingsScreen(
                                    group = currentGroup,
                                    allBots = bots,
                                    onBack = { navController.popBackStack() },
                                    onUpdateGroup = viewModel::updateGroup,
                                    onClearChat = { viewModel.clearThread("group", groupId) },
                                    onDeleteGroup = {
                                        viewModel.deleteChat("group", groupId)
                                        navController.popBackStack("inbox", inclusive = false)
                                    }
                                )
                            }
                        }

                        composable(
                            route = "bot_computer/{botId}",
                            arguments = listOf(navArgument("botId") { type = NavType.StringType })
                        ) { entry ->
                            val botId = entry.arguments?.getString("botId") ?: ""
                            val bot by viewModel.observeBot(botId).collectAsStateWithLifecycle(initialValue = null)
                            bot?.let { currentBot ->
                                BotComputerScreen(
                                    bot = currentBot,
                                    lease = computerLeases[botId],
                                    onBack = { navController.popBackStack() },
                                    onTakeControl = { viewModel.takeComputerControl(botId) },
                                    onHandBack = { viewModel.handBackComputerControl(botId) },
                                    onToggleScope = { scope -> viewModel.toggleComputerScope(botId, scope) },
                                    onTogglePower = { online -> viewModel.toggleComputerPower(botId, online) }
                                )
                            }
                        }

                        composable(
                            route = "bot_routines/{botId}",
                            arguments = listOf(navArgument("botId") { type = NavType.StringType })
                        ) { entry ->
                            val botId = entry.arguments?.getString("botId") ?: ""
                            val bot by viewModel.observeBot(botId).collectAsStateWithLifecycle(initialValue = null)
                            val routines by viewModel.observeBotRoutines(botId).collectAsStateWithLifecycle(initialValue = emptyList())
                            bot?.let { currentBot ->
                                RoutinesScreen(
                                    bot = currentBot,
                                    routines = routines,
                                    onBack = { navController.popBackStack() },
                                    onCreateNew = { navController.navigate("routine_editor/$botId/new") },
                                    onOpenRoutine = { rtId -> navController.navigate("routine_editor/$botId/$rtId") },
                                    onToggleActive = viewModel::toggleRoutineActive,
                                    onRunNow = viewModel::runRoutineNow
                                )
                            }
                        }

                        composable(
                            route = "routine_editor/{botId}/{routineId}",
                            arguments = listOf(
                                navArgument("botId") { type = NavType.StringType },
                                navArgument("routineId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val botId = entry.arguments?.getString("botId") ?: ""
                            val routineId = entry.arguments?.getString("routineId") ?: "new"
                            val routines by viewModel.observeBotRoutines(botId).collectAsStateWithLifecycle(initialValue = emptyList())
                            val existing = if (routineId == "new") null else routines.find { it.id == routineId }
                            val runs by viewModel.observeRoutineRuns(routineId).collectAsStateWithLifecycle(initialValue = emptyList())
                            RoutineEditorScreen(
                                spaceId = session.activeSpaceId,
                                botId = botId,
                                existing = existing,
                                runs = runs,
                                onBack = { navController.popBackStack() },
                                onSave = viewModel::saveRoutine,
                                onRunNow = viewModel::runRoutineNow,
                                onDelete = viewModel::deleteRoutine
                            )
                        }

                        composable("pages") {
                            PagesScreen(
                                pages = pages,
                                bots = bots,
                                onOpenPage = { pageId -> navController.navigate("page_view/$pageId") },
                                onTogglePin = viewModel::savePage
                            )
                        }

                        composable(
                            route = "page_view/{pageId}",
                            arguments = listOf(navArgument("pageId") { type = NavType.StringType })
                        ) { entry ->
                            val pageId = entry.arguments?.getString("pageId") ?: ""
                            val page by viewModel.observePage(pageId).collectAsStateWithLifecycle(initialValue = null)
                            val comments by viewModel.observePageComments(pageId).collectAsStateWithLifecycle(initialValue = emptyList())
                            page?.let { p ->
                                PageViewScreen(
                                    page = p,
                                    bot = bots.find { it.id == p.botId },
                                    comments = comments,
                                    onBack = { navController.popBackStack() },
                                    onSavePage = viewModel::savePage,
                                    onDeletePage = viewModel::deletePage,
                                    onAddComment = { sec, body -> viewModel.addPageComment(pageId, sec, body) },
                                    onToggleResolve = viewModel::toggleCommentResolved,
                                    onShowNotice = viewModel::showNotice
                                )
                            }
                        }

                        composable("apps") {
                            AppsScreen(
                                spaceId = session.activeSpaceId,
                                integrations = integrations,
                                approvalRules = approvalRules,
                                mcpServers = mcpServers,
                                skills = skills,
                                onToggleIntegration = viewModel::toggleIntegration,
                                onSetApprovalRule = viewModel::setApprovalRule,
                                onSaveMcpServer = viewModel::saveMcpServer,
                                onDeleteMcpServer = viewModel::deleteMcpServer,
                                onSaveSkill = viewModel::saveSkill,
                                onDeleteSkill = viewModel::deleteSkill
                            )
                        }

                        composable("board") {
                            BoardScreen(
                                tickets = tickets,
                                bots = bots,
                                onOpenTicket = { id -> navController.navigate("ticket/$id") },
                                onCreateTicket = { title, desc, priority, botId ->
                                    viewModel.createTicket(title, desc, priority, botId)
                                },
                                onUpdateTicket = viewModel::updateTicket
                            )
                        }

                        composable(
                            route = "ticket/{ticketId}",
                            arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
                        ) { entry ->
                            val ticketId = entry.arguments?.getString("ticketId") ?: ""
                            val ticket by viewModel.observeTicket(ticketId).collectAsStateWithLifecycle(initialValue = null)
                            val comments by viewModel.observeTicketComments(ticketId).collectAsStateWithLifecycle(initialValue = emptyList())
                            ticket?.let { t ->
                                TicketDetailScreen(
                                    ticket = t,
                                    bots = bots,
                                    comments = comments,
                                    onBack = { navController.popBackStack() },
                                    onUpdateTicket = viewModel::updateTicket,
                                    onDeleteTicket = viewModel::deleteTicket,
                                    onAddComment = { body -> viewModel.addTicketComment(ticketId, body) }
                                )
                            }
                        }

                        composable("settings") {
                            SettingsScreen(
                                session = session,
                                spaces = spaces,
                                bots = bots,
                                modelConnections = modelConnections,
                                approvalRules = approvalRules,
                                vaultItems = vaultItems,
                                memoryNotes = memoryNotes,
                                onSetThemeScheme = viewModel::setThemeScheme,
                                onSetShowToolActivity = viewModel::setShowToolActivity,
                                onSetSendWithEnter = viewModel::setSendWithEnter,
                                onSetShowBoard = viewModel::setShowBoard,
                                onSetUserName = viewModel::setUserName,
                                onSetApprovalMode = viewModel::setApprovalMode,
                                onSetSpendingLimit = viewModel::setSpendingLimit,
                                onSetApprovalRule = viewModel::setApprovalRule,
                                onDeleteApprovalRule = viewModel::deleteApprovalRule,
                                onSaveModelConnection = viewModel::saveModelConnection,
                                onDeleteModelConnection = viewModel::deleteModelConnection,
                                onSaveVaultItem = viewModel::saveVaultItem,
                                onDeleteVaultItem = viewModel::deleteVaultItem,
                                onSaveMemoryNote = viewModel::saveMemoryNote,
                                onDeleteMemoryNote = viewModel::deleteMemoryNote,
                                onSwitchSpace = viewModel::switchSpace,
                                onCreateSpace = { name -> viewModel.createSpace(name) },
                                onRenameSpace = viewModel::renameSpace,
                                onDeleteSpace = viewModel::deleteSpace,
                                onSignOut = viewModel::signOut,
                                onShowNotice = viewModel::showNotice
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadRouteContent(
    kind: String,
    id: String,
    viewModel: RakazoViewModel,
    showToolActivity: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val bot by viewModel.observeBot(id).collectAsStateWithLifecycle(initialValue = null)
    val group by viewModel.observeGroup(id).collectAsStateWithLifecycle(initialValue = null)
    val allBots by viewModel.bots.collectAsStateWithLifecycle()
    val messages by viewModel.observeMessages(id).collectAsStateWithLifecycle(initialValue = emptyList())

    val memberBots = remember(group, allBots) {
        val ids = group?.memberBotIdsCsv?.split(",")?.toSet().orEmpty()
        allBots.filter { it.id in ids }
    }
    val title = bot?.name ?: group?.name ?: "Chat"

    ThreadScreen(
        kind = kind,
        id = id,
        bot = if (kind == "bot") bot else null,
        group = if (kind == "group") group else null,
        groupMemberBots = memberBots,
        messages = messages,
        showToolActivity = showToolActivity,
        showBackButton = showBackButton,
        onBack = onBack,
        onOpenSettings = {
            if (kind == "bot") onNavigate("bot_settings/$id") else onNavigate("group_settings/$id")
        },
        onOpenComputer = { botId -> onNavigate("bot_computer/$botId") },
        onOpenRoutines = { botId -> onNavigate("bot_routines/$botId") },
        onOpenPage = { pageId -> onNavigate("page_view/$pageId") },
        onSaveDraft = { draft -> viewModel.saveDraft(kind, id, draft) },
        onSendMessage = { text, uri, label, reply ->
            viewModel.sendMessage(id, kind, text, uri, label, reply)
        },
        onAnswerAskCard = viewModel::answerAskCard,
        onToggleReaction = viewModel::toggleMessageReaction,
        onTogglePin = viewModel::toggleMessagePin,
        onExportMarkdown = { viewModel.exportThreadMarkdown(id, title) },
        onShowNotice = viewModel::showNotice
    )
}
