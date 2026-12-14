package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RakazoApplication
import com.example.data.local.ApprovalRuleEntity
import com.example.data.local.BotEntity
import com.example.data.local.ChatSectionEntity
import com.example.data.local.GroupChatEntity
import com.example.data.local.IntegrationEntity
import com.example.data.local.McpServerEntity
import com.example.data.local.MemoryNoteEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ModelConnectionEntity
import com.example.data.local.PageCommentEntity
import com.example.data.local.PageEntity
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineRunEntity
import com.example.data.local.ScratchpadItemEntity
import com.example.data.local.SkillEntity
import com.example.data.local.SpaceEntity
import com.example.data.local.TicketCommentEntity
import com.example.data.local.TicketEntity
import com.example.data.local.UserSessionState
import com.example.data.local.VaultItemEntity
import com.example.data.model.BotTemplateSpec
import com.example.data.repository.ComputerLeaseState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RakazoViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as RakazoApplication).repository

    val session: StateFlow<UserSessionState> = repo.session.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        UserSessionState()
    )

    private val activeSpaceId: Flow<String> = session.map { it.activeSpaceId }.distinctUntilChanged()

    val spaces: StateFlow<List<SpaceEntity>> = repo.observeSpaces()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bots: StateFlow<List<BotEntity>> = activeSpaceId
        .flatMapLatest { repo.observeBots(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groups: StateFlow<List<GroupChatEntity>> = activeSpaceId
        .flatMapLatest { repo.observeGroups(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sections: StateFlow<List<ChatSectionEntity>> = activeSpaceId
        .flatMapLatest { repo.observeSections(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingAsks: StateFlow<List<MessageEntity>> = activeSpaceId
        .flatMapLatest { repo.observePendingAsks(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spaceRoutines: StateFlow<List<RoutineEntity>> = activeSpaceId
        .flatMapLatest { repo.observeRoutinesInSpace(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spaceRoutineRuns: StateFlow<List<RoutineRunEntity>> = activeSpaceId
        .flatMapLatest { repo.observeSpaceRoutineRuns(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memoryNotes: StateFlow<List<MemoryNoteEntity>> = activeSpaceId
        .flatMapLatest { repo.observeMemoryNotes(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pages: StateFlow<List<PageEntity>> = activeSpaceId
        .flatMapLatest { repo.observePages(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val integrations: StateFlow<List<IntegrationEntity>> = activeSpaceId
        .flatMapLatest { repo.observeIntegrations(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvalRules: StateFlow<List<ApprovalRuleEntity>> = activeSpaceId
        .flatMapLatest { repo.observeApprovalRules(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mcpServers: StateFlow<List<McpServerEntity>> = activeSpaceId
        .flatMapLatest { repo.observeMcpServers(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skills: StateFlow<List<SkillEntity>> = activeSpaceId
        .flatMapLatest { repo.observeSkills(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tickets: StateFlow<List<TicketEntity>> = activeSpaceId
        .flatMapLatest { repo.observeTickets(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultItems: StateFlow<List<VaultItemEntity>> = activeSpaceId
        .flatMapLatest { repo.observeVaultItems(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val modelConnections: StateFlow<List<ModelConnectionEntity>> = activeSpaceId
        .flatMapLatest { repo.observeModelConnections(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val computerLeases: StateFlow<Map<String, ComputerLeaseState>> = repo.computerLeases

    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    fun showNotice(message: String) {
        _notice.value = message
    }

    fun clearNotice() {
        _notice.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signInDemo() {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            repo.signInDemo()
            _authBusy.value = false
        }
    }

    fun signInWithServer(serverUrl: String, email: String, password: String) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            val res = repo.signInWithServer(serverUrl, email, password)
            _authBusy.value = false
            res.onSuccess { msg -> showNotice(msg) }
                .onFailure { err -> _authError.value = err.message ?: "Sign-in failed" }
        }
    }

    fun signOut() {
        viewModelScope.launch { repo.signOut() }
    }

    // Spaces
    fun switchSpace(spaceId: String) {
        viewModelScope.launch { repo.switchSpace(spaceId) }
    }

    fun createSpace(name: String, orgName: String = "Rakazo Workspace") {
        viewModelScope.launch {
            val s = repo.createSpace(name, orgName)
            showNotice("Switched to ${s.name}")
        }
    }

    fun renameSpace(spaceId: String, name: String) {
        viewModelScope.launch { repo.renameSpace(spaceId, name) }
    }

    fun deleteSpace(spaceId: String) {
        viewModelScope.launch { repo.deleteSpace(spaceId) }
    }

    // Chat organization
    fun toggleSectionCollapse(sectionId: String) {
        viewModelScope.launch {
            repo.toggleSectionCollapse(session.value.activeSpaceId, sectionId)
        }
    }

    fun createSection(name: String) {
        viewModelScope.launch {
            repo.createSection(session.value.activeSpaceId, name)
        }
    }

    fun renameSection(section: ChatSectionEntity, name: String) {
        viewModelScope.launch { repo.renameSection(section, name) }
    }

    fun deleteSection(sectionId: String) {
        viewModelScope.launch { repo.deleteSection(sectionId) }
    }

    fun pinChat(kind: String, id: String, pinned: Boolean) {
        viewModelScope.launch { repo.pinChat(kind, id, pinned) }
    }

    fun markUnread(kind: String, id: String, unread: Boolean) {
        viewModelScope.launch { repo.markUnread(kind, id, unread) }
    }

    fun snoozeChat(kind: String, id: String, wakeAtMs: Long) {
        viewModelScope.launch {
            repo.snoozeChat(kind, id, wakeAtMs)
            showNotice(if (wakeAtMs > 0L) "Chat snoozed" else "Snooze cleared")
        }
    }

    fun moveChatToSection(kind: String, id: String, sectionId: String?) {
        viewModelScope.launch { repo.moveChatToSection(kind, id, sectionId) }
    }

    fun archiveChat(kind: String, id: String, archived: Boolean) {
        viewModelScope.launch {
            repo.archiveChat(kind, id, archived)
            showNotice(if (archived) "Archived" else "Restored")
        }
    }

    fun deleteChat(kind: String, id: String) {
        viewModelScope.launch {
            repo.deleteChat(kind, id)
            showNotice("Deleted")
        }
    }

    fun duplicateBot(botId: String, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            val copy = repo.duplicateBot(botId)
            if (copy != null) {
                showNotice("Created ${copy.name}")
                onDone(copy.id)
            }
        }
    }

    fun saveDraft(kind: String, id: String, draft: String) {
        viewModelScope.launch { repo.saveDraft(kind, id, draft) }
    }

    fun clearThread(kind: String, id: String) {
        viewModelScope.launch {
            repo.clearThread(session.value.activeSpaceId, kind, id)
            showNotice("Conversation cleared")
        }
    }

    // Bots & Groups
    fun observeBot(botId: String): Flow<BotEntity?> = repo.observeBot(botId)
    fun observeGroup(groupId: String): Flow<GroupChatEntity?> = repo.observeGroup(groupId)

    fun createBot(
        name: String,
        roleSummary: String,
        colorId: String,
        accessoryId: String,
        modelId: String,
        thinkingLevel: String,
        instructions: String,
        computerScope: String,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val bot = repo.createBot(
                spaceId = session.value.activeSpaceId,
                name = name,
                roleSummary = roleSummary,
                colorId = colorId,
                accessoryId = accessoryId,
                modelId = modelId,
                thinkingLevel = thinkingLevel,
                instructions = instructions,
                computerScope = computerScope
            )
            onCreated(bot.id)
        }
    }

    fun createFromTemplate(spec: BotTemplateSpec, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val bot = repo.createBotFromTemplate(session.value.activeSpaceId, spec)
            showNotice("Created ${bot.name} (routine paused by default)")
            onCreated(bot.id)
        }
    }

    fun updateBot(bot: BotEntity) {
        viewModelScope.launch { repo.updateBot(bot) }
    }

    fun createGroupChat(name: String, botIds: List<String>, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val group = repo.createGroupChat(session.value.activeSpaceId, name, botIds)
            onCreated(group.id)
        }
    }

    fun updateGroup(group: GroupChatEntity) {
        viewModelScope.launch { repo.updateGroup(group) }
    }

    // Thread & Messages
    fun observeMessages(threadId: String): Flow<List<MessageEntity>> =
        activeSpaceId.flatMapLatest { repo.observeMessages(it, threadId) }

    fun sendMessage(
        threadId: String,
        threadKind: String,
        text: String,
        attachmentUri: String? = null,
        attachmentLabel: String? = null,
        replyToText: String? = null
    ) {
        viewModelScope.launch {
            repo.sendMessage(
                spaceId = session.value.activeSpaceId,
                threadId = threadId,
                threadKind = threadKind,
                text = text,
                attachmentUri = attachmentUri,
                attachmentLabel = attachmentLabel,
                replyToText = replyToText
            )
        }
    }

    fun answerAskCard(messageId: String, optionId: String, optionLabel: String) {
        viewModelScope.launch { repo.answerAskCard(messageId, optionId, optionLabel) }
    }

    fun toggleMessageReaction(messageId: String, emoji: String) {
        viewModelScope.launch { repo.toggleMessageReaction(messageId, emoji) }
    }

    fun toggleMessagePin(messageId: String) {
        viewModelScope.launch { repo.toggleMessagePin(messageId) }
    }

    suspend fun exportThreadMarkdown(threadId: String, title: String): String =
        repo.exportThreadMarkdown(session.value.activeSpaceId, threadId, title)

    suspend fun searchMessages(query: String): List<MessageEntity> =
        repo.searchMessages(session.value.activeSpaceId, query)

    // Computer
    fun takeComputerControl(botId: String) {
        repo.takeComputerControl(botId, session.value.userName)
    }

    fun handBackComputerControl(botId: String) {
        repo.handBackComputerControl(botId)
    }

    fun toggleComputerScope(botId: String, scope: String) {
        viewModelScope.launch { repo.toggleComputerScope(botId, scope) }
    }

    fun toggleComputerPower(botId: String, online: Boolean) {
        viewModelScope.launch { repo.toggleComputerPower(botId, online) }
    }

    // Routines
    fun observeBotRoutines(botId: String): Flow<List<RoutineEntity>> = repo.observeBotRoutines(botId)
    fun observeRoutineRuns(routineId: String): Flow<List<RoutineRunEntity>> = repo.observeRoutineRuns(routineId)

    fun saveRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            repo.saveRoutine(routine)
            showNotice("Routine saved")
        }
    }

    fun toggleRoutineActive(routine: RoutineEntity) {
        viewModelScope.launch { repo.toggleRoutineActive(routine) }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            repo.deleteRoutine(routineId)
            showNotice("Routine deleted")
        }
    }

    fun runRoutineNow(routine: RoutineEntity) {
        viewModelScope.launch {
            repo.runRoutineNow(routine)
            showNotice("${routine.name} finished")
        }
    }

    // Memory & Scratchpad
    fun observeBotMemoryNotes(botId: String): Flow<List<MemoryNoteEntity>> = repo.observeBotMemoryNotes(botId)
    fun observeScratchpad(botId: String): Flow<List<ScratchpadItemEntity>> = repo.observeScratchpad(botId)

    fun saveMemoryNote(note: MemoryNoteEntity) {
        viewModelScope.launch {
            repo.saveMemoryNote(note)
            showNotice("Memory note saved")
        }
    }

    fun deleteMemoryNote(noteId: String) {
        viewModelScope.launch { repo.deleteMemoryNote(noteId) }
    }

    fun saveScratchpadItem(item: ScratchpadItemEntity) {
        viewModelScope.launch { repo.saveScratchpadItem(item) }
    }

    fun deleteScratchpadItem(itemId: String) {
        viewModelScope.launch { repo.deleteScratchpadItem(itemId) }
    }

    // Pages
    fun observePage(pageId: String): Flow<PageEntity?> = repo.observePage(pageId)
    fun observePageComments(pageId: String): Flow<List<PageCommentEntity>> = repo.observePageComments(pageId)

    fun savePage(page: PageEntity) {
        viewModelScope.launch { repo.savePage(page) }
    }

    fun deletePage(pageId: String) {
        viewModelScope.launch {
            repo.deletePage(pageId)
            showNotice("Page deleted")
        }
    }

    fun addPageComment(pageId: String, section: String, body: String) {
        viewModelScope.launch {
            repo.addPageComment(pageId, section, session.value.userName, body)
        }
    }

    fun toggleCommentResolved(comment: PageCommentEntity) {
        viewModelScope.launch { repo.toggleCommentResolved(comment) }
    }

    // Integrations, Approvals, MCP, Skills
    fun toggleIntegration(integration: IntegrationEntity) {
        viewModelScope.launch {
            repo.toggleIntegration(integration, session.value.userEmail)
            showNotice(if (!integration.connected) "Connected ${integration.name}" else "Disconnected ${integration.name}")
        }
    }

    fun setApprovalRule(toolOrSite: String, policy: String) {
        viewModelScope.launch {
            repo.setApprovalRule(session.value.activeSpaceId, toolOrSite, policy)
        }
    }

    fun deleteApprovalRule(ruleId: String) {
        viewModelScope.launch { repo.deleteApprovalRule(ruleId) }
    }

    fun saveMcpServer(server: McpServerEntity) {
        viewModelScope.launch {
            repo.saveMcpServer(server)
            showNotice("Saved ${server.name}")
        }
    }

    fun deleteMcpServer(serverId: String) {
        viewModelScope.launch { repo.deleteMcpServer(serverId) }
    }

    fun saveSkill(skill: SkillEntity) {
        viewModelScope.launch {
            repo.saveSkill(skill)
            showNotice("Saved skill ${skill.name}")
        }
    }

    fun deleteSkill(skillId: String) {
        viewModelScope.launch { repo.deleteSkill(skillId) }
    }

    // Board & Tickets
    fun observeTicket(ticketId: String): Flow<TicketEntity?> = repo.observeTicket(ticketId)
    fun observeTicketComments(ticketId: String): Flow<List<TicketCommentEntity>> = repo.observeTicketComments(ticketId)

    fun createTicket(title: String, description: String, priority: String, assigneeBotId: String, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            val t = repo.createTicket(session.value.activeSpaceId, title, description, priority, assigneeBotId)
            showNotice("Created ${t.refCode}")
            onDone(t.id)
        }
    }

    fun updateTicket(ticket: TicketEntity) {
        viewModelScope.launch { repo.updateTicket(ticket) }
    }

    fun deleteTicket(ticketId: String) {
        viewModelScope.launch {
            repo.deleteTicket(ticketId)
            showNotice("Ticket deleted")
        }
    }

    fun addTicketComment(ticketId: String, body: String) {
        viewModelScope.launch {
            repo.addTicketComment(ticketId, session.value.userName, body)
        }
    }

    // Vault & Models
    fun saveVaultItem(item: VaultItemEntity) {
        viewModelScope.launch {
            repo.saveVaultItem(item)
            showNotice("Saved to Vault")
        }
    }

    fun deleteVaultItem(itemId: String) {
        viewModelScope.launch { repo.deleteVaultItem(itemId) }
    }

    fun saveModelConnection(conn: ModelConnectionEntity) {
        viewModelScope.launch {
            repo.saveModelConnection(conn)
            showNotice("Saved ${conn.label}")
        }
    }

    fun deleteModelConnection(id: String) {
        viewModelScope.launch { repo.deleteModelConnection(id) }
    }

    // Preferences
    fun setThemeScheme(scheme: String) = viewModelScope.launch { repo.setThemeScheme(scheme) }
    fun setApprovalMode(mode: String) = viewModelScope.launch { repo.setApprovalMode(mode) }
    fun setShowToolActivity(enabled: Boolean) = viewModelScope.launch { repo.setShowToolActivity(enabled) }
    fun setSendWithEnter(enabled: Boolean) = viewModelScope.launch { repo.setSendWithEnter(enabled) }
    fun setShowBoard(enabled: Boolean) = viewModelScope.launch { repo.setShowBoard(enabled) }
    fun setSpendingLimit(limitUsd: Double) = viewModelScope.launch { repo.setSpendingLimit(limitUsd) }
    fun setUserName(name: String) = viewModelScope.launch { repo.setUserName(name) }
}
