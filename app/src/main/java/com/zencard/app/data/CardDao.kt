package com.zencard.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {

    // Active cards: not deleted, and not currently hidden
    @Query("""
        SELECT * FROM cards 
        WHERE isDeleted = 0 
        AND (isHidden = 0 OR hiddenUntil < :now)
        ORDER BY createdAt DESC
    """)
    fun getActiveCards(now: Long = System.currentTimeMillis()): Flow<List<CardEntity>>

    @Query("""
        SELECT * FROM cards 
        WHERE isDeleted = 0 
        AND (isHidden = 0 OR hiddenUntil < :now)
        AND tags LIKE '%' || :tag || '%'
        ORDER BY createdAt DESC
    """)
    fun getActiveCardsByTag(tag: String, now: Long = System.currentTimeMillis()): Flow<List<CardEntity>>

    // Favorite cards
    @Query("SELECT * FROM cards WHERE isFavorite = 1 AND isDeleted = 0 ORDER BY createdAt DESC")
    fun getFavoriteCards(): Flow<List<CardEntity>>

    @Query("""
        SELECT * FROM cards 
        WHERE isFavorite = 1 AND isDeleted = 0 
        AND tags LIKE '%' || :tag || '%'
        ORDER BY createdAt DESC
    """)
    fun getFavoriteCardsByTag(tag: String): Flow<List<CardEntity>>

    // Deleted cards (trash)
    @Query("SELECT * FROM cards WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedCards(): Flow<List<CardEntity>>

    // All cards (non-deleted)
    @Query("SELECT * FROM cards WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getAllCards(): Flow<List<CardEntity>>

    @Query("""
        SELECT * FROM cards 
        WHERE isDeleted = 0 
        AND tags LIKE '%' || :tag || '%'
        ORDER BY createdAt DESC
    """)
    fun getAllCardsByTag(tag: String): Flow<List<CardEntity>>

    // Search
    @Query("""
        SELECT * FROM cards 
        WHERE isDeleted = 0 
        AND (front LIKE '%' || :query || '%' OR back LIKE '%' || :query || '%')
        ORDER BY createdAt DESC
    """)
    fun searchCards(query: String): Flow<List<CardEntity>>

    // Single card
    @Query("SELECT * FROM cards WHERE id = :id")
    suspend fun getCardById(id: Long): CardEntity?

    // Count
    @Query("SELECT COUNT(*) FROM cards WHERE isDeleted = 0")
    fun getTotalCardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cards WHERE isFavorite = 1 AND isDeleted = 0")
    fun getFavoriteCardCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cards WHERE isDeleted = 1")
    fun getDeletedCardCount(): Flow<Int>

    // Get all unique tags
    @Query("SELECT DISTINCT tags FROM cards WHERE isDeleted = 0 AND tags != ''")
    fun getAllTagStrings(): Flow<List<String>>

    // CRUD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Update
    suspend fun updateCard(card: CardEntity)

    @Query("DELETE FROM cards WHERE id = :id")
    suspend fun permanentlyDeleteCard(id: Long)

    // Cleanup expired trash (older than cutoff)
    @Query("DELETE FROM cards WHERE isDeleted = 1 AND deletedAt < :cutoff")
    suspend fun permanentlyDeleteExpired(cutoff: Long)

    // Unhide expired hidden cards
    @Query("UPDATE cards SET isHidden = 0, hiddenUntil = NULL WHERE isHidden = 1 AND hiddenUntil < :now")
    suspend fun unhideExpiredCards(now: Long = System.currentTimeMillis())
}
