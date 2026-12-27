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
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewmodel.compose.viewModel
import com.magnata.oficina.vm.EditClientVM
import com.magnata.oficina.util.InputMasks
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.magnata.oficina.R
import androidx.navigation.NavController
// removed stale imports

@Composable
fun EditClientScreen(navController: NavController, clientId: Long) {
    val vm: EditClientVM = viewModel()
    var nome by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    LaunchedEffect(clientId) { vm.load(clientId) }
    Scaffold(topBar = { TopAppBar(title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = R.drawable.magnata_logo), contentDescription = "Logo", modifier = Modifier.height(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(if (clientId > 0) "Editar Cliente" else "Novo Cliente")
        }
    }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(text = { Text("Salvar") }, icon = { Icon(Icons.Filled.Save, contentDescription = "Salvar") }, onClick = {
                vm.nome = nome
                vm.telefone = telefone
                vm.email = email.ifBlank { null }
                vm.save(onDone = { newId ->
                    navController.popBackStack()
                    navController.navigate("clientDetail/${newId}")
                })
            })
        }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(nome, { nome = it }, Modifier.fillMaxWidth(), label = { Text("Nome") })
            OutlinedTextField(telefone, {
                telefone = InputMasks.formatPhoneInput(it)
            }, Modifier.fillMaxWidth(), label = { Text("Telefone") }, isError = telefone.isNotBlank() && !InputMasks.isValidPhone(telefone))
            OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") })
        }
    }
}

