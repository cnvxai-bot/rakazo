package com.example.data.local

import com.example.data.model.AskOption
import com.example.data.model.RakazoCatalog
import com.example.data.model.ThreadStep
object DemoSeeder {

    suspend fun seedIfEmpty(dao: RakazoDao) {
        if (dao.countSpaces() > 0) return

        val now = System.currentTimeMillis()
        val min = 60_000L
        val hour = 3_600_000L

        // Spaces
        val personal = SpaceEntity(
            id = "space_personal",
            name = "Personal",
            organizationName = "Rakazo Workspace",
            isDefault = true,
            ticketPrefix = "RAK",
            nextTicketNumber = 105,
            createdAt = now - 14 * 24 * hour
        )
        val teamOps = SpaceEntity(
            id = "space_team",
            name = "Team Ops",
            organizationName = "Rakazo Workspace",
            isDefault = false,
            ticketPrefix = "OPS",
            nextTicketNumber = 42,
            createdAt = now - 7 * 24 * hour
        )
        dao.upsertSpace(personal)
        dao.upsertSpace(teamOps)

        // Sections
        dao.upsertSection(ChatSectionEntity("sec_core", personal.id, "Core Teammates", 0))
        dao.upsertSection(ChatSectionEntity("sec_ops", personal.id, "Operations", 1))
        dao.upsertSection(ChatSectionEntity("sec_team_eng", teamOps.id, "Engineering", 0))

        // Bots in Personal Space
        val ada = BotEntity(
            id = "bot_ada",
            spaceId = personal.id,
            name = "Ada",
            roleSummary = "Chief of Staff & daily triage",
            emailAddress = "ada@personal.rakazo.local",
            colorId = "cobalt",
            accessoryId = "sunglasses",
            modelId = "claude-sonnet-4",
            thinkingLevel = "medium",
            instructions = "You are Ada, Chief of Staff. Synthesize priorities, manage follow-ups across Gmail and Calendar, and keep tasks crisp.",
            computerScope = "team",
            computerOnline = true,
            computerUrl = "https://calendar.google.com/calendar/u/0/r",
            pinned = true,
            unreadCount = 1,
            sectionId = "sec_core",
            lastPreview = "Approval needed: send weekly stakeholder summary via Gmail",
            lastActivityAt = now - 4 * min
        )
        val linus = BotEntity(
            id = "bot_linus",
            spaceId = personal.id,
            name = "Linus",
            roleSummary = "Release engineer & repo monitor",
            emailAddress = "linus@personal.rakazo.local",
            colorId = "emerald",
            accessoryId = "headphones",
            modelId = "gpt-4.1",
            thinkingLevel = "high",
            instructions = "You are Linus, Release Engineer. Audit open PRs, check CI status, and maintain release readiness dashboards.",
            computerScope = "team",
            computerOnline = true,
            computerUrl = "https://github.com/elie222/rakazo/actions",
            pinned = false,
            unreadCount = 0,
            sectionId = "sec_core",
            lastPreview = "All 14 checks passed on release/v2.4. Ready for final sign-off.",
            lastActivityAt = now - 38 * min
        )
        val sora = BotEntity(
            id = "bot_sora",
            spaceId = personal.id,
            name = "Sora",
            roleSummary = "Growth analyst & Page builder",
            emailAddress = "sora@personal.rakazo.local",
            colorId = "violet",
            accessoryId = "sprout",
            modelId = "gemini-2.5-pro",
            thinkingLevel = "medium",
            instructions = "You are Sora, Growth Analyst. Build clean visual Pages with metrics, funnel trends, and retention experiments.",
            computerScope = "private",
            computerOnline = false,
            computerUrl = "https://analytics.rakazo.local",
            pinned = false,
            unreadCount = 1,
            sectionId = "sec_ops",
            lastPreview = "Published Q4 Launch Readiness Brief",
            lastActivityAt = now - 2 * hour
        )
        val mina = BotEntity(
            id = "bot_mina",
            spaceId = personal.id,
            name = "Mina",
            roleSummary = "Research scout & web verification",
            emailAddress = "mina@personal.rakazo.local",
            colorId = "amber",
            accessoryId = "beanie",
            modelId = "claude-sonnet-4",
            thinkingLevel = "low",
            instructions = "You are Mina. Verify docs and competitor changelogs in your private browser and save durable notes to memory.",
            computerScope = "private",
            computerOnline = true,
            computerUrl = "https://docs.rakazo.com",
            pinned = false,
            unreadCount = 0,
            sectionId = "sec_ops",
            lastPreview = "Saved 3 notes from yesterday's SDK changelog review.",
            lastActivityAt = now - 6 * hour
        )
        val atlas = BotEntity(
            id = "bot_atlas",
            spaceId = teamOps.id,
            name = "Atlas",
            roleSummary = "Incident & on-call coordinator",
            emailAddress = "atlas@team-ops.rakazo.local",
            colorId = "rose",
            accessoryId = "cap",
            modelId = "claude-sonnet-4",
            thinkingLevel = "high",
            instructions = "You coordinate incident triage and postmortems inside Team Ops.",
            computerScope = "team",
            computerOnline = true,
            computerUrl = "https://status.rakazo.local",
            pinned = true,
            unreadCount = 0,
            sectionId = "sec_team_eng",
            lastPreview = "Cluster health nominal across eu-west and us-east.",
            lastActivityAt = now - 50 * min
        )
        dao.upsertBots(listOf(ada, linus, sora, mina, atlas))

        // Group Chat
        val launchGroup = GroupChatEntity(
            id = "grp_launch",
            spaceId = personal.id,
            name = "Launch Readiness",
            memberBotIdsCsv = "bot_ada,bot_linus,bot_sora",
            pinned = true,
            unreadCount = 0,
            sectionId = "sec_core",
            lastPreview = "@Sora updated the conversion numbers in the launch brief.",
            lastActivityAt = now - 18 * min
        )
        dao.upsertGroup(launchGroup)

        // Messages for Ada
        dao.upsertMessages(
            listOf(
                MessageEntity(
                    id = "msg_ada_1",
                    spaceId = personal.id,
                    threadId = ada.id,
                    threadKind = "bot",
                    senderRole = "user",
                    senderName = "Marek",
                    blockKind = "text",
                    text = "Morning Ada — pull together today's priority items and draft the stakeholder update.",
                    createdAt = now - 25 * min
                ),
                MessageEntity(
                    id = "msg_ada_2",
                    spaceId = personal.id,
                    threadId = ada.id,
                    threadKind = "bot",
                    senderRole = "bot",
                    senderBotId = ada.id,
                    senderName = ada.name,
                    blockKind = "text",
                    text = "I checked your calendar, unread GitHub notifications, and open Linear tickets.\n\n**Today's top 3 priorities:**\n1. Finalize release v2.4 sign-off with @Linus (CI is green).\n2. Review Q4 Launch Readiness Brief created by @Sora.\n3. Confirm Friday's design review slot (moved to 14:00).",
                    stepsJson = ThreadStep.encodeList(
                        listOf(
                            ThreadStep("gcal.list_events", "Checked 4 calendar events for today"),
                            ThreadStep("gmail.search", "Scanned 12 unread priority threads"),
                            ThreadStep("linear.list_issues", "Found 2 high-priority items")
                        )
                    ),
                    createdAt = now - 22 * min
                ),
                MessageEntity(
                    id = "msg_ada_3",
                    spaceId = personal.id,
                    threadId = ada.id,
                    threadKind = "bot",
                    senderRole = "bot",
                    senderBotId = ada.id,
                    senderName = ada.name,
                    blockKind = "ask",
                    text = "Send the weekly stakeholder summary email to team-leads@rakazo.com?",
                    askOptionsJson = AskOption.encodeList(
                        listOf(
                            AskOption("allow_once", "Allow once"),
                            AskOption("always_allow", "Always allow gmail.send"),
                            AskOption("deny", "Deny")
                        )
                    ),
                    askStatus = "pending",
                    askToolName = "gmail.send",
                    createdAt = now - 4 * min
                )
            )
        )

        // Messages for Linus
        dao.upsertMessages(
            listOf(
                MessageEntity(
                    id = "msg_linus_1",
                    spaceId = personal.id,
                    threadId = linus.id,
                    threadKind = "bot",
                    senderRole = "user",
                    senderName = "Marek",
                    blockKind = "text",
                    text = "Check the release/v2.4 branch and let me know if anything is blocking the tag.",
                    createdAt = now - 45 * min
                ),
                MessageEntity(
                    id = "msg_linus_2",
                    spaceId = personal.id,
                    threadId = linus.id,
                    threadKind = "bot",
                    senderRole = "bot",
                    senderBotId = linus.id,
                    senderName = linus.name,
                    blockKind = "text",
                    text = "All 14 checks passed on `release/v2.4` (#842). Zero regression alerts in unit or integration suites.\n\n```bash\ngit tag -a v2.4.0 -m \"Release v2.4.0\"\n```\n\nReady for final sign-off whenever you say the word.",
                    stepsJson = ThreadStep.encodeList(
                        listOf(
                            ThreadStep("github.list_prs", "Inspected PR #842"),
                            ThreadStep("browser.navigate", "Verified CI workflow logs on Team Computer")
                        )
                    ),
                    createdAt = now - 38 * min
                )
            )
        )

        // Messages for Sora (including Page card)
        dao.upsertMessages(
            listOf(
                MessageEntity(
                    id = "msg_sora_1",
                    spaceId = personal.id,
                    threadId = sora.id,
                    threadKind = "bot",
                    senderRole = "bot",
                    senderBotId = sora.id,
                    senderName = sora.name,
                    blockKind = "text",
                    text = "I compiled the latest activation, retention, and latency metrics into a shareable Page.",
                    createdAt = now - 2 * hour - 2 * min
                ),
                MessageEntity(
                    id = "msg_sora_2",
                    spaceId = personal.id,
                    threadId = sora.id,
                    threadKind = "bot",
                    senderRole = "bot",
                    senderBotId = sora.id,
                    senderName = sora.name,
                    blockKind = "page",
                    text = "Q4 Launch Readiness Brief — Activation 68.4% (+6.2%), P95 latency 142ms, 0 P1 blockers.",
                    linkedPageId = "page_launch",
                    linkedPageTitle = "Q4 Launch Readiness Brief",
                    createdAt = now - 2 * hour
                )
            )
        )

        // Messages for Mina
        dao.upsertMessages(
            listOf(
                MessageEntity(
                    id = "msg_mina_1",
                    spaceId = personal.id,
                    threadId = mina.id,
                    threadKind = "bot",
                    senderRole = "bot",
                    senderBotId = mina.id,
                    senderName = mina.name,
                    blockKind = "text",
                    text = "Saved 3 notes from yesterday's SDK changelog review into Space memory.",
                    createdAt = now - 6 * hour
                )
            )
        )

        // Group chat messages
        dao.upsertMessages(
            listOf(
                MessageEntity(
                    id = "msg_grp_1",
                    spaceId = personal.id,
                    threadId = launchGroup.id,
                    threadKind = "group",
                    senderRole = "user",
                    senderName = "Marek",
                    blockKind = "text",
                    text = "@Ada @Linus @Sora give me a quick status check before launch.",
                    createdAt = now - 24 * min
                ),
                MessageEntity(
                    id = "msg_grp_2",
                    spaceId = personal.id,
                    threadId = launchGroup.id,
                    threadKind = "group",
                    senderRole = "bot",
                    senderBotId = ada.id,
                    senderName = ada.name,
                    blockKind = "text",
                    text = "Stakeholder brief is drafted and waiting on your send approval.",
                    createdAt = now - 21 * min
                ),
                MessageEntity(
                    id = "msg_grp_3",
                    spaceId = personal.id,
                    threadId = launchGroup.id,
                    threadKind = "group",
                    senderRole = "bot",
                    senderBotId = linus.id,
                    senderName = linus.name,
                    blockKind = "text",
                    text = "Build #842 is green across Android, Linux, and macOS artifacts.",
                    createdAt = now - 20 * min
                ),
                MessageEntity(
                    id = "msg_grp_4",
                    spaceId = personal.id,
                    threadId = launchGroup.id,
                    threadKind = "group",
                    senderRole = "bot",
                    senderBotId = sora.id,
                    senderName = sora.name,
                    blockKind = "text",
                    text = "Updated the conversion numbers in the launch brief — activation is up 6.2% week over week.",
                    createdAt = now - 18 * min
                )
            )
        )

        // Atlas message in Team Ops
        dao.upsertMessage(
            MessageEntity(
                id = "msg_atlas_1",
                spaceId = teamOps.id,
                threadId = atlas.id,
                threadKind = "bot",
                senderRole = "bot",
                senderBotId = atlas.id,
                senderName = atlas.name,
                blockKind = "text",
                text = "Cluster health nominal across eu-west and us-east. Zero alert pages in the last 24h.",
                createdAt = now - 50 * min
            )
        )

        // Routines + runs
        val rMorning = RoutineEntity(
            id = "rt_morning",
            spaceId = personal.id,
            botId = ada.id,
            name = "Morning briefing",
            prompt = "Check today's calendar, unread priority mail, and overdue board tickets. Summarize top 3 actions.",
            scheduleLabel = "Weekdays at 08:30",
            runMode = "alongside",
            active = true,
            lastRunAt = now - 3 * hour,
            lastStatus = "succeeded"
        )
        val rCiWatch = RoutineEntity(
            id = "rt_ci_watch",
            spaceId = personal.id,
            botId = linus.id,
            name = "Release CI watch",
            prompt = "Inspect open PRs targeting release branches and post any failing checks or stale reviews.",
            scheduleLabel = "Every 2 hours",
            runMode = "in_chat",
            active = true,
            lastRunAt = now - 40 * min,
            lastStatus = "succeeded"
        )
        val rGrowth = RoutineEntity(
            id = "rt_growth",
            spaceId = personal.id,
            botId = sora.id,
            name = "Weekly funnel digest",
            prompt = "Refresh activation and retention metrics and update the Launch Readiness Page.",
            scheduleLabel = "Mondays at 09:00",
            runMode = "alongside",
            active = false,
            lastRunAt = now - 3 * 24 * hour,
            lastStatus = "succeeded"
        )
        dao.upsertRoutine(rMorning)
        dao.upsertRoutine(rCiWatch)
        dao.upsertRoutine(rGrowth)

        dao.upsertRoutineRun(
            RoutineRunEntity(
                id = "run_1",
                routineId = rMorning.id,
                spaceId = personal.id,
                botId = ada.id,
                status = "succeeded",
                summary = "Summarized 4 meetings, 2 urgent threads, and drafted stakeholder email.",
                startedAt = now - 3 * hour,
                durationMs = 2140
            )
        )
        dao.upsertRoutineRun(
            RoutineRunEntity(
                id = "run_2",
                routineId = rCiWatch.id,
                spaceId = personal.id,
                botId = linus.id,
                status = "succeeded",
                summary = "Verified PR #842 checks (14/14 green).",
                startedAt = now - 40 * min,
                durationMs = 1680
            )
        )

        // Memory notes & Open work scratchpad
        dao.upsertMemoryNote(
            MemoryNoteEntity(
                id = "mem_space_1",
                spaceId = personal.id,
                botId = null,
                path = "MEMORY.md",
                content = "- Launch window for v2.4 is Thursday 10:00 UTC.\n- Stakeholder updates go to team-leads@rakazo.com every Wednesday.\n- Prefer concise bullet summaries with owners and dates.",
                revision = 3,
                updatedAt = now - 2 * hour
            )
        )
        dao.upsertMemoryNote(
            MemoryNoteEntity(
                id = "mem_ada_1",
                spaceId = personal.id,
                botId = ada.id,
                path = "ada/preferences.md",
                content = "- Protect deep-work blocks before 11:00 unless marked urgent.\n- Always ask before sending external emails.",
                revision = 2,
                updatedAt = now - 5 * hour
            )
        )
        dao.upsertMemoryNote(
            MemoryNoteEntity(
                id = "mem_linus_1",
                spaceId = personal.id,
                botId = linus.id,
                path = "linus/release-checklist.md",
                content = "- Tag format: vX.Y.Z\n- Verify signed APK + desktop artifacts before announcement.",
                revision = 1,
                updatedAt = now - 24 * hour
            )
        )
        dao.upsertScratchpadItem(
            ScratchpadItemEntity("sp_1", personal.id, ada.id, "Send weekly stakeholder brief", "Draft ready; awaiting approval card", false, now - 5 * min)
        )
        dao.upsertScratchpadItem(
            ScratchpadItemEntity("sp_2", personal.id, ada.id, "Confirm Friday design review slot", "Moved to 14:00", true, now - 30 * min)
        )
        dao.upsertScratchpadItem(
            ScratchpadItemEntity("sp_3", personal.id, linus.id, "Tag v2.4.0 after final approval", "Wait for Launch Readiness sign-off", false, now - 20 * min)
        )

        // Pages & comments
        val launchPage = PageEntity(
            id = "page_launch",
            spaceId = personal.id,
            botId = sora.id,
            title = "Q4 Launch Readiness Brief",
            summary = "Live overview of activation, latency, and release blockers ahead of v2.4.",
            markdownBody = """
                ## Executive Summary
                Release v2.4 has cleared all automated checks and shows measurable improvement in first-run onboarding completion.

                ## Key Findings
                - **Onboarding Activation**: Rose from 62.2% to 68.4% after simplifying first-bot creation.
                - **Thread Responsiveness**: P95 streaming latency dropped to 142ms across mobile and desktop clients.
                - **Remaining Actions**: Send stakeholder brief (Ada) and tag final release binary (Linus).

                ## Next Checkpoint
                Thursday 10:00 UTC go/no-go review in #launch-readiness.
            """.trimIndent(),
            metricsCsv = "Activation:68.4% (+6.2%)|P95 Latency:142 ms|Open Blockers:0|Test Coverage:94.1%",
            visibility = "space",
            pinned = true,
            updatedAt = now - 2 * hour
        )
        val postmortemPage = PageEntity(
            id = "page_infra",
            spaceId = personal.id,
            botId = linus.id,
            title = "v2.4 Build & Signing Matrix",
            summary = "Verification table for Android APK, macOS Universal, and Docker images.",
            markdownBody = """
                ## Artifact Verification
                - **Android Debug & Release**: SDK 36 / AGP 9.1.1 verified.
                - **Server Container**: linux/amd64 + linux/arm64 published to registry.
                - **Desktop Wrapper**: Signed & notarized smoke tests passed.
            """.trimIndent(),
            metricsCsv = "Passing Suites:14/14|Artifact Size:24.8 MB|CVEs:0",
            visibility = "private",
            pinned = false,
            updatedAt = now - 8 * hour
        )
        dao.upsertPage(launchPage)
        dao.upsertPage(postmortemPage)
        dao.upsertPageComment(
            PageCommentEntity(
                id = "pc_1",
                pageId = launchPage.id,
                sectionHeading = "Key Findings",
                authorName = "Marek",
                body = "Can we add mobile vs desktop breakdown to the activation metric?",
                resolved = false,
                createdAt = now - hour
            )
        )

        // Integrations & Approval Rules
        val seededIntegrations = RakazoCatalog.integrations.map { spec ->
            val connected = spec.key in setOf("github", "gmail", "gcal", "browser")
            IntegrationEntity(
                id = "int_${personal.id}_${spec.key}",
                spaceId = personal.id,
                key = spec.key,
                name = spec.name,
                category = spec.category,
                description = spec.description,
                connected = connected,
                accountLabel = if (connected) "marek@rakazo.local" else "",
                toolsCsv = spec.tools.joinToString(",")
            )
        }
        dao.upsertIntegrations(seededIntegrations)

        dao.upsertApprovalRule(ApprovalRuleEntity("rule_1", personal.id, "github.list_prs", "allow"))
        dao.upsertApprovalRule(ApprovalRuleEntity("rule_2", personal.id, "gcal.list_events", "allow"))
        dao.upsertApprovalRule(ApprovalRuleEntity("rule_3", personal.id, "gmail.send", "ask"))
        dao.upsertApprovalRule(ApprovalRuleEntity("rule_4", personal.id, "github.merge_pr", "ask"))
        dao.upsertApprovalRule(ApprovalRuleEntity("rule_5", personal.id, "browser.fill_form", "block"))

        // MCP Servers & Skills
        dao.upsertMcpServer(
            McpServerEntity(
                id = "mcp_linear",
                spaceId = personal.id,
                name = "Linear Workspace MCP",
                endpoint = "https://mcp.linear.app/sse",
                transport = "https",
                enabled = true,
                toolCount = 11,
                healthStatus = "healthy",
                lastCheckedAt = now - hour
            )
        )
        dao.upsertMcpServer(
            McpServerEntity(
                id = "mcp_sentry",
                spaceId = personal.id,
                name = "Sentry Error Triage",
                endpoint = "https://mcp.sentry.dev/mcp",
                transport = "https",
                enabled = true,
                toolCount = 6,
                healthStatus = "healthy",
                lastCheckedAt = now - 2 * hour
            )
        )

        dao.upsertSkill(
            SkillEntity(
                id = "sk_brief",
                spaceId = personal.id,
                name = "executive-brief",
                description = "Structure multi-source updates into Decisions, Risks, and Next Steps.",
                playbook = "1. Lead with decisions needed today.\n2. Group risks by owner and deadline.\n3. Keep every bullet under 18 words.",
                builtIn = true,
                sharedWithOrg = true,
                updatedAt = now - 3 * 24 * hour
            )
        )
        dao.upsertSkill(
            SkillEntity(
                id = "sk_pr_audit",
                spaceId = personal.id,
                name = "release-pr-audit",
                description = "Checklist for verifying migrations, rollback safety, and CI checks.",
                playbook = "1. Check database migrations for backward compatibility.\n2. Verify unit and integration test results.\n3. Confirm changelog entry exists.",
                builtIn = false,
                sharedWithOrg = true,
                updatedAt = now - 24 * hour
            )
        )

        // Board Tickets
        dao.upsertTicket(
            TicketEntity("tkt_101", personal.id, "RAK-101", "Approve Q4 stakeholder email send", "Review Ada's drafted summary and confirm external recipients.", "todo", "high", ada.id, now - 10 * min)
        )
        dao.upsertTicket(
            TicketEntity("tkt_102", personal.id, "RAK-102", "Tag and verify release v2.4.0", "Run final smoke test across Android and desktop builds.", "in_progress", "urgent", linus.id, now - 35 * min)
        )
        dao.upsertTicket(
            TicketEntity("tkt_103", personal.id, "RAK-103", "Add mobile breakdown to Launch Brief", "Include iOS/Android split in Q4 Launch Readiness Brief Page.", "in_review", "medium", sora.id, now - hour)
        )
        dao.upsertTicket(
            TicketEntity("tkt_104", personal.id, "RAK-104", "Audit SDK changelog breaking changes", "Document migration notes in Space memory.", "done", "low", mina.id, now - 6 * hour)
        )
        dao.upsertTicketComment(
            TicketCommentEntity("tc_1", "tkt_102", "Linus", "All 14 CI jobs passed on commit 9f2a1d.", now - 30 * min)
        )

        // Vault items
        dao.upsertVaultItem(
            VaultItemEntity("v_1", personal.id, "login", "GitHub Release Bot", "https://github.com", "gh_bot_user / ••••••••", "Used by Linus for release checks", false, now - 40 * min)
        )
        dao.upsertVaultItem(
            VaultItemEntity("v_2", personal.id, "api_key", "OpenRouter Production Key", "OPENROUTER_API_KEY", "sk-or-v1-8f92••••••••4c1a", "Shared across Space bots", true, now - 2 * hour)
        )
        dao.upsertVaultItem(
            VaultItemEntity("v_3", personal.id, "variable", "Staging API Base", "STAGING_API_URL", "https://staging-api.rakazo.local", "Read-only environment endpoint", true, 0L)
        )

        // Model connections
        dao.upsertModelConnection(
            ModelConnectionEntity("mc_1", personal.id, "openrouter", "OpenRouter Workspace", "anthropic/claude-sonnet-4", connected = true, isDefaultChat = true)
        )
        dao.upsertModelConnection(
            ModelConnectionEntity("mc_2", personal.id, "openai", "OpenAI Direct", "gpt-4.1", connected = true, isDefaultChat = false)
        )
        dao.upsertModelConnection(
            ModelConnectionEntity("mc_3", personal.id, "ollama", "Local Ollama", "qwen3-32b", connected = false, isDefaultChat = false, endpointUrl = "http://127.0.0.1:11434/v1")
        )
    }
}
