package com.zencard.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.math.exp
import kotlin.random.Random

class CardRepository(private val cardDao: CardDao) {

    // ========== Forgetting Curve Algorithm ==========

    /**
     * Exponential decay probability model.
     * P = 1 - e^(-t/τ)
     * 
     * - t: elapsed time since last seen (seconds)
     * - τ (tau): decay constant (seconds), initial = 86400 (1 day)
     * - "Again" → τ *= 0.5 (faster re-appearance)
     * - Normal view → τ *= 1.5 (slower re-appearance)
     * - Never seen → P = 1.0 (highest priority)
     */
    private fun calculateProbability(card: CardEntity): Double {
        val lastSeen = card.lastSeenAt ?: return 1.0 // Never seen = max priority
        val elapsedSeconds = (System.currentTimeMillis() - lastSeen) / 1000.0
        return 1.0 - exp(-elapsedSeconds / card.tauSeconds)
    }

    /**
     * Select next card using weighted random based on forgetting probability.
     * Cards with higher P values are more likely to be selected.
     */
    suspend fun getNextCard(tagFilter: String? = null): CardEntity? {
        // First, unhide expired cards
        cardDao.unhideExpiredCards()
        // Clean up expired trash
        cleanupExpiredTrash()

        val now = System.currentTimeMillis()
        val cards = if (tagFilter != null) {
            cardDao.getActiveCardsByTag(tagFilter, now).first()
        } else {
            cardDao.getActiveCards(now).first()
        }

        if (cards.isEmpty()) return null

        // Calculate probability for each card
        val weighted = cards.map { card ->
            card to calculateProbability(card)
        }

        // Weighted random selection
        val totalWeight = weighted.sumOf { it.second }
        if (totalWeight <= 0) return cards.random()

        var rand = Random.nextDouble() * totalWeight
        for ((card, weight) in weighted) {
            rand -= weight
            if (rand <= 0) return card
        }

        return weighted.last().first
    }

    // ========== Card Actions ==========

    suspend fun flipCard(cardId: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        cardDao.updateCard(
            card.copy(
                lastSeenAt = System.currentTimeMillis(),
                tauSeconds = card.tauSeconds * 1.5 // Slower re-appearance after normal view
            )
        )
    }

    suspend fun againCard(cardId: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        cardDao.updateCard(
            card.copy(
                lastSeenAt = System.currentTimeMillis(),
                tauSeconds = (card.tauSeconds * 0.5).coerceAtLeast(300.0) // Min 5 minutes
            )
        )
    }

    suspend fun swipeLeft(cardId: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        cardDao.updateCard(
            card.copy(
                isDeleted = true,
                deletedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun swipeRight(cardId: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        val sevenDaysMs = 7L * 24 * 60 * 60 * 1000
        cardDao.updateCard(
            card.copy(
                isHidden = true,
                hiddenUntil = System.currentTimeMillis() + sevenDaysMs
            )
        )
    }

    suspend fun toggleFavorite(cardId: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        cardDao.updateCard(card.copy(isFavorite = !card.isFavorite))
    }

    suspend fun restoreCard(cardId: Long) {
        val card = cardDao.getCardById(cardId) ?: return
        cardDao.updateCard(
            card.copy(
                isDeleted = false,
                deletedAt = null
            )
        )
    }

    // ========== CRUD ==========

    suspend fun insertCard(card: CardEntity): Long = cardDao.insertCard(card)

    suspend fun updateCard(card: CardEntity) = cardDao.updateCard(card)

    suspend fun permanentlyDeleteCard(cardId: Long) = cardDao.permanentlyDeleteCard(cardId)

    suspend fun importCsv(content: String): CsvParseResult {
        val result = CsvParser.parse(content)
        if (result.success.isNotEmpty()) {
            cardDao.insertCards(result.success)
        }
        return result
    }

    // ========== Queries ==========

    fun getActiveCards(tagFilter: String? = null): Flow<List<CardEntity>> {
        return if (tagFilter != null) {
            cardDao.getActiveCardsByTag(tagFilter)
        } else {
            cardDao.getActiveCards()
        }
    }

    fun getFavoriteCards(tagFilter: String? = null): Flow<List<CardEntity>> {
        return if (tagFilter != null) {
            cardDao.getFavoriteCardsByTag(tagFilter)
        } else {
            cardDao.getFavoriteCards()
        }
    }

    fun getDeletedCards(): Flow<List<CardEntity>> = cardDao.getDeletedCards()

    fun getAllCards(tagFilter: String? = null): Flow<List<CardEntity>> {
        return if (tagFilter != null) {
            cardDao.getAllCardsByTag(tagFilter)
        } else {
            cardDao.getAllCards()
        }
    }

    fun searchCards(query: String): Flow<List<CardEntity>> = cardDao.searchCards(query)

    fun getTotalCardCount(): Flow<Int> = cardDao.getTotalCardCount()
    fun getFavoriteCardCount(): Flow<Int> = cardDao.getFavoriteCardCount()
    fun getDeletedCardCount(): Flow<Int> = cardDao.getDeletedCardCount()

    fun getAllTags(): Flow<List<String>> {
        return cardDao.getAllTagStrings().map { list ->
            list.flatMap { it.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sorted()
        }
    }

    suspend fun getCardById(id: Long): CardEntity? = cardDao.getCardById(id)

    suspend fun emptyTrash() {
        val deleted = cardDao.getDeletedCards().first()
        deleted.forEach { cardDao.permanentlyDeleteCard(it.id) }
    }

    private suspend fun cleanupExpiredTrash() {
        val sevenDaysMs = 7L * 24 * 60 * 60 * 1000
        val cutoff = System.currentTimeMillis() - sevenDaysMs
        cardDao.permanentlyDeleteExpired(cutoff)
    }
}
