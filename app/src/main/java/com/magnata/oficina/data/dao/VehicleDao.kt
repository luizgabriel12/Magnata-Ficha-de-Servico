package com.magnata.oficina.data.dao

import androidx.room.*
import com.magnata.oficina.data.entity.Vehicle

@Dao
interface VehicleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehicle: Vehicle): Long

    @Update
    suspend fun update(vehicle: Vehicle)

    @Delete
    suspend fun delete(vehicle: Vehicle)

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getById(id: Long): Vehicle?

    @Query("SELECT * FROM vehicles WHERE clientId = :clientId ORDER BY id DESC")
    suspend fun getByClient(clientId: Long): List<Vehicle>
}

