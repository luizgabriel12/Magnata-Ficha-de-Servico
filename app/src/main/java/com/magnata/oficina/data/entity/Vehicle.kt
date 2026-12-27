package com.magnata.oficina.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicles",
    indices = [Index(value = ["placa"], unique = false), Index(value = ["clientId"])]
)
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val marca: String,
    val modelo: String,
    val ano: Int?,
    val kmAtual: Int?,
    val placa: String
)

