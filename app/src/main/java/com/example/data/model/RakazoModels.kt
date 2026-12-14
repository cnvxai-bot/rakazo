package com.example.data.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

enum class ApprovalMode(val id: String, val label: String, val description: String) {
    ASK("ask", "Ask", "Ask before actions that change state, cost money, or reach new sites."),
    AUTO("auto", "Auto", "Review actions automatically against your request and ask when unsure."),
    NEVER_ASK("never", "Never ask", "Run tool calls without pausing for confirmation (Block rules still apply).")
}

enum class ToolRulePolicy(val id: String, val label: String) {
    ALLOW("allow", "Allow"),
    ASK("ask", "Ask"),
    BLOCK("block", "Block")
}

enum class ThinkingLevel(val id: String, val label: String) {
    OFF("off", "Off"),
    LOW("low", "Low"),
    MEDIUM("medium", "Medium"),
    HIGH("high", "High")
}

enum class ThemeScheme(val id: String, val label: String) {
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    SYSTEM("system", "System")
}

enum class BotColor(val id: String, val label: String, val color: Color, val darkEyes: Boolean = false) {
    COBALT("cobalt", "Cobalt", Color(0xFF2563EB)),
    EMERALD("emerald", "Emerald", Color(0xFF10B981), darkEyes = true),
    AMBER("amber", "Amber", Color(0xFFF59E0B), darkEyes = true),
    ROSE("rose", "Rose", Color(0xFFF43F5E)),
    VIOLET("violet", "Violet", Color(0xFF8B5CF6)),
    TEAL("teal", "Teal", Color(0xFF14B8A6), darkEyes = true),
    CORAL("coral", "Coral", Color(0xFFFB7185), darkEyes = true),
    SLATE("slate", "Slate", Color(0xFF475569)),
    INDIGO("indigo", "Indigo", Color(0xFF4F46E5));

    companion object {
        fun fromId(id: String): BotColor = entries.find { it.id == id } ?: COBALT
    }
}

enum class BotAccessory(val id: String, val label: String) {
    NONE("default", "Default"),
    GLASSES("sunglasses", "Sunglasses"),
    HEADPHONES("headphones", "Headphones"),
    BEANIE("beanie", "Beanie"),
    CAP("cap", "Cap"),
    TIE("tie", "Tie"),
    BOW_TIE("bow-tie", "Bow Tie"),
    SPROUT("sprout", "Sprout"),
    FLOWER("flower", "Flower");

    companion object {
        fun fromId(id: String): BotAccessory = entries.find { it.id == id } ?: NONE
    }
}

enum class ComputerScope(val id: String, val label: String, val summary: String) {
    TEAM("team", "Team Computer", "Shares files, tools, and checkpointed browser state inside this Space."),
    PRIVATE("private", "Private Computer", "Isolates files, shell history, and browser identity to this bot.")
}

enum class RoutineRunMode(val id: String, val label: String) {
    ALONGSIDE("alongside", "Alongside chat"),
    IN_CHAT("in_chat", "In chat")
}

enum class PageVisibility(val id: String, val label: String) {
    PRIVATE("private", "Only you"),
    SPACE("space", "Space members"),
    LINK("link", "Anyone with link")
}

enum class TicketStatus(val id: String, val label: String) {
    TODO("todo", "To do"),
    IN_PROGRESS("in_progress", "In progress"),
    IN_REVIEW("in_review", "In review"),
    DONE("done", "Done"),
    ARCHIVED("archived", "Archived");

    companion object {
        fun fromId(id: String): TicketStatus = entries.find { it.id == id } ?: TODO
    }
}

enum class TicketPriority(val id: String, val label: String) {
    LOW("low", "Low"),
    MEDIUM("medium", "Medium"),
    HIGH("high", "High"),
    URGENT("urgent", "Urgent");

    companion object {
        fun fromId(id: String): TicketPriority = entries.find { it.id == id } ?: MEDIUM
    }
}

enum class VaultKind(val id: String, val label: String) {
    LOGIN("login", "Logins"),
    API_KEY("api_key", "API Keys"),
    CARD("card", "Cards"),
    CONTACT("contact", "Contacts"),
    VARIABLE("variable", "Variables");

    companion object {
        fun fromId(id: String): VaultKind = entries.find { it.id == id } ?: LOGIN
    }
}

