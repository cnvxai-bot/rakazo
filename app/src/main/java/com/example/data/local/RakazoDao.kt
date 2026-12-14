package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RakazoDao {
    // Spaces
    @Query("SELECT * FROM spaces ORDER BY isDefault DESC, createdAt ASC")
    fun observeSpaces(): Flow<List<SpaceEntity>>

    @Query("SELECT * FROM spaces WHERE id = :id LIMIT 1")
    suspend fun getSpace(id: String): SpaceEntity?

    @Query("SELECT COUNT(*) FROM spaces")
    suspend fun countSpaces(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSpace(space: SpaceEntity)

    @Query("DELETE FROM spaces WHERE id = :spaceId")
    suspend fun deleteSpace(spaceId: String)

    // Chat sections
    @Query("SELECT * FROM chat_sections WHERE spaceId = :spaceId ORDER BY sortOrder ASC, name ASC")
    fun observeSections(spaceId: String): Flow<List<ChatSectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSection(section: ChatSectionEntity)

    @Query("DELETE FROM chat_sections WHERE id = :sectionId")
    suspend fun deleteSection(sectionId: String)

    // Bots
    @Query("SELECT * FROM bots WHERE spaceId = :spaceId ORDER BY pinned DESC, lastActivityAt DESC")
    fun observeBots(spaceId: String): Flow<List<BotEntity>>

    @Query("SELECT * FROM bots WHERE id = :botId LIMIT 1")
    fun observeBot(botId: String): Flow<BotEntity?>

    @Query("SELECT * FROM bots WHERE id = :botId LIMIT 1")
    suspend fun getBot(botId: String): BotEntity?

    @Query("SELECT * FROM bots WHERE spaceId = :spaceId")
    suspend fun getBotsInSpace(spaceId: String): List<BotEntity>

    @Query("SELECT COUNT(*) FROM bots WHERE unreadCount > 0 AND archived = 0 AND (snoozedUntil = 0 OR snoozedUntil <= :now)")
    fun observeTotalUnreadBots(now: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBot(bot: BotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBots(bots: List<BotEntity>)

    @Query("DELETE FROM bots WHERE id = :botId")
    suspend fun deleteBot(botId: String)

    // Group chats
    @Query("SELECT * FROM group_chats WHERE spaceId = :spaceId ORDER BY pinned DESC, lastActivityAt DESC")
    fun observeGroups(spaceId: String): Flow<List<GroupChatEntity>>

    @Query("SELECT * FROM group_chats WHERE id = :groupId LIMIT 1")
    fun observeGroup(groupId: String): Flow<GroupChatEntity?>

    @Query("SELECT * FROM group_chats WHERE id = :groupId LIMIT 1")
    suspend fun getGroup(groupId: String): GroupChatEntity?

    @Query("SELECT COUNT(*) FROM group_chats WHERE unreadCount > 0 AND archived = 0 AND (snoozedUntil = 0 OR snoozedUntil <= :now)")
    fun observeTotalUnreadGroups(now: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: GroupChatEntity)

    @Query("DELETE FROM group_chats WHERE id = :groupId")
    suspend fun deleteGroup(groupId: String)

    // Messages
    @Query("SELECT * FROM messages WHERE spaceId = :spaceId AND threadId = :threadId ORDER BY createdAt ASC")
    fun observeThreadMessages(spaceId: String, threadId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE spaceId = :spaceId AND askStatus = 'pending' ORDER BY createdAt DESC")
    fun observePendingAsks(spaceId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE spaceId = :spaceId AND text LIKE '%' || :query || '%' ORDER BY createdAt DESC LIMIT 30")
    suspend fun searchMessages(spaceId: String, query: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE id = :messageId LIMIT 1")
    suspend fun getMessage(messageId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE spaceId = :spaceId AND threadId = :threadId ORDER BY createdAt ASC")
    suspend fun getThreadMessagesOnce(spaceId: String, threadId: String): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessages(messages: List<MessageEntity>)

    @Query("DELETE FROM messages WHERE spaceId = :spaceId AND threadId = :threadId")
    suspend fun clearThreadMessages(spaceId: String, threadId: String)

    // Routines & runs
    @Query("SELECT * FROM routines WHERE spaceId = :spaceId ORDER BY active DESC, createdAt DESC")
    fun observeRoutinesInSpace(spaceId: String): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE botId = :botId ORDER BY active DESC, createdAt DESC")
    fun observeBotRoutines(botId: String): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :routineId LIMIT 1")
    suspend fun getRoutine(routineId: String): RoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: String)

    @Query("SELECT * FROM routine_runs WHERE routineId = :routineId ORDER BY startedAt DESC")
    fun observeRoutineRuns(routineId: String): Flow<List<RoutineRunEntity>>

    @Query("SELECT * FROM routine_runs WHERE spaceId = :spaceId ORDER BY startedAt DESC LIMIT 40")
    fun observeSpaceRoutineRuns(spaceId: String): Flow<List<RoutineRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutineRun(run: RoutineRunEntity)

    // Memory & scratchpad
    @Query("SELECT * FROM memory_notes WHERE spaceId = :spaceId ORDER BY updatedAt DESC")
    fun observeMemoryNotes(spaceId: String): Flow<List<MemoryNoteEntity>>

    @Query("SELECT * FROM memory_notes WHERE botId = :botId ORDER BY updatedAt DESC")
    fun observeBotMemoryNotes(botId: String): Flow<List<MemoryNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryNote(note: MemoryNoteEntity)

    @Query("DELETE FROM memory_notes WHERE id = :noteId")
    suspend fun deleteMemoryNote(noteId: String)

    @Query("SELECT * FROM scratchpad_items WHERE botId = :botId ORDER BY done ASC, updatedAt DESC")
    fun observeScratchpad(botId: String): Flow<List<ScratchpadItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScratchpadItem(item: ScratchpadItemEntity)

    @Query("DELETE FROM scratchpad_items WHERE id = :itemId")
    suspend fun deleteScratchpadItem(itemId: String)

    // Pages & comments
    @Query("SELECT * FROM pages WHERE spaceId = :spaceId ORDER BY pinned DESC, updatedAt DESC")
    fun observePages(spaceId: String): Flow<List<PageEntity>>

    @Query("SELECT * FROM pages WHERE id = :pageId LIMIT 1")
    fun observePage(pageId: String): Flow<PageEntity?>

    @Query("SELECT * FROM pages WHERE id = :pageId LIMIT 1")
    suspend fun getPage(pageId: String): PageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPage(page: PageEntity)

    @Query("DELETE FROM pages WHERE id = :pageId")
    suspend fun deletePage(pageId: String)

    @Query("SELECT * FROM page_comments WHERE pageId = :pageId ORDER BY resolved ASC, createdAt DESC")
    fun observePageComments(pageId: String): Flow<List<PageCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPageComment(comment: PageCommentEntity)

    // Integrations, Approvals, MCP, Skills
    @Query("SELECT * FROM integrations WHERE spaceId = :spaceId ORDER BY connected DESC, name ASC")
    fun observeIntegrations(spaceId: String): Flow<List<IntegrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntegration(integration: IntegrationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntegrations(integrations: List<IntegrationEntity>)

    @Query("SELECT * FROM approval_rules WHERE spaceId = :spaceId ORDER BY toolOrSite ASC")
    fun observeApprovalRules(spaceId: String): Flow<List<ApprovalRuleEntity>>

    @Query("SELECT * FROM approval_rules WHERE spaceId = :spaceId AND toolOrSite = :toolOrSite LIMIT 1")
    suspend fun getApprovalRule(spaceId: String, toolOrSite: String): ApprovalRuleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApprovalRule(rule: ApprovalRuleEntity)

    @Query("DELETE FROM approval_rules WHERE id = :ruleId")
    suspend fun deleteApprovalRule(ruleId: String)

    @Query("SELECT * FROM mcp_servers WHERE spaceId = :spaceId ORDER BY name ASC")
    fun observeMcpServers(spaceId: String): Flow<List<McpServerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMcpServer(server: McpServerEntity)

    @Query("DELETE FROM mcp_servers WHERE id = :serverId")
    suspend fun deleteMcpServer(serverId: String)

    @Query("SELECT * FROM skills WHERE spaceId = :spaceId ORDER BY builtIn ASC, updatedAt DESC")
    fun observeSkills(spaceId: String): Flow<List<SkillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSkill(skill: SkillEntity)

    @Query("DELETE FROM skills WHERE id = :skillId")
    suspend fun deleteSkill(skillId: String)

    // Board & tickets
    @Query("SELECT * FROM tickets WHERE spaceId = :spaceId ORDER BY updatedAt DESC")
    fun observeTickets(spaceId: String): Flow<List<TicketEntity>>

    @Query("SELECT * FROM tickets WHERE id = :ticketId LIMIT 1")
    fun observeTicket(ticketId: String): Flow<TicketEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(ticket: TicketEntity)

    @Query("DELETE FROM tickets WHERE id = :ticketId")
    suspend fun deleteTicket(ticketId: String)

    @Query("SELECT * FROM ticket_comments WHERE ticketId = :ticketId ORDER BY createdAt ASC")
    fun observeTicketComments(ticketId: String): Flow<List<TicketCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicketComment(comment: TicketCommentEntity)

    // Vault
    @Query("SELECT * FROM vault_items WHERE spaceId = :spaceId ORDER BY title ASC")
    fun observeVaultItems(spaceId: String): Flow<List<VaultItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVaultItem(item: VaultItemEntity)

    @Query("DELETE FROM vault_items WHERE id = :itemId")
    suspend fun deleteVaultItem(itemId: String)

    // Model connections
    @Query("SELECT * FROM model_connections WHERE spaceId = :spaceId ORDER BY isDefaultChat DESC, label ASC")
    fun observeModelConnections(spaceId: String): Flow<List<ModelConnectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModelConnection(conn: ModelConnectionEntity)

    @Query("DELETE FROM model_connections WHERE id = :id")
    suspend fun deleteModelConnection(id: String)

    @Update
    suspend fun updateSpace(space: SpaceEntity)
}
