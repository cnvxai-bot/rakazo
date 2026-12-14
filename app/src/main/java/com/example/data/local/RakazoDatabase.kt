package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SpaceEntity::class,
        ChatSectionEntity::class,
        BotEntity::class,
        GroupChatEntity::class,
        MessageEntity::class,
        RoutineEntity::class,
        RoutineRunEntity::class,
        MemoryNoteEntity::class,
        ScratchpadItemEntity::class,
        PageEntity::class,
        PageCommentEntity::class,
        IntegrationEntity::class,
        ApprovalRuleEntity::class,
        McpServerEntity::class,
        SkillEntity::class,
        TicketEntity::class,
        TicketCommentEntity::class,
        VaultItemEntity::class,
        ModelConnectionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RakazoDatabase : RoomDatabase() {
    abstract fun dao(): RakazoDao

    companion object {
        @Volatile
        private var INSTANCE: RakazoDatabase? = null

        fun getInstance(context: Context): RakazoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RakazoDatabase::class.java,
                    "rakazo.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
