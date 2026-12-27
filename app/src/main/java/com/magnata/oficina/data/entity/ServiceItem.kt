package com.magnata.oficina.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_items",
    indices = [Index("orderId")]
)
data class ServiceItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val descricao: String,
    val valor: Double
)

