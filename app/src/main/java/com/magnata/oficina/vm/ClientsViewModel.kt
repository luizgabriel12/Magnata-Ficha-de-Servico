package com.magnata.oficina.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.magnata.oficina.data.Repository
import com.magnata.oficina.data.entity.Client
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ClientsViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as com.magnata.oficina.MagnataApp).repository

    private val _clients = MutableStateFlow<List<Client>>(emptyList())
    val clients: StateFlow<List<Client>> = _clients
    private var lastQuery: String = ""
    private var page: Int = 0
    private val pageSize = 20

    fun search(query: String) {
        viewModelScope.launch {
            if (query != lastQuery) {
                lastQuery = query
                page = 0
                _clients.value = emptyList()
            }
            if (query.isBlank()) {
                _clients.value = emptyList()
            } else {
                val all = repo.searchClients(query)
                val next = all.drop(page * pageSize).take(pageSize)
                _clients.value = _clients.value + next
            }
        }
    }

    fun loadMore() {
        if (lastQuery.isBlank()) return
        page += 1
        search(lastQuery)
    }
}

