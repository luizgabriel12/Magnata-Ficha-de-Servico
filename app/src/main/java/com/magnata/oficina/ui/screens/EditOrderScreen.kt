package com.magnata.oficina.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.material.*
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.magnata.oficina.R
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import com.magnata.oficina.util.InputMasks
import com.magnata.oficina.util.BrFormatters
import androidx.lifecycle.viewmodel.compose.viewModel
import com.magnata.oficina.vm.EditOrderVM

data class UiItem(var descricao: String, var valor: String)

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun EditOrderScreen(navController: NavController, clientId: Long, vehicleId: Long, orderId: Long) {
    val vm: EditOrderVM = viewModel()
    LaunchedEffect(clientId, vehicleId, orderId) { vm.load(clientId, vehicleId, orderId) }
    var dataEntrada by remember { mutableStateOf("") }
    var horaEntrada by remember { mutableStateOf("") }
    var dataSaida by remember { mutableStateOf("") }
    var horaSaida by remember { mutableStateOf("") }
    var garantia by remember { mutableStateOf("") }
    var proximaKm by remember { mutableStateOf("") }
    var proximaData by remember { mutableStateOf("") }
    var itens by remember { mutableStateOf(listOf<UiItem>()) }

    val total = remember(itens) { itens.sumOf { InputMasks.parseCurrencyToDouble(it.valor) } }

    val scaffoldState = rememberScaffoldState()
    val sheetState = rememberModalBottomSheetState(ModalBottomSheetValue.Hidden)
    var newDesc by remember { mutableStateOf("") }
    var newVal by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(scaffoldState = scaffoldState, topBar = { TopAppBar(title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = R.drawable.magnata_logo), contentDescription = "Logo", modifier = Modifier.height(24.dp))
            Spacer(Modifier.width(8.dp))
            Text("Ficha de Serviço")
        }
    }) }, floatingActionButton = {
        ExtendedFloatingActionButton(text = { Text("Salvar") }, icon = { Icon(Icons.Filled.Save, contentDescription = "Salvar") }, onClick = {
            vm.dataEntrada = dataEntrada
            vm.horaEntrada = horaEntrada
            vm.dataSaida = dataSaida.ifBlank { null }
            vm.horaSaida = horaSaida.ifBlank { null }
            vm.garantiaDias = garantia.toIntOrNull()
            vm.proximaKm = proximaKm.toIntOrNull()
            vm.proximaData = proximaData.ifBlank { null }
            // Persistir itens
            vm.itens.clear()
            itens.forEach {
                val valor = InputMasks.parseCurrencyToDouble(it.valor)
                vm.addItem(it.descricao, valor)
            }
            vm.save { navController.popBackStack() }
        })
    }) { padding ->
        ModalBottomSheetLayout(sheetState = sheetState, sheetContent = {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Novo serviço", style = MaterialTheme.typography.h6)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(newDesc, { newDesc = it }, Modifier.fillMaxWidth(), label = { Text("Descrição") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(newVal, { newVal = InputMasks.formatCurrencyInput(it) }, Modifier.fillMaxWidth(), label = { Text("Valor (R$)") })
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { scope.launch { sheetState.hide() } }) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = {
                        if (newDesc.isNotBlank()) {
                            itens = itens + UiItem(newDesc, newVal.ifBlank { "R$ 0,00" })
                            newDesc = ""; newVal = ""
                            scope.launch { sheetState.hide() }
                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Item adicionado") }
                        }
                    }) { Text("Adicionar") }
                }
            }
        }) {
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(dataEntrada, {
                    dataEntrada = InputMasks.formatDateInput(it)
                }, Modifier.weight(1f), label = { Text("Data entrada") }, isError = dataEntrada.isNotBlank() && !BrFormatters.isValidDate(dataEntrada))
                OutlinedTextField(horaEntrada, {
                    horaEntrada = InputMasks.formatTimeInput(it)
                }, Modifier.weight(1f), label = { Text("Hora entrada") }, isError = horaEntrada.isNotBlank() && !BrFormatters.isValidTime(horaEntrada))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(dataSaida, {
                    dataSaida = InputMasks.formatDateInput(it)
                }, Modifier.weight(1f), label = { Text("Data saída") }, isError = dataSaida.isNotBlank() && !BrFormatters.isValidDate(dataSaida))
                OutlinedTextField(horaSaida, {
                    horaSaida = InputMasks.formatTimeInput(it)
                }, Modifier.weight(1f), label = { Text("Hora saída") }, isError = horaSaida.isNotBlank() && !BrFormatters.isValidTime(horaSaida))
            }
            OutlinedTextField(garantia, { garantia = it }, Modifier.fillMaxWidth(), label = { Text("Garantia (dias)") })
            Divider(Modifier.padding(vertical = 8.dp))
            Text("Serviços", style = MaterialTheme.typography.subtitle1)
            LazyColumn(Modifier.weight(1f)) {
                items(itens, key = { it.hashCode() }) { item ->
                    val dismissState = rememberDismissState(confirmStateChange = { state ->
                        if (state == DismissValue.DismissedToEnd || state == DismissValue.DismissedToStart) {
                            itens = itens - item
                            true
                        } else false
                    })
                    SwipeToDismiss(state = dismissState, background = {}, directions = setOf(DismissDirection.StartToEnd, DismissDirection.EndToStart)) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(item.descricao, { item.descricao = it }, Modifier.weight(3f), label = { Text("Descrição") })
                            Spacer(Modifier.width(8.dp))
                            OutlinedTextField(item.valor, { value ->
                                item.valor = InputMasks.formatCurrencyInput(value)
                            }, Modifier.weight(2f), label = { Text("Valor (R$)") })
                        }
                    }
                }
            }
            Button(onClick = {
                newDesc = ""; newVal = ""
                scope.launch { sheetState.show() }
            }, modifier = Modifier.fillMaxWidth()) { Text("Adicionar item") }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedTextField(proximaKm, { proximaKm = it }, Modifier.weight(1f), label = { Text("Próxima troca (Km)") })
                Spacer(Modifier.width(8.dp))
                OutlinedTextField(proximaData, { proximaData = it }, Modifier.weight(1f), label = { Text("Próxima troca (Data)") })
            }
            Surface(Modifier.fillMaxWidth().padding(top = 12.dp).background(Color(0xFFF5F5F5))) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", style = MaterialTheme.typography.h6)
                    Text("R$ ${"%.2f".format(total)}", style = MaterialTheme.typography.h6)
                }
            }
        }
        }
    }
}

