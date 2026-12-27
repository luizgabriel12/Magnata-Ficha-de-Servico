package com.magnata.oficina.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_orders",
    indices = [Index("clientId"), Index("vehicleId")]
)
data class ServiceOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val vehicleId: Long,
    val dataEntrada: String,
    val horaEntrada: String,
    val dataSaida: String? = null,
    val horaSaida: String? = null,
    val tempoGarantiaDias: Int? = null,
    val valorTotal: Double = 0.0,
    val proximaTrocaKm: Int? = null,
    val proximaTrocaData: String? = null
)

