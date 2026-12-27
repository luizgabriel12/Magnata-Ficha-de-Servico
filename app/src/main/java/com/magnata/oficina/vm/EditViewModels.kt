package com.magnata.oficina.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.magnata.oficina.data.Repository
import com.magnata.oficina.data.entity.Client
import com.magnata.oficina.data.entity.ServiceItem
import com.magnata.oficina.data.entity.ServiceOrder
import com.magnata.oficina.data.entity.Vehicle
import kotlinx.coroutines.launch

class EditClientVM(app: Application) : AndroidViewModel(app) {
    private val repo = (app as com.magnata.oficina.MagnataApp).repository
    var id: Long? = null
    var nome: String = ""
    var telefone: String = ""
    var email: String? = null

    fun load(id: Long) { this.id = if (id > 0) id else null }
    fun save(onDone: (Long) -> Unit) = viewModelScope.launch {
        val newId = repo.upsertClient(Client(id ?: 0, nome, telefone, null, email, null, null, null, null, null))
        onDone(newId)
    }
}

class EditVehicleVM(app: Application) : AndroidViewModel(app) {
    private val repo = (app as com.magnata.oficina.MagnataApp).repository
    var id: Long? = null
    var clientId: Long = -1
    var marca: String = ""
    var modelo: String = ""
    var ano: Int? = null
    var km: Int? = null
    var placa: String = ""

    fun load(clientId: Long, vehicleId: Long) {
        this.clientId = clientId
        this.id = if (vehicleId > 0) vehicleId else null
    }
    fun save(onDone: (Long) -> Unit) = viewModelScope.launch {
        val newId = repo.upsertVehicle(
            Vehicle(id ?: 0, clientId, marca, modelo, ano, km, placa.uppercase())
        )
        onDone(newId)
    }
}

class EditOrderVM(app: Application) : AndroidViewModel(app) {
    private val repo = (app as com.magnata.oficina.MagnataApp).repository
    var id: Long? = null
    var clientId: Long = -1
    var vehicleId: Long = -1
    var dataEntrada: String = ""
    var horaEntrada: String = ""
    var dataSaida: String? = null
    var horaSaida: String? = null
    var garantiaDias: Int? = null
    var proximaKm: Int? = null
    var proximaData: String? = null

    var itens: MutableList<ServiceItem> = mutableListOf()

    fun load(clientId: Long, vehicleId: Long, orderId: Long) {
        this.clientId = clientId
        this.vehicleId = vehicleId
        this.id = if (orderId > 0) orderId else null
    }

    fun addItem(descricao: String, valor: Double) { itens.add(ServiceItem(0, id ?: 0, descricao, valor)) }
    fun removeItem(index: Int) { if (index in itens.indices) itens.removeAt(index) }

    fun save(onDone: (Long) -> Unit) = viewModelScope.launch {
        val orderId = repo.upsertOrder(
            ServiceOrder(
                id = id ?: 0,
                clientId = clientId,
                vehicleId = vehicleId,
                dataEntrada = dataEntrada,
                horaEntrada = horaEntrada,
                dataSaida = dataSaida,
                horaSaida = horaSaida,
                tempoGarantiaDias = garantiaDias,
                valorTotal = 0.0,
                proximaTrocaKm = proximaKm,
                proximaTrocaData = proximaData
            )
        )
        // Persistir itens
        itens.forEach { repo.addItem(it.copy(orderId = orderId)) }
        onDone(orderId)
    }
}

