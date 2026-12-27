package com.magnata.oficina.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.magnata.oficina.util.BrFormatters
import androidx.lifecycle.viewmodel.compose.viewModel
import com.magnata.oficina.vm.EditVehicleVM
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.magnata.oficina.R

@Composable
fun EditVehicleScreen(navController: NavController, clientId: Long, vehicleId: Long) {
    val vm: EditVehicleVM = viewModel()
    LaunchedEffect(clientId, vehicleId) { vm.load(clientId, vehicleId) }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var ano by remember { mutableStateOf("") }
    var km by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }
    Scaffold(topBar = { TopAppBar(title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = R.drawable.magnata_logo), contentDescription = "Logo", modifier = Modifier.height(24.dp))
            Spacer(Modifier.width(8.dp))
            Text("Veículo")
        }
    }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(text = { Text("Salvar") }, icon = { Icon(Icons.Filled.Save, contentDescription = "Salvar") }, onClick = {
                vm.marca = marca
                vm.modelo = modelo
                vm.ano = ano.toIntOrNull()
                vm.km = km.replace(".", "").toIntOrNull()
                vm.placa = placa
                vm.save { navController.popBackStack() }
            })
        }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(marca, { marca = it }, Modifier.fillMaxWidth(), label = { Text("Marca") })
            OutlinedTextField(modelo, { modelo = it }, Modifier.fillMaxWidth(), label = { Text("Modelo") })
            OutlinedTextField(ano, { ano = it }, Modifier.fillMaxWidth(), label = { Text("Ano") })
            OutlinedTextField(km, { km = it }, Modifier.fillMaxWidth(), label = { Text("Km atual") })
            OutlinedTextField(placa, {
                val up = it.uppercase()
                placa = up
            }, Modifier.fillMaxWidth(), label = { Text("Placa") }, isError = placa.isNotBlank() && !BrFormatters.isValidMercosulPlate(placa))
        }
    }
}

