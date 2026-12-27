package com.magnata.oficina.data.dao

import androidx.room.*
import com.magnata.oficina.data.entity.ServiceItem

@Dao
interface ServiceItemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ServiceItem): Long

    @Update
    suspend fun update(item: ServiceItem)

    @Delete
    suspend fun delete(item: ServiceItem)

    @Query("SELECT * FROM service_items WHERE orderId = :orderId ORDER BY id ASC")
    suspend fun getByOrder(orderId: Long): List<ServiceItem>

    @Query("SELECT COALESCE(SUM(valor), 0) FROM service_items WHERE orderId = :orderId")
    suspend fun sumByOrder(orderId: Long): Double
}

