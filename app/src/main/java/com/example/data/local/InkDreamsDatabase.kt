package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalAccountEntity::class,
        ActiveSessionEntity::class,
        PlayerProfileEntity::class,
        ManuscriptEntity::class,
        PlayerPresenceEntity::class,
        ChatMessageEntity::class,
        SocialEventEntity::class,
        ShowcaseBookEntity::class,
        HomeFurnitureEntity::class,
        HomeWallEntity::class,
        SimRelationshipEntity::class,
        InventoryItemEntity::class,
        SavedCharacterEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class InkDreamsDatabase : RoomDatabase() {
    abstract fun dao(): InkDreamsDao

    companion object {
        @Volatile
        private var INSTANCE: InkDreamsDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN contractYears INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN edition INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN revisionRequired INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN revisionNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN signingEventDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN pendingRoyalty INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN gender TEXT NOT NULL DEFAULT 'WOMAN'")
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN bodyFrame TEXT NOT NULL DEFAULT 'FEMININE'")
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN clothingPreference TEXT NOT NULL DEFAULT 'EVERYTHING'")
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN facialHair TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE player_presences ADD COLUMN genderFrame TEXT NOT NULL DEFAULT 'FEMININE'")
                db.execSQL("ALTER TABLE player_presences ADD COLUMN facialHair TEXT NOT NULL DEFAULT 'NONE'")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_accounts ADD COLUMN preferredGender TEXT NOT NULL DEFAULT 'WOMAN'")
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN spouseMoney INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN prenupSigned INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN appearanceJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player_presences ADD COLUMN appearanceJson TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_characters` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `slotName` TEXT NOT NULL,
                        `fullName` TEXT NOT NULL,
                        `penName` TEXT NOT NULL,
                        `gender` TEXT NOT NULL,
                        `bodyFrame` TEXT NOT NULL,
                        `clothingPreference` TEXT NOT NULL,
                        `background` TEXT NOT NULL,
                        `aspiration` TEXT NOT NULL,
                        `careerId` TEXT NOT NULL,
                        `personalityTraits` TEXT NOT NULL,
                        `appearanceJson` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        `updatedAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_characters_userId` ON `saved_characters` (`userId`)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN visitedCountries TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE manuscripts ADD COLUMN translatedLanguages TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_profiles ADD COLUMN homeRegionId TEXT NOT NULL DEFAULT 'MODA'")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_accounts ADD COLUMN recoveryCodeHash TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_accounts ADD COLUMN recoveryCodeSalt TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_accounts ADD COLUMN securityQuestion TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_accounts ADD COLUMN securityAnswerHash TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_accounts ADD COLUMN securityAnswerSalt TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): InkDreamsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    InkDreamsDatabase::class.java,
                    "ink_and_dreams_local.db"
                )
                    .addMigrations(
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
