package com.zencard.app.data

import androidx.room.*

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val front: String,
    val back: String,
    val tags: String = "",
    val isFavorite: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val isHidden: Boolean = false,
    val hiddenUntil: Long? = null,
    val lastSeenAt: Long? = null,
    val tauSeconds: Double = 86400.0,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getTagList(): List<String> {
        return if (tags.isBlank()) emptyList()
        else tags.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

}
