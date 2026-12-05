package com.example.data.repository

import com.example.data.local.FavoriteDao
import com.example.data.local.FavoriteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

object FavoriteItemTypes {
    const val TOOL = "tool"
    const val FORMULA = "formula"
    const val COMPONENT = "component"
    const val MODULE = "module"

    val ALL = setOf(TOOL, FORMULA, COMPONENT, MODULE)
}

class FavoriteRepository(private val dao: FavoriteDao) {
    val allFavorites: Flow<List<FavoriteEntity>> = dao.observeAll()
    val favoriteCount: Flow<Int> = dao.observeCount()

    fun observeIsFavorite(itemType: String, itemId: String): Flow<Boolean> {
        return dao.observeIsFavorite(itemType, itemId)
    }

    suspend fun toggleFavorite(itemType: String, itemId: String) = withContext(Dispatchers.IO) {
        val existing = dao.findByTypeAndId(itemType, itemId)
        if (existing != null) {
            dao.deleteByTypeAndId(itemType, itemId)
        } else {
            dao.insert(
                FavoriteEntity(
                    itemType = itemType,
                    itemId = itemId,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFavorite(itemType: String, itemId: String) = withContext(Dispatchers.IO) {
        dao.deleteByTypeAndId(itemType, itemId)
    }
}
