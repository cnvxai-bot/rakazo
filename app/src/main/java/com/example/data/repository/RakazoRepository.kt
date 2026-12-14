package com.example.data.repository

import com.example.data.local.ApprovalRuleEntity
import com.example.data.local.BotEntity
import com.example.data.local.ChatSectionEntity
import com.example.data.local.DemoSeeder
import com.example.data.local.GroupChatEntity
import com.example.data.local.IntegrationEntity
import com.example.data.local.McpServerEntity
import com.example.data.local.MemoryNoteEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ModelConnectionEntity
import com.example.data.local.PageCommentEntity
import com.example.data.local.PageEntity
import com.example.data.local.RakazoDao
import com.example.data.local.RoutineEntity
import com.example.data.local.RoutineRunEntity
import com.example.data.local.ScratchpadItemEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.SkillEntity
import com.example.data.local.SpaceEntity
import com.example.data.local.TicketCommentEntity
import com.example.data.local.TicketEntity
import com.example.data.local.UserSessionState
import com.example.data.local.VaultItemEntity
import com.example.data.model.AskOption
import com.example.data.model.BotTemplateSpec
import com.example.data.model.RakazoCatalog
import com.example.data.model.ThreadStep
import com.example.data.network.RakazoApiClient
import com.example.data.network.ServerProbeResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.util.UUID

data class ComputerLeaseState(
    val botId: String = "",
    val holderName: String = "",
    val active: Boolean = false,
    val terminalOutput: List<String> = emptyList()
)

