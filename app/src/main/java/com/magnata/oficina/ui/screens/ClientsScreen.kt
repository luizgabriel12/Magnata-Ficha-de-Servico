package com.magnata.oficina.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.magnata.oficina.vm.ClientsViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.magnata.oficina.R

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ClientsScreen(navController: NavController) {
    var query by remember { mutableStateOf(TextFieldValue("")) }
    val tabs = listOf("Nome", "Telefone", "Placa")
    var selectedTab by remember { mutableStateOf(0) }
    val vm: ClientsViewModel = viewModel()
    val results by vm.clients.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.magnata_logo),
                        contentDescription = "Logo Magnata",
                        modifier = Modifier.height(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Clientes")
                }
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("editClient?clientId=-1") }) {
                Icon(Icons.Filled.Add, contentDescription = "Novo atendimento")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index }) {
                        Text(title, modifier = Modifier.padding(16.dp))
                    }
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    vm.search(it.text)
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Buscar por ${tabs[selectedTab]}") }
            )
            Divider()
            LazyColumn(Modifier.fillMaxSize()) {
                items(results) { c ->
                    ListItem(
                        modifier = Modifier.clickable { navController.navigate("clientDetail/${c.id}") },
                        text = { Text(c.nome) },
                        secondaryText = { Text(c.telefone) }
                    )
                    Divider()
                }
                item {
                    if (results.isNotEmpty()) {
                        Button(onClick = { vm.loadMore() }, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text("Carregar mais")
                        }
                    }
                }
            }
        }
    }
}

