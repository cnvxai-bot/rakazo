package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "spaces")
data class SpaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val organizationName: String,
    val isDefault: Boolean = false,
    val ticketPrefix: String = "RAK",
    val nextTicketNumber: Int = 100,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_sections")
data class ChatSectionEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val name: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "bots")
data class BotEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val name: String,
    val roleSummary: String,
    val emailAddress: String,
    val colorId: String,
    val accessoryId: String,
    val modelId: String,
    val thinkingLevel: String = "medium",
    val instructions: String,
    val computerScope: String = "team",
    val computerOnline: Boolean = true,
    val computerUrl: String = "https://console.rakazo.local",
    val notificationsEnabled: Boolean = true,
    val readAloudEnabled: Boolean = false,
    val sharedMemoryEnabled: Boolean = true,
    val canDelegateToBots: Boolean = true,
    val pinned: Boolean = false,
    val unreadCount: Int = 0,
    val working: Boolean = false,
    val archived: Boolean = false,
    val snoozedUntil: Long = 0L,
    val sectionId: String? = null,
    val draftText: String = "",
    val lastPreview: String = "",
    val lastActivityAt: Long = System.currentTimeMillis(),
    val templateId: String? = null
)

@Entity(tableName = "group_chats")
data class GroupChatEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val name: String,
    val memberBotIdsCsv: String,
    val pinned: Boolean = false,
    val unreadCount: Int = 0,
    val working: Boolean = false,
    val archived: Boolean = false,
    val snoozedUntil: Long = 0L,
    val sectionId: String? = null,
    val draftText: String = "",
    val lastPreview: String = "",
    val lastActivityAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val threadId: String,
    val threadKind: String, // "bot" | "group"
    val senderRole: String, // "user" | "bot" | "system"
    val senderBotId: String? = null,
    val senderName: String,
    val blockKind: String, // "text" | "ask" | "page" | "routine_event"
    val text: String,
    val stepsJson: String = "[]", // serialized List<ThreadStep>
    val askOptionsJson: String = "[]", // serialized List<AskOption>
    val askStatus: String = "", // "" | "pending" | "answered" | "dismissed"
    val askAnswer: String = "",
    val askToolName: String = "",
    val linkedPageId: String? = null,
    val linkedPageTitle: String? = null,
    val attachmentLabel: String? = null,
    val attachmentUri: String? = null,
    val replyToText: String? = null,
    val reactionEmoji: String? = null,
    val pinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val botId: String,
    val name: String,
    val prompt: String,
    val scheduleLabel: String,
    val runMode: String = "alongside", // "alongside" | "in_chat"
    val active: Boolean = true,
    val endDateLabel: String = "",
    val lastRunAt: Long = 0L,
    val lastStatus: String = "idle",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "routine_runs")
data class RoutineRunEntity(
    @PrimaryKey val id: String,
    val routineId: String,
    val spaceId: String,
    val botId: String,
    val status: String, // "succeeded" | "waiting_input" | "failed"
    val summary: String,
    val startedAt: Long = System.currentTimeMillis(),
    val durationMs: Long = 1420L
)

@Entity(tableName = "memory_notes")
data class MemoryNoteEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val botId: String?, // null = Space shared memory
    val path: String,
    val content: String,
    val revision: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scratchpad_items")
data class ScratchpadItemEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val botId: String,
    val title: String,
    val notes: String = "",
    val done: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val botId: String,
    val title: String,
    val summary: String,
    val markdownBody: String,
    val metricsCsv: String = "", // "Label:Value|Label:Value"
    val visibility: String = "space", // "private" | "space" | "link"
    val pinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "page_comments")
data class PageCommentEntity(
    @PrimaryKey val id: String,
    val pageId: String,
    val sectionHeading: String,
    val authorName: String,
    val body: String,
    val resolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "integrations")
data class IntegrationEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val key: String,
    val name: String,
    val category: String,
    val description: String,
    val connected: Boolean = false,
    val accountLabel: String = "",
    val toolsCsv: String = ""
)

@Entity(tableName = "approval_rules")
data class ApprovalRuleEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val toolOrSite: String,
    val policy: String // "allow" | "ask" | "block"
)

@Entity(tableName = "mcp_servers")
data class McpServerEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val name: String,
    val endpoint: String,
    val transport: String = "https", // "https" | "stdio"
    val enabled: Boolean = true,
    val toolCount: Int = 4,
    val healthStatus: String = "healthy",
    val lastCheckedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val name: String,
    val description: String,
    val playbook: String,
    val builtIn: Boolean = false,
    val sharedWithOrg: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val refCode: String,
    val title: String,
    val description: String,
    val status: String = "todo",
    val priority: String = "medium",
    val assigneeBotId: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ticket_comments")
data class TicketCommentEntity(
    @PrimaryKey val id: String,
    val ticketId: String,
    val authorName: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val kind: String, // "login" | "api_key" | "card" | "contact" | "variable"
    val title: String,
    val originOrKey: String,
    val secretValue: String,
    val note: String = "",
    val allBots: Boolean = true,
    val lastUsedAt: Long = 0L
)

@Entity(tableName = "model_connections")
data class ModelConnectionEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val providerId: String,
    val label: String,
    val defaultModel: String,
    val connected: Boolean = true,
    val isDefaultChat: Boolean = false,
    val endpointUrl: String = ""
)