data class ThreadStep(
    val tool: String,
    val summary: String,
    val status: String = "done"
) {
    companion object {
        fun encodeList(steps: List<ThreadStep>): String {
            val arr = JSONArray()
            steps.forEach { step ->
                arr.put(
                    JSONObject()
                        .put("tool", step.tool)
                        .put("summary", step.summary)
                        .put("status", step.status)
                )
            }
            return arr.toString()
        }

        fun decodeList(raw: String): List<ThreadStep> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                List(arr.length()) { i ->
                    val obj = arr.getJSONObject(i)
                    ThreadStep(
                        tool = obj.optString("tool"),
                        summary = obj.optString("summary"),
                        status = obj.optString("status", "done")
                    )
                }
            }.getOrDefault(emptyList())
        }
    }
}

data class AskOption(
    val id: String,
    val label: String
) {
    companion object {
        fun encodeList(options: List<AskOption>): String {
            val arr = JSONArray()
            options.forEach { opt ->
                arr.put(
                    JSONObject()
                        .put("id", opt.id)
                        .put("label", opt.label)
                )
            }
            return arr.toString()
        }

        fun decodeList(raw: String): List<AskOption> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                List(arr.length()) { i ->
                    val obj = arr.getJSONObject(i)
                    AskOption(
                        id = obj.optString("id"),
                        label = obj.optString("label")
                    )
                }
            }.getOrDefault(emptyList())
        }
    }
}

data class BotTemplateSpec(
    val id: String,
    val name: String,
    val roleSummary: String,
    val description: String,
    val colorId: String,
    val accessoryId: String,
    val instructions: String,
    val defaultModel: String,
    val suggestedApps: List<String>,
    val defaultRoutineName: String,
    val defaultRoutineCron: String,
    val defaultRoutinePrompt: String
)

data class IntegrationCatalogSpec(
    val key: String,
    val name: String,
    val category: String,
    val description: String,
    val tools: List<String>
)

data class ModelProviderSpec(
    val id: String,
    val name: String,
    val description: String,
    val models: List<String>,
    val requiresApiKey: Boolean = true
)

object RakazoCatalog {
    val providers = listOf(
        ModelProviderSpec(
            id = "openrouter",
            name = "OpenRouter",
            description = "Unified gateway across frontier and open models.",
            models = listOf("anthropic/claude-sonnet-4", "openai/gpt-4.1", "google/gemini-2.5-pro", "deepseek/deepseek-r1")
        ),
        ModelProviderSpec(
            id = "anthropic",
            name = "Anthropic",
            description = "Claude models for coding, research, and computer use.",
            models = listOf("claude-sonnet-4", "claude-opus-4", "claude-haiku-3.5")
        ),
        ModelProviderSpec(
            id = "openai",
            name = "OpenAI",
            description = "GPT and reasoning models with structured tool calling.",
            models = listOf("gpt-4.1", "o3", "gpt-4.1-mini")
        ),
        ModelProviderSpec(
            id = "google",
            name = "Google Gemini",
            description = "Gemini models for multimodal reasoning and long context.",
            models = listOf("gemini-2.5-pro", "gemini-2.5-flash")
        ),
        ModelProviderSpec(
            id = "ollama",
            name = "Local / OpenAI-Compatible",
            description = "Self-hosted vLLM, Ollama, or LM Studio endpoint.",
            models = listOf("qwen3-32b", "llama-3.3-70b", "mistral-small-3.1"),
            requiresApiKey = false
        )
    )

