package com.magnata.oficina.data.dao

import androidx.room.*
import com.magnata.oficina.data.entity.ServiceOrder

@Dao
interface ServiceOrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: ServiceOrder): Long

    @Update
    suspend fun update(order: ServiceOrder)

    @Delete
    suspend fun delete(order: ServiceOrder)

    @Query("SELECT * FROM service_orders WHERE id = :id")
    suspend fun getById(id: Long): ServiceOrder?

    @Query("SELECT * FROM service_orders WHERE clientId = :clientId ORDER BY id DESC")
    suspend fun getByClient(clientId: Long): List<ServiceOrder>

    @Query("SELECT * FROM service_orders WHERE vehicleId = :vehicleId ORDER BY id DESC")
    suspend fun getByVehicle(vehicleId: Long): List<ServiceOrder>
}

