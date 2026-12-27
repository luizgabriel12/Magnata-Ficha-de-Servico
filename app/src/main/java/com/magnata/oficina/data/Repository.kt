package com.magnata.oficina.data

import android.content.Context
import com.magnata.oficina.data.entity.*

class Repository(context: Context) {
    private val db = AppDatabase.get(context)
    private val clientDao = db.clientDao()
    private val vehicleDao = db.vehicleDao()
    private val orderDao = db.orderDao()
    private val itemDao = db.itemDao()

    // Clients
    suspend fun upsertClient(client: Client): Long = clientDao.insert(client)
    suspend fun getClient(id: Long) = clientDao.getById(id)
    suspend fun searchClients(query: String) = clientDao.searchClientsByNamePhonePlate(query)
    suspend fun deleteClientDeep(clientId: Long) {
        val vehicles = vehicleDao.getByClient(clientId)
        vehicles.forEach { deleteVehicleDeep(it.id) }
        val orders = orderDao.getByClient(clientId)
        orders.forEach { deleteOrderDeep(it.id) }
        clientDao.getById(clientId)?.let { clientDao.delete(it) }
    }

    // Vehicles
    suspend fun upsertVehicle(vehicle: Vehicle): Long = vehicleDao.insert(vehicle)
    suspend fun getVehiclesByClient(clientId: Long) = vehicleDao.getByClient(clientId)
    suspend fun getVehicleById(vehicleId: Long) = vehicleDao.getById(vehicleId)
    suspend fun deleteVehicleDeep(vehicleId: Long) {
        val orders = orderDao.getByVehicle(vehicleId)
        orders.forEach { deleteOrderDeep(it.id) }
        vehicleDao.getById(vehicleId)?.let { vehicleDao.delete(it) }
    }

    // Orders
    suspend fun upsertOrder(order: ServiceOrder): Long = orderDao.insert(order)
    suspend fun getOrdersByClient(clientId: Long) = orderDao.getByClient(clientId)
    suspend fun getOrdersByVehicle(vehicleId: Long) = orderDao.getByVehicle(vehicleId)
    suspend fun getOrderById(orderId: Long) = orderDao.getById(orderId)
    suspend fun deleteOrderDeep(orderId: Long) {
        val items = itemDao.getByOrder(orderId)
        items.forEach { itemDao.delete(it) }
        orderDao.getById(orderId)?.let { orderDao.delete(it) }
    }

    // Items and total
    suspend fun addItem(item: ServiceItem): Long {
        val id = itemDao.insert(item)
        recalcTotal(item.orderId)
        return id
    }

    suspend fun updateItem(item: ServiceItem) {
        itemDao.update(item)
        recalcTotal(item.orderId)
    }

    suspend fun deleteItem(item: ServiceItem) {
        itemDao.delete(item)
        recalcTotal(item.orderId)
    }

    suspend fun getItems(orderId: Long) = itemDao.getByOrder(orderId)

    private suspend fun recalcTotal(orderId: Long) {
        val total = itemDao.sumByOrder(orderId)
        val order = orderDao.getById(orderId)
        if (order != null && order.valorTotal != total) {
            orderDao.update(order.copy(valorTotal = total))
        }
    }
}