    val integrations = listOf(
        IntegrationCatalogSpec(
            key = "github",
            name = "GitHub",
            category = "Engineering",
            description = "Read repositories, review pull requests, triage issues, and check CI status.",
            tools = listOf("github.list_prs", "github.read_issue", "github.comment_pr", "github.merge_pr")
        ),
        IntegrationCatalogSpec(
            key = "gmail",
            name = "Gmail",
            category = "Communication",
            description = "Search inbox threads, summarize unread mail, and draft or send replies.",
            tools = listOf("gmail.search", "gmail.read_thread", "gmail.create_draft", "gmail.send")
        ),
        IntegrationCatalogSpec(
            key = "slack",
            name = "Slack",
            category = "Communication",
            description = "Monitor team channels, look up threads, and post concise updates.",
            tools = listOf("slack.list_channels", "slack.read_history", "slack.post_message")
        ),
        IntegrationCatalogSpec(
            key = "linear",
            name = "Linear",
            category = "Planning",
            description = "Inspect sprint cycles, update ticket status, and link customer reports.",
            tools = listOf("linear.list_issues", "linear.update_issue", "linear.create_issue")
        ),
        IntegrationCatalogSpec(
            key = "notion",
            name = "Notion",
            category = "Knowledge",
            description = "Query workspace databases and append structured meeting notes.",
            tools = listOf("notion.search", "notion.read_page", "notion.append_blocks")
        ),
        IntegrationCatalogSpec(
            key = "gcal",
            name = "Google Calendar",
            category = "Scheduling",
            description = "Check upcoming meetings, find open slots, and schedule invites.",
            tools = listOf("gcal.list_events", "gcal.find_slots", "gcal.create_event")
        ),
        IntegrationCatalogSpec(
            key = "browser",
            name = "Web Browser",
            category = "Computer",
            description = "Shared or private Chromium session inside the bot's sandbox computer.",
            tools = listOf("browser.navigate", "browser.screenshot", "browser.click", "browser.fill_form")
        )
    )

    val botTemplates = listOf(
        BotTemplateSpec(
            id = "tpl_chief_staff",
            name = "Chief of Staff",
            roleSummary = "Daily briefings, cross-app triage, and follow-ups",
            description = "Synthesizes calendar, email, and board tickets into calm daily priorities.",
            colorId = "cobalt",
            accessoryId = "sunglasses",
            instructions = "You are a calm, decisive Chief of Staff. Keep briefings concise, surface blockers first, and turn open loops into tracked tasks.",
            defaultModel = "claude-sonnet-4",
            suggestedApps = listOf("gmail", "gcal", "slack"),
            defaultRoutineName = "Morning briefing",
            defaultRoutineCron = "Weekdays at 08:30",
            defaultRoutinePrompt = "Check today's calendar, unread priority threads, and overdue tickets. Summarize top 3 priorities."
        ),
        BotTemplateSpec(
            id = "tpl_release_eng",
            name = "Release Engineer",
            roleSummary = "PR reviews, CI triage, and changelog pages",
            description = "Monitors pull requests, investigates failing checks, and prepares release notes.",
            colorId = "emerald",
            accessoryId = "headphones",
            instructions = "You own release health. Verify CI checks, inspect diffs carefully, and always ask before merging or tagging a release.",
            defaultModel = "gpt-4.1",
            suggestedApps = listOf("github", "linear", "slack"),
            defaultRoutineName = "CI & PR watch",
            defaultRoutineCron = "Every 2 hours",
            defaultRoutinePrompt = "Inspect open release PRs and report any failing workflows or stale approvals."
        ),
        BotTemplateSpec(
            id = "tpl_growth_analyst",
            name = "Growth Analyst",
            roleSummary = "Metrics pages, funnel snapshots, and experiment logs",
            description = "Builds live KPI pages and watches conversion changes.",
            colorId = "violet",
            accessoryId = "sprout",
            instructions = "You turn raw product metrics into clean visual Pages with clear takeaways and actionable recommendations.",
            defaultModel = "gemini-2.5-pro",
            suggestedApps = listOf("notion", "browser"),
            defaultRoutineName = "Weekly growth digest",
            defaultRoutineCron = "Mondays at 09:00",
            defaultRoutinePrompt = "Refresh the weekly activation and retention numbers and publish an updated Page summary."
        ),
        BotTemplateSpec(
            id = "tpl_research_scout",
            name = "Research Scout",
            roleSummary = "Competitive briefs, docs synthesis, and web verification",
            description = "Uses a private computer browser to gather sources and cite every claim.",
            colorId = "amber",
            accessoryId = "beanie",
            instructions = "Verify facts directly from primary sources using your browser, cite links clearly, and store durable findings in memory.",
            defaultModel = "claude-sonnet-4",
            suggestedApps = listOf("browser", "notion"),
            defaultRoutineName = "Competitor changelog",
            defaultRoutineCron = "Fridays at 14:00",
            defaultRoutinePrompt = "Scan tracked product changelogs and compile notable releases into a digest."
        )
    )

    val routinePresets = listOf(
        "Every morning at 09:00",
        "Weekdays at 08:30",
        "Every hour",
        "Every 15 minutes",
        "Mondays at 09:00",
        "On inbound email",
        "On webhook trigger"
    )
}
