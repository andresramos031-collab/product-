package com.cardcheck.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductCardDao {

    @Query("SELECT * FROM product_cards ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ProductCard>>

    @Query("SELECT * FROM product_cards WHERE id = :id")
    suspend fun getById(id: Long): ProductCard?

    @Insert
    suspend fun insert(card: ProductCard): Long

    @Delete
    suspend fun delete(card: ProductCard)
}
