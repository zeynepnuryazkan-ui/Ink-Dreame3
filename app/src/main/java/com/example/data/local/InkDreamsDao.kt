package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface InkDreamsDao {
    // --- Local Accounts & Session ---
    @Query("SELECT activeUserId FROM active_session WHERE id = 1 LIMIT 1")
    fun observeActiveUserId(): Flow<String?>

    @Query("SELECT activeUserId FROM active_session WHERE id = 1 LIMIT 1")
    suspend fun getActiveUserId(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setActiveSession(session: ActiveSessionEntity)

    @Query("SELECT * FROM local_accounts ORDER BY createdAtMs DESC")
    fun observeAccounts(): Flow<List<LocalAccountEntity>>

    @Query("SELECT * FROM local_accounts WHERE username = :username LIMIT 1")
    suspend fun getAccountByUsername(username: String): LocalAccountEntity?

    @Query("SELECT * FROM local_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getAccountById(userId: String): LocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: LocalAccountEntity)

    @Query("DELETE FROM local_accounts WHERE userId = :userId")
    suspend fun deleteAccount(userId: String)

    // --- Profiles ---
    @Query("SELECT * FROM player_profiles")
    fun observeAllProfiles(): Flow<List<PlayerProfileEntity>>

    @Query("SELECT * FROM player_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfile(userId: String): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    // --- Manuscripts ---
    @Query("SELECT * FROM manuscripts WHERE userId = :userId ORDER BY updatedAtMs DESC")
    fun observeManuscripts(userId: String): Flow<List<ManuscriptEntity>>

    @Query("SELECT * FROM manuscripts WHERE userId = :userId ORDER BY updatedAtMs DESC")
    suspend fun getManuscripts(userId: String): List<ManuscriptEntity>

    @Query("SELECT * FROM manuscripts WHERE id = :id LIMIT 1")
    suspend fun getManuscript(id: String): ManuscriptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManuscript(manuscript: ManuscriptEntity)

    // --- Presence ---
    @Query("SELECT * FROM player_presences WHERE onlineActive = 1")
    fun observeOnlinePresences(): Flow<List<PlayerPresenceEntity>>

    @Query("SELECT COUNT(*) FROM player_presences")
    suspend fun countPresences(): Int

    @Query("SELECT * FROM player_presences WHERE userId = :userId LIMIT 1")
    suspend fun getPresence(userId: String): PlayerPresenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPresence(presence: PlayerPresenceEntity)

    // --- Chat ---
    @Query("SELECT * FROM chat_messages WHERE channelId = :channelId ORDER BY createdAtMs ASC")
    fun observeChatMessages(channelId: String = "moda_square"): Flow<List<ChatMessageEntity>>

    @Query("SELECT COUNT(*) FROM chat_messages")
    suspend fun countChatMessages(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessageEntity)

    // --- Social Events ---
    @Query("SELECT * FROM social_events WHERE fromUid = :userId OR toUid = :userId ORDER BY updatedAtMs DESC")
    fun observeSocialEvents(userId: String): Flow<List<SocialEventEntity>>

    @Query("SELECT * FROM social_events WHERE id = :eventId LIMIT 1")
    suspend fun getSocialEvent(eventId: String): SocialEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSocialEvent(event: SocialEventEntity)

    // --- Showcase Books ---
    @Query("SELECT * FROM showcase_books WHERE listedActive = 1 ORDER BY copiesSold DESC")
    fun observeShowcaseBooks(): Flow<List<ShowcaseBookEntity>>

    @Query("SELECT COUNT(*) FROM showcase_books")
    suspend fun countShowcaseBooks(): Int

    @Query("SELECT * FROM showcase_books WHERE id = :bookId LIMIT 1")
    suspend fun getShowcaseBook(bookId: String): ShowcaseBookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShowcaseBook(book: ShowcaseBookEntity)

    // --- Home Furniture (Sims 4 Build/Buy) ---
    @Query("SELECT * FROM home_furniture WHERE userId = :userId ORDER BY createdAtMs ASC")
    fun observeHomeFurniture(userId: String): Flow<List<HomeFurnitureEntity>>

    @Query("SELECT * FROM home_furniture WHERE userId = :userId ORDER BY createdAtMs ASC")
    suspend fun getHomeFurniture(userId: String): List<HomeFurnitureEntity>

    @Query("SELECT COUNT(*) FROM home_furniture WHERE userId = :userId")
    suspend fun countHomeFurniture(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHomeFurniture(item: HomeFurnitureEntity)

    @Query("DELETE FROM home_furniture WHERE id = :itemId")
    suspend fun deleteHomeFurniture(itemId: String)

    @Query("DELETE FROM home_furniture WHERE userId = :userId")
    suspend fun deleteAllHomeFurniture(userId: String)

    // --- Home Walls / Doors / Windows ---
    @Query("SELECT * FROM home_walls WHERE userId = :userId")
    fun observeHomeWalls(userId: String): Flow<List<HomeWallEntity>>

    @Query("SELECT * FROM home_walls WHERE userId = :userId")
    suspend fun getHomeWalls(userId: String): List<HomeWallEntity>

    @Query("SELECT COUNT(*) FROM home_walls WHERE userId = :userId")
    suspend fun countHomeWalls(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHomeWall(wall: HomeWallEntity)

    @Query("DELETE FROM home_walls WHERE id = :wallId")
    suspend fun deleteHomeWall(wallId: String)

    @Query("DELETE FROM home_walls WHERE userId = :userId")
    suspend fun deleteAllHomeWalls(userId: String)

    // --- Sim Relationships & Autonomous Family / Town NPCs ---
    @Query("SELECT * FROM sim_relationships WHERE userId = :userId ORDER BY isChild DESC, romance DESC, friendship DESC")
    fun observeSimRelationships(userId: String): Flow<List<SimRelationshipEntity>>

    @Query("SELECT COUNT(*) FROM sim_relationships WHERE userId = :userId")
    suspend fun countSimRelationships(userId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSimRelationship(rel: SimRelationshipEntity)

    // --- Sim Inventory ---
    @Query("SELECT * FROM inventory_items WHERE userId = :userId ORDER BY createdAtMs DESC")
    fun observeInventory(userId: String): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items WHERE userId = :userId ORDER BY createdAtMs DESC")
    suspend fun getInventory(userId: String): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE userId = :userId AND refKey = :refKey LIMIT 1")
    suspend fun getInventoryByRef(userId: String, refKey: String): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE id = :itemId")
    suspend fun deleteInventoryItem(itemId: String)

    // --- Saved Characters (Multi-Character CAS Slots) ---
    @Query("SELECT * FROM saved_characters WHERE userId = :userId ORDER BY isActive DESC, updatedAtMs DESC")
    fun observeSavedCharacters(userId: String): Flow<List<SavedCharacterEntity>>

    @Query("SELECT * FROM saved_characters WHERE userId = :userId ORDER BY isActive DESC, updatedAtMs DESC")
    suspend fun getSavedCharacters(userId: String): List<SavedCharacterEntity>

    @Query("SELECT * FROM saved_characters WHERE id = :id LIMIT 1")
    suspend fun getSavedCharacter(id: String): SavedCharacterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedCharacter(character: SavedCharacterEntity)

    @Query("DELETE FROM saved_characters WHERE id = :id")
    suspend fun deleteSavedCharacter(id: String)

    @Query("UPDATE saved_characters SET isActive = 0 WHERE userId = :userId")
    suspend fun clearActiveCharacterFlag(userId: String)
}
