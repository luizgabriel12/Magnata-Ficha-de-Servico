package com.magnata.oficina.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.magnata.oficina.data.Repository
import com.magnata.oficina.data.entity.Client
import com.magnata.oficina.data.entity.ServiceOrder
import com.magnata.oficina.data.entity.Vehicle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ClientDetailState(
    val client: Client? = null,
    val vehicles: List<Vehicle> = emptyList(),
    val orders: List<ServiceOrder> = emptyList()
)

class ClientDetailViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as com.magnata.oficina.MagnataApp).repository

    private val _state = MutableStateFlow(ClientDetailState())
    val state: StateFlow<ClientDetailState> = _state

    fun load(clientId: Long) {
        viewModelScope.launch {
            val c = repo.getClient(clientId)
            val v = repo.getVehiclesByClient(clientId)
            val o = repo.getOrdersByClient(clientId)
            _state.value = ClientDetailState(c, v, o)
        }
    }
}