class RakazoRepository(
    private val dao: RakazoDao,
    private val prefs: SessionPreferences
) {
    val session: Flow<UserSessionState> = prefs.session

    private val _computerLeases = MutableStateFlow<Map<String, ComputerLeaseState>>(emptyMap())
    val computerLeases: StateFlow<Map<String, ComputerLeaseState>> = _computerLeases.asStateFlow()

    suspend fun ensureSeeded() {
        DemoSeeder.seedIfEmpty(dao)
    }

    // Auth & Session
    suspend fun signInDemo() {
        ensureSeeded()
        prefs.signIn(
            serverUrl = "demo://local.rakazo",
            userName = "Marek",
            userEmail = "marek@rakazo.local",
            isDemo = true
        )
    }

    suspend fun signInWithServer(serverUrl: String, email: String, password: String): Result<String> {
        val validUrl = RakazoApiClient.validateServerAddress(serverUrl).getOrElse {
            return Result.failure(it)
        }
        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val probe = RakazoApiClient.probeHealth(validUrl)
        ensureSeeded()
        val displayName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
        prefs.signIn(
            serverUrl = validUrl,
            userName = displayName,
            userEmail = email.trim(),
            isDemo = probe !is ServerProbeResult.Reachable
        )
        return Result.success(
            when (probe) {
                is ServerProbeResult.Reachable -> "Connected to ${probe.normalizedUrl}"
                is ServerProbeResult.Unreachable -> "Server unreachable (${probe.reason}); signed in using offline Space cache."
            }
        )
    }

    suspend fun signOut() = prefs.signOut()

    // Spaces
    fun observeSpaces() = dao.observeSpaces()
    suspend fun switchSpace(spaceId: String) = prefs.setActiveSpace(spaceId)

    suspend fun createSpace(name: String, orgName: String = "Rakazo Workspace"): SpaceEntity {
        val trimmed = name.trim().ifEmpty { "New Space" }
        val space = SpaceEntity(
            id = "space_${UUID.randomUUID().toString().take(8)}",
            name = trimmed,
            organizationName = orgName.trim().ifEmpty { "Rakazo Workspace" },
            ticketPrefix = trimmed.take(3).uppercase().filter { it.isLetter() }.ifEmpty { "SP" }
        )
        dao.upsertSpace(space)
        // Seed default integrations for the new Space
        val integrations = RakazoCatalog.integrations.map { spec ->
            IntegrationEntity(
                id = "int_${space.id}_${spec.key}",
                spaceId = space.id,
                key = spec.key,
                name = spec.name,
                category = spec.category,
                description = spec.description,
                connected = spec.key == "browser",
                accountLabel = if (spec.key == "browser") "Sandbox Browser" else "",
                toolsCsv = spec.tools.joinToString(",")
            )
        }
        dao.upsertIntegrations(integrations)
        prefs.setActiveSpace(space.id)
        return space
    }

    suspend fun renameSpace(spaceId: String, name: String) {
        val existing = dao.getSpace(spaceId) ?: return
        dao.upsertSpace(existing.copy(name = name.trim().ifEmpty { existing.name }))
    }

    suspend fun deleteSpace(spaceId: String) {
        val spaces = dao.observeSpaces().first()
        if (spaces.size <= 1) return
        val remaining = spaces.firstOrNull { it.id != spaceId } ?: return
        dao.deleteSpace(spaceId)
        if (prefs.session.first().activeSpaceId == spaceId) {
            prefs.setActiveSpace(remaining.id)
        }
    }

    // Inbox & Chat list
    fun observeBots(spaceId: String) = dao.observeBots(spaceId)
    fun observeBot(botId: String) = dao.observeBot(botId)
    fun observeGroups(spaceId: String) = dao.observeGroups(spaceId)
    fun observeGroup(groupId: String) = dao.observeGroup(groupId)
    fun observeSections(spaceId: String) = dao.observeSections(spaceId)
    fun observePendingAsks(spaceId: String) = dao.observePendingAsks(spaceId)
    fun observeSpaceRoutineRuns(spaceId: String) = dao.observeSpaceRoutineRuns(spaceId)

    suspend fun toggleSectionCollapse(spaceId: String, sectionId: String) {
        prefs.toggleCollapsedSection("$spaceId:$sectionId")
    }

    suspend fun createSection(spaceId: String, name: String): ChatSectionEntity {
        val section = ChatSectionEntity(
            id = "sec_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            name = name.trim().ifEmpty { "Section" }
        )
        dao.upsertSection(section)
        return section
    }

    suspend fun renameSection(section: ChatSectionEntity, newName: String) {
        dao.upsertSection(section.copy(name = newName.trim().ifEmpty { section.name }))
    }

    suspend fun deleteSection(sectionId: String) {
        dao.deleteSection(sectionId)
    }

    suspend fun pinChat(kind: String, id: String, pinned: Boolean) {
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(pinned = pinned)) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(pinned = pinned)) }
        }
    }

    suspend fun markUnread(kind: String, id: String, unread: Boolean) {
        val count = if (unread) 1 else 0
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(unreadCount = count)) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(unreadCount = count)) }
        }
    }

    suspend fun snoozeChat(kind: String, id: String, wakeAtMs: Long) {
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(snoozedUntil = wakeAtMs)) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(snoozedUntil = wakeAtMs)) }
        }
    }

    suspend fun moveChatToSection(kind: String, id: String, sectionId: String?) {
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(sectionId = sectionId)) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(sectionId = sectionId)) }
        }
    }

    suspend fun archiveChat(kind: String, id: String, archived: Boolean) {
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(archived = archived)) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(archived = archived)) }
        }
    }

    suspend fun deleteChat(kind: String, id: String) {
        if (kind == "bot") {
            dao.deleteBot(id)
        } else {
            dao.deleteGroup(id)
        }
    }

    suspend fun duplicateBot(botId: String): BotEntity? {
        val src = dao.getBot(botId) ?: return null
        val copy = src.copy(
            id = "bot_${UUID.randomUUID().toString().take(8)}",
            name = "${src.name} Copy",
            emailAddress = "${src.name.lowercase().filter { it.isLetterOrDigit() }}-copy@rakazo.local",
            pinned = false,
            unreadCount = 0,
            lastPreview = "Duplicated from ${src.name}",
            lastActivityAt = System.currentTimeMillis()
        )
        dao.upsertBot(copy)
        return copy
    }

    suspend fun saveDraft(kind: String, id: String, draft: String) {
        if (kind == "bot") {
            dao.getBot(id)?.let {
                if (it.draftText != draft) dao.upsertBot(it.copy(draftText = draft))
            }
        } else {
            dao.getGroup(id)?.let {
                if (it.draftText != draft) dao.upsertGroup(it.copy(draftText = draft))
            }
        }
    }

    suspend fun clearThread(spaceId: String, kind: String, id: String) {
        dao.clearThreadMessages(spaceId, id)
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(lastPreview = "Conversation cleared")) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(lastPreview = "Conversation cleared")) }
        }
    }

    // Bots & Groups creation/editing
    suspend fun createBot(
        spaceId: String,
        name: String,
        roleSummary: String,
        colorId: String,
        accessoryId: String,
        modelId: String,
        thinkingLevel: String,
        instructions: String,
        computerScope: String
    ): BotEntity {
        val cleanName = name.trim().ifEmpty { "Assistant" }
        val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "bot" }
        val bot = BotEntity(
            id = "bot_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            name = cleanName,
            roleSummary = roleSummary.trim().ifEmpty { "AI teammate" },
            emailAddress = "$slug@rakazo.local",
            colorId = colorId,
            accessoryId = accessoryId,
            modelId = modelId,
            thinkingLevel = thinkingLevel,
            instructions = instructions.trim().ifEmpty { "You are $cleanName, a focused Rakazo AI teammate." },
            computerScope = computerScope,
            lastPreview = "Ready to work",
            lastActivityAt = System.currentTimeMillis()
        )
        dao.upsertBot(bot)
        dao.upsertMessage(
            MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                spaceId = spaceId,
                threadId = bot.id,
                threadKind = "bot",
                senderRole = "bot",
                senderBotId = bot.id,
                senderName = bot.name,
                blockKind = "text",
                text = "Hi — I'm **${bot.name}**. ${bot.roleSummary}. Tell me what job you want me to own or set up a recurring routine."
            )
        )
        return bot
    }

    suspend fun createBotFromTemplate(spaceId: String, spec: BotTemplateSpec): BotEntity {
        val bot = createBot(
            spaceId = spaceId,
            name = spec.name,
            roleSummary = spec.roleSummary,
            colorId = spec.colorId,
            accessoryId = spec.accessoryId,
            modelId = spec.defaultModel,
            thinkingLevel = "medium",
            instructions = spec.instructions,
            computerScope = "team"
        ).copy(templateId = spec.id)
        dao.upsertBot(bot)

        // Templates create paused routines by default (per apps/api/src/bots/bot-templates.ts)
        val routine = RoutineEntity(
            id = "rt_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            botId = bot.id,
            name = spec.defaultRoutineName,
            prompt = spec.defaultRoutinePrompt,
            scheduleLabel = spec.defaultRoutineCron,
            runMode = "alongside",
            active = false
        )
        dao.upsertRoutine(routine)
        return bot
    }

    suspend fun updateBot(bot: BotEntity) {
        dao.upsertBot(bot)
    }

    suspend fun createGroupChat(spaceId: String, name: String, botIds: List<String>): GroupChatEntity {
        val bots = dao.getBotsInSpace(spaceId).filter { it.id in botIds }
        val groupName = name.trim().ifEmpty {
            bots.joinToString(", ") { it.name }.ifEmpty { "Team Group" }
        }
        val group = GroupChatEntity(
            id = "grp_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            name = groupName,
            memberBotIdsCsv = bots.joinToString(",") { it.id },
            lastPreview = "Group created with ${bots.size} teammates",
            lastActivityAt = System.currentTimeMillis()
        )
        dao.upsertGroup(group)
        return group
    }

    suspend fun updateGroup(group: GroupChatEntity) = dao.upsertGroup(group)

    // Messages & Multi-Agent Turn Execution
    fun observeMessages(spaceId: String, threadId: String) = dao.observeThreadMessages(spaceId, threadId)

    suspend fun searchMessages(spaceId: String, query: String): List<MessageEntity> {
        if (query.isBlank()) return emptyList()
        return dao.searchMessages(spaceId, query.trim())
    }

    suspend fun toggleMessageReaction(messageId: String, emoji: String) {
        val msg = dao.getMessage(messageId) ?: return
        val next = if (msg.reactionEmoji == emoji) null else emoji
        dao.upsertMessage(msg.copy(reactionEmoji = next))
    }

    suspend fun toggleMessagePin(messageId: String) {
        val msg = dao.getMessage(messageId) ?: return
        dao.upsertMessage(msg.copy(pinned = !msg.pinned))
    }

    suspend fun answerAskCard(messageId: String, optionId: String, optionLabel: String) {
        val msg = dao.getMessage(messageId) ?: return
        if (msg.askStatus != "pending") return
        val denied = optionId == "deny" || optionId == "dismiss"
        dao.upsertMessage(
            msg.copy(
                askStatus = if (denied) "dismissed" else "answered",
                askAnswer = optionLabel
            )
        )
        if (optionId == "always_allow" && msg.askToolName.isNotBlank()) {
            val existing = dao.getApprovalRule(msg.spaceId, msg.askToolName)
            dao.upsertApprovalRule(
                ApprovalRuleEntity(
                    id = existing?.id ?: "rule_${UUID.randomUUID().toString().take(8)}",
                    spaceId = msg.spaceId,
                    toolOrSite = msg.askToolName,
                    policy = "allow"
                )
            )
        }
        val bot = msg.senderBotId?.let { dao.getBot(it) }
        val replyText = if (denied) {
            "Got it — cancelled `${msg.askToolName.ifEmpty { "that action" }}`. Nothing was changed."
        } else {
            "Approved (`$optionLabel`). Completed `${msg.askToolName.ifEmpty { "action" }}` and logged the receipt."
        }
        val followUp = MessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            spaceId = msg.spaceId,
            threadId = msg.threadId,
            threadKind = msg.threadKind,
            senderRole = "bot",
            senderBotId = bot?.id ?: msg.senderBotId,
            senderName = bot?.name ?: msg.senderName,
            blockKind = "text",
            text = replyText,
            stepsJson = if (!denied && msg.askToolName.isNotBlank()) {
                ThreadStep.encodeList(listOf(ThreadStep(msg.askToolName, "Executed after owner approval")))
            } else "[]"
        )
        dao.upsertMessage(followUp)
    }

    suspend fun sendMessage(
        spaceId: String,
        threadId: String,
        threadKind: String,
        text: String,
        attachmentUri: String? = null,
        attachmentLabel: String? = null,
        replyToText: String? = null
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && attachmentUri == null) return

        val sessionState = prefs.session.first()
        val userMsg = MessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            threadId = threadId,
            threadKind = threadKind,
            senderRole = "user",
            senderName = sessionState.userName,
            blockKind = "text",
            text = trimmed.ifEmpty { "Shared attachment" },
            attachmentUri = attachmentUri,
            attachmentLabel = attachmentLabel,
            replyToText = replyToText
        )
        dao.upsertMessage(userMsg)
        saveDraft(threadKind, threadId, "")

        if (threadKind == "bot") {
            val bot = dao.getBot(threadId) ?: return
            dao.upsertBot(bot.copy(working = true, unreadCount = 0, lastPreview = trimmed.ifEmpty { "Attachment" }, lastActivityAt = System.currentTimeMillis()))
            delay(550)
            respondAsBot(spaceId, bot, threadId, "bot", trimmed, sessionState.approvalMode)
            dao.getBot(threadId)?.let { dao.upsertBot(it.copy(working = false)) }
        } else {
            val group = dao.getGroup(threadId) ?: return
            dao.upsertGroup(group.copy(working = true, unreadCount = 0, lastPreview = trimmed, lastActivityAt = System.currentTimeMillis()))
            val memberIds = group.memberBotIdsCsv.split(",").filter { it.isNotBlank() }
            val bots = dao.getBotsInSpace(spaceId).filter { it.id in memberIds }
            val mentioned = bots.filter { trimmed.contains("@${it.name}", ignoreCase = true) }
            val responders = if (mentioned.isNotEmpty()) mentioned else bots.take(2)
            for (bot in responders) {
                delay(450)
                respondAsBot(spaceId, bot, threadId, "group", trimmed, sessionState.approvalMode)
            }
            dao.getGroup(threadId)?.let { dao.upsertGroup(it.copy(working = false)) }
        }
    }

    private suspend fun respondAsBot(
        spaceId: String,
        bot: BotEntity,
        threadId: String,
        threadKind: String,
        prompt: String,
        approvalMode: String
    ) {
        val lower = prompt.lowercase()
        val now = System.currentTimeMillis()

        // Check if prompt asks to create a Page / Dashboard / Report
        if (lower.contains("page") || lower.contains("dashboard") || lower.contains("report") || lower.contains("brief")) {
            val pageTitle = prompt.take(42).trim().replaceFirstChar { it.uppercase() }.let {
                if (it.length > 36) "${it.take(36)} Brief" else "$it Report"
            }
            val page = PageEntity(
                id = "page_${UUID.randomUUID().toString().take(8)}",
                spaceId = spaceId,
                botId = bot.id,
                title = pageTitle,
                summary = "Generated by ${bot.name} (${bot.modelId}) from your latest thread request.",
                markdownBody = """
                    ## Overview
                    Compiled automatically in response to: "$prompt"

                    ## Key Takeaways
                    - Workspace context and memory notes analyzed.
                    - Action items linked to Space board and bot scratchpad.
                    - Ready to share or review section by section.
                """.trimIndent(),
                metricsCsv = "Status:Ready|Model:${bot.modelId}|Confidence:High",
                visibility = "space",
                updatedAt = now
            )
            dao.upsertPage(page)
            val pageMsg = MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                spaceId = spaceId,
                threadId = threadId,
                threadKind = threadKind,
                senderRole = "bot",
                senderBotId = bot.id,
                senderName = bot.name,
                blockKind = "page",
                text = "Created a new Page: **${page.title}**",
                linkedPageId = page.id,
                linkedPageTitle = page.title,
                stepsJson = ThreadStep.encodeList(listOf(ThreadStep("pages.publish", "Rendered Page document")))
            )
            dao.upsertMessage(pageMsg)
            updateThreadPreview(threadKind, threadId, "Created Page: ${page.title}")
            return
        }

        // Check if prompt requests a consequential external action
        val externalTool = when {
            lower.contains("email") || lower.contains("send mail") -> "gmail.send"
            lower.contains("merge") -> "github.merge_pr"
            lower.contains("slack") && lower.contains("post") -> "slack.post_message"
            lower.contains("ticket") || lower.contains("issue") -> "linear.create_issue"
            else -> null
        }

        if (externalTool != null) {
            val rule = dao.getApprovalRule(spaceId, externalTool)?.policy
            if (rule == "block") {
                val blocked = MessageEntity(
                    id = "msg_${UUID.randomUUID().toString().take(8)}",
                    spaceId = spaceId,
                    threadId = threadId,
                    threadKind = threadKind,
                    senderRole = "bot",
                    senderBotId = bot.id,
                    senderName = bot.name,
                    blockKind = "text",
                    text = "Blocked by Space policy: `$externalTool` is set to **Block** in Approvals."
                )
                dao.upsertMessage(blocked)
                updateThreadPreview(threadKind, threadId, "Action blocked by policy")
                return
            }

            val needsAsk = rule == "ask" || (rule == null && approvalMode == "ask")
            if (needsAsk) {
                val askMsg = MessageEntity(
                    id = "msg_${UUID.randomUUID().toString().take(8)}",
                    spaceId = spaceId,
                    threadId = threadId,
                    threadKind = threadKind,
                    senderRole = "bot",
                    senderBotId = bot.id,
                    senderName = bot.name,
                    blockKind = "ask",
                    text = "Allow ${bot.name} to run `$externalTool` for: \"$prompt\"?",
                    askOptionsJson = AskOption.encodeList(
                        listOf(
                            AskOption("allow_once", "Allow once"),
                            AskOption("always_allow", "Always allow $externalTool"),
                            AskOption("deny", "Deny")
                        )
                    ),
                    askStatus = "pending",
                    askToolName = externalTool
                )
                dao.upsertMessage(askMsg)
                updateThreadPreview(threadKind, threadId, "Approval requested: $externalTool")
                return
            }
        }

        val steps = listOf(
            ThreadStep("memory.recall", "Loaded ${bot.name} context & Space notes"),
            ThreadStep(
                if (bot.computerOnline) "computer.shell" else "model.reason",
                if (bot.computerOnline) "Checked ${bot.computerScope} computer workspace" else "Synthesized with ${bot.modelId}"
            )
        )

        val reply = buildString {
            append("On it — I've reviewed your request using `${bot.modelId}` (thinking: `${bot.thinkingLevel}`).")
            if (lower.contains("memory") || lower.contains("remember")) {
                val note = MemoryNoteEntity(
                    id = "mem_${UUID.randomUUID().toString().take(8)}",
                    spaceId = spaceId,
                    botId = if (bot.sharedMemoryEnabled) null else bot.id,
                    path = "${bot.name.lowercase()}/note-${now % 1000}.md",
                    content = "- $prompt",
                    updatedAt = now
                )
                dao.upsertMemoryNote(note)
                append("\n\nSaved this note to ${if (bot.sharedMemoryEnabled) "Space shared memory" else "${bot.name}'s memory"} (`${note.path}`).")
            } else if (lower.contains("ticket") || lower.contains("todo") || lower.contains("task")) {
                dao.upsertScratchpadItem(
                    ScratchpadItemEntity(
                        id = "sp_${UUID.randomUUID().toString().take(8)}",
                        spaceId = spaceId,
                        botId = bot.id,
                        title = prompt.take(64),
                        notes = "Added from thread",
                        done = false,
                        updatedAt = now
                    )
                )
                append("\n\nAdded to **${bot.name}'s Open Work** list so nothing gets dropped.")
            } else {
                append("\n\n• **Role**: ${bot.roleSummary}\n• **Computer**: ${if (bot.computerOnline) "Online (${bot.computerScope})" else "Standby"}\n\nLet me know if you want me to turn this into a **Page** or schedule a **Routine**.")
            }
        }

        val msg = MessageEntity(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            threadId = threadId,
            threadKind = threadKind,
            senderRole = "bot",
            senderBotId = bot.id,
            senderName = bot.name,
            blockKind = "text",
            text = reply,
            stepsJson = ThreadStep.encodeList(steps)
        )
        dao.upsertMessage(msg)
        updateThreadPreview(threadKind, threadId, reply.lineSequence().firstOrNull() ?: reply)
    }

    private suspend fun updateThreadPreview(kind: String, id: String, preview: String) {
        val now = System.currentTimeMillis()
        if (kind == "bot") {
            dao.getBot(id)?.let { dao.upsertBot(it.copy(lastPreview = preview.take(90), lastActivityAt = now)) }
        } else {
            dao.getGroup(id)?.let { dao.upsertGroup(it.copy(lastPreview = preview.take(90), lastActivityAt = now)) }
        }
    }

    suspend fun exportThreadMarkdown(spaceId: String, threadId: String, title: String): String {
        val messages = dao.getThreadMessagesOnce(spaceId, threadId)
        return buildString {
            appendLine("# $title")
            appendLine()
            messages.forEach { msg ->
                appendLine("### ${msg.senderName}")
                when (msg.blockKind) {
                    "ask" -> appendLine("> Approval: ${msg.text} [${msg.askStatus}]")
                    "page" -> appendLine("📄 **${msg.linkedPageTitle ?: "Page"}** — ${msg.text}")
                    "routine_event" -> appendLine("↻ ${msg.text}")
                    else -> appendLine(msg.text)
                }
                appendLine()
            }
        }
    }

    // Computer Control Lease
    fun takeComputerControl(botId: String, holderName: String) {
        val current = _computerLeases.value.toMutableMap()
        current[botId] = ComputerLeaseState(
            botId = botId,
            holderName = holderName,
            active = true,
            terminalOutput = listOf(
                "$ rakazo-computer attach --bot $botId",
                "Lease granted to $holderName. Bot screen actions paused.",
                "$ ls -la ~/workspace",
                "drwxr-xr-x  briefs/  scripts/  browser-checkpoint/"
            )
        )
        _computerLeases.value = current
    }

    fun handBackComputerControl(botId: String) {
        val current = _computerLeases.value.toMutableMap()
        current.remove(botId)
        _computerLeases.value = current
    }

    suspend fun toggleComputerScope(botId: String, scope: String) {
        dao.getBot(botId)?.let { dao.upsertBot(it.copy(computerScope = scope)) }
    }

    suspend fun toggleComputerPower(botId: String, online: Boolean) {
        dao.getBot(botId)?.let { dao.upsertBot(it.copy(computerOnline = online)) }
        if (!online) handBackComputerControl(botId)
    }

    // Routines
    fun observeBotRoutines(botId: String) = dao.observeBotRoutines(botId)
    fun observeRoutinesInSpace(spaceId: String) = dao.observeRoutinesInSpace(spaceId)
    fun observeRoutineRuns(routineId: String) = dao.observeRoutineRuns(routineId)

    suspend fun saveRoutine(routine: RoutineEntity) {
        dao.upsertRoutine(routine)
    }

    suspend fun toggleRoutineActive(routine: RoutineEntity) {
        dao.upsertRoutine(routine.copy(active = !routine.active))
    }

    suspend fun deleteRoutine(routineId: String) {
        dao.deleteRoutine(routineId)
    }

    suspend fun runRoutineNow(routine: RoutineEntity) {
        val bot = dao.getBot(routine.botId)
        val now = System.currentTimeMillis()
        val summary = "Ran \"${routine.name}\" (${routine.runMode}) — checked sources and posted fresh digest."
        dao.upsertRoutine(routine.copy(lastRunAt = now, lastStatus = "succeeded"))
        dao.upsertRoutineRun(
            RoutineRunEntity(
                id = "run_${UUID.randomUUID().toString().take(8)}",
                routineId = routine.id,
                spaceId = routine.spaceId,
                botId = routine.botId,
                status = "succeeded",
                summary = summary,
                startedAt = now,
                durationMs = 1350L
            )
        )
        dao.upsertMessage(
            MessageEntity(
                id = "msg_${UUID.randomUUID().toString().take(8)}",
                spaceId = routine.spaceId,
                threadId = routine.botId,
                threadKind = "bot",
                senderRole = "bot",
                senderBotId = routine.botId,
                senderName = bot?.name ?: "Bot",
                blockKind = "routine_event",
                text = "↻ **${routine.name}**: $summary",
                createdAt = now
            )
        )
        updateThreadPreview("bot", routine.botId, "↻ ${routine.name} finished")
    }

    // Memory & Scratchpad
    fun observeMemoryNotes(spaceId: String) = dao.observeMemoryNotes(spaceId)
    fun observeBotMemoryNotes(botId: String) = dao.observeBotMemoryNotes(botId)
    suspend fun saveMemoryNote(note: MemoryNoteEntity) = dao.upsertMemoryNote(note.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteMemoryNote(noteId: String) = dao.deleteMemoryNote(noteId)

    fun observeScratchpad(botId: String) = dao.observeScratchpad(botId)
    suspend fun saveScratchpadItem(item: ScratchpadItemEntity) = dao.upsertScratchpadItem(item.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteScratchpadItem(itemId: String) = dao.deleteScratchpadItem(itemId)

    // Pages
    fun observePages(spaceId: String) = dao.observePages(spaceId)
    fun observePage(pageId: String) = dao.observePage(pageId)
    fun observePageComments(pageId: String) = dao.observePageComments(pageId)
    suspend fun savePage(page: PageEntity) = dao.upsertPage(page.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deletePage(pageId: String) = dao.deletePage(pageId)
    suspend fun addPageComment(pageId: String, section: String, author: String, body: String) {
        dao.upsertPageComment(
            PageCommentEntity(
                id = "pc_${UUID.randomUUID().toString().take(8)}",
                pageId = pageId,
                sectionHeading = section.ifEmpty { "Overview" },
                authorName = author,
                body = body.trim()
            )
        )
    }
    suspend fun toggleCommentResolved(comment: PageCommentEntity) {
        dao.upsertPageComment(comment.copy(resolved = !comment.resolved))
    }

    // Integrations, Approvals, MCP, Skills
    fun observeIntegrations(spaceId: String) = dao.observeIntegrations(spaceId)
    suspend fun toggleIntegration(integration: IntegrationEntity, accountLabel: String) {
        dao.upsertIntegration(
            integration.copy(
                connected = !integration.connected,
                accountLabel = if (!integration.connected) accountLabel else ""
            )
        )
    }

    fun observeApprovalRules(spaceId: String) = dao.observeApprovalRules(spaceId)
    suspend fun setApprovalRule(spaceId: String, toolOrSite: String, policy: String) {
        val existing = dao.getApprovalRule(spaceId, toolOrSite)
        dao.upsertApprovalRule(
            ApprovalRuleEntity(
                id = existing?.id ?: "rule_${UUID.randomUUID().toString().take(8)}",
                spaceId = spaceId,
                toolOrSite = toolOrSite.trim(),
                policy = policy
            )
        )
    }
    suspend fun deleteApprovalRule(ruleId: String) = dao.deleteApprovalRule(ruleId)

    fun observeMcpServers(spaceId: String) = dao.observeMcpServers(spaceId)
    suspend fun saveMcpServer(server: McpServerEntity) = dao.upsertMcpServer(server)
    suspend fun deleteMcpServer(serverId: String) = dao.deleteMcpServer(serverId)

    fun observeSkills(spaceId: String) = dao.observeSkills(spaceId)
    suspend fun saveSkill(skill: SkillEntity) = dao.upsertSkill(skill.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteSkill(skillId: String) = dao.deleteSkill(skillId)

    // Board & Tickets
    fun observeTickets(spaceId: String) = dao.observeTickets(spaceId)
    fun observeTicket(ticketId: String) = dao.observeTicket(ticketId)
    fun observeTicketComments(ticketId: String) = dao.observeTicketComments(ticketId)

    suspend fun createTicket(
        spaceId: String,
        title: String,
        description: String,
        priority: String,
        assigneeBotId: String
    ): TicketEntity {
        val space = dao.getSpace(spaceId)
        val num = space?.nextTicketNumber ?: 100
        val prefix = space?.ticketPrefix ?: "RAK"
        if (space != null) {
            dao.upsertSpace(space.copy(nextTicketNumber = num + 1))
        }
        val ticket = TicketEntity(
            id = "tkt_${UUID.randomUUID().toString().take(8)}",
            spaceId = spaceId,
            refCode = "$prefix-$num",
            title = title.trim(),
            description = description.trim(),
            status = "todo",
            priority = priority,
            assigneeBotId = assigneeBotId
        )
        dao.upsertTicket(ticket)
        return ticket
    }

    suspend fun updateTicket(ticket: TicketEntity) = dao.upsertTicket(ticket.copy(updatedAt = System.currentTimeMillis()))
    suspend fun deleteTicket(ticketId: String) = dao.deleteTicket(ticketId)
    suspend fun addTicketComment(ticketId: String, author: String, body: String) {
        dao.upsertTicketComment(
            TicketCommentEntity(
                id = "tc_${UUID.randomUUID().toString().take(8)}",
                ticketId = ticketId,
                authorName = author,
                body = body.trim()
            )
        )
    }

    // Vault
    fun observeVaultItems(spaceId: String) = dao.observeVaultItems(spaceId)
    suspend fun saveVaultItem(item: VaultItemEntity) = dao.upsertVaultItem(item)
    suspend fun deleteVaultItem(itemId: String) = dao.deleteVaultItem(itemId)

    // Model connections
    fun observeModelConnections(spaceId: String) = dao.observeModelConnections(spaceId)
    suspend fun saveModelConnection(conn: ModelConnectionEntity) = dao.upsertModelConnection(conn)
    suspend fun deleteModelConnection(id: String) = dao.deleteModelConnection(id)

    // Settings preferences
    suspend fun setThemeScheme(scheme: String) = prefs.setThemeScheme(scheme)
    suspend fun setApprovalMode(mode: String) = prefs.setApprovalMode(mode)
    suspend fun setShowToolActivity(enabled: Boolean) = prefs.setShowToolActivity(enabled)
    suspend fun setSendWithEnter(enabled: Boolean) = prefs.setSendWithEnter(enabled)
    suspend fun setShowBoard(enabled: Boolean) = prefs.setShowBoard(enabled)
    suspend fun setSpendingLimit(limitUsd: Double) = prefs.setSpendingLimit(limitUsd)
    suspend fun setUserName(name: String) = prefs.setUserName(name)
}
