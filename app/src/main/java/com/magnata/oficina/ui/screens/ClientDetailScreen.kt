package com.magnata.oficina.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Share
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.magnata.oficina.MagnataApp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import com.magnata.oficina.R
import androidx.navigation.NavController
import androidx.compose.foundation.clickable
import com.magnata.oficina.util.BrFormatters
import com.magnata.oficina.util.PdfClient
import com.magnata.oficina.util.PdfExporter
import com.magnata.oficina.util.PdfItem
import com.magnata.oficina.util.PdfOrder
import com.magnata.oficina.util.PdfVehicle
import com.magnata.oficina.util.ShareUtil
import com.magnata.oficina.util.Templates
import com.magnata.oficina.vm.ClientDetailViewModel
import java.util.Locale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ClientDetailScreen(navController: NavController, clientId: Long) {
    val vm: ClientDetailViewModel = viewModel()
    val state by vm.state.collectAsState()
    LaunchedEffect(clientId) { vm.load(clientId) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    var showPreview by remember { mutableStateOf(false) }
    var previewText by remember { mutableStateOf("") }
    var previewHtml by remember { mutableStateOf<String?>(null) }
    var previewChannel by remember { mutableStateOf(0) } // 0 WhatsApp, 1 Email
    var pendingOrderId by remember { mutableStateOf<Long?>(null) }
    var confirmDeleteClient by remember { mutableStateOf(false) }
    val scaffoldState = rememberScaffoldState()
    Scaffold(scaffoldState = scaffoldState,
        topBar = {
            TopAppBar(title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.magnata_logo),
                        contentDescription = "Logo Magnata",
                        modifier = Modifier.height(24.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(state.client?.nome ?: "Detalhes")
                }
            }, actions = {
                IconButton(
                    onClick = { navController.navigate("editClient?clientId=${clientId}") },
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = {
                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Editar cliente") }
                        })
                    }
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar cliente")
                }
                IconButton(
                    onClick = { confirmDeleteClient = true },
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = {
                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Excluir cliente") }
                        })
                    }
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = "Excluir cliente")
                }
                IconButton(
                    onClick = {
                    val c = state.client ?: return@IconButton
                    val v = state.vehicles.firstOrNull() ?: return@IconButton
                    val o = state.orders.firstOrNull() ?: return@IconButton
                    val repo = (context.applicationContext as MagnataApp).repository
                    scope.launch {
                        val itemsDb = repo.getItems(o.id)
                        val items = itemsDb.map { PdfItem(it.descricao, it.valor) }
                        val resumo = items.joinToString(", ") { it.descricao }.ifBlank { "-" }
                        val texto = Templates.whatsappCurto(
                            clienteNome = c.nome,
                            veiculoMarca = v.marca,
                            veiculoModelo = v.modelo,
                            placa = v.placa,
                            dataEntrada = o.dataEntrada,
                            horaEntrada = o.horaEntrada,
                            dataSaida = o.dataSaida,
                            horaSaida = o.horaSaida,
                            servicosResumo = resumo,
                            valorTotal = String.format(Locale("pt","BR"), "%.2f", o.valorTotal),
                            garantiaDias = o.tempoGarantiaDias,
                            proximaKm = o.proximaTrocaKm,
                            proximaData = o.proximaTrocaData
                        )
                        previewText = texto
                        previewHtml = null
                        previewChannel = 0
                        pendingOrderId = o.id
                        showPreview = true
                    }
                },
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = {
                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Compartilhar PDF") }
                        })
                    }
                ) { Icon(Icons.Filled.Share, contentDescription = "Exportar/Compartilhar PDF") }
                IconButton(
                    onClick = {
                    val c = state.client ?: return@IconButton
                    val v = state.vehicles.firstOrNull() ?: return@IconButton
                    val o = state.orders.firstOrNull() ?: return@IconButton
                    val repo = (context.applicationContext as MagnataApp).repository
                    scope.launch {
                        val itemsDb = repo.getItems(o.id)
                        val items = itemsDb.map { PdfItem(it.descricao, it.valor) }
                        val subject = Templates.emailAssunto(v.placa, o.dataSaida)
                        val html = Templates.emailCorpoHtml(
                            clienteNome = c.nome,
                            veiculoMarca = v.marca,
                            veiculoModelo = v.modelo,
                            placa = v.placa,
                            dataEntrada = o.dataEntrada,
                            horaEntrada = o.horaEntrada,
                            dataSaida = o.dataSaida,
                            horaSaida = o.horaSaida,
                            valorTotal = String.format(Locale("pt","BR"), "%.2f", o.valorTotal),
                            garantiaDias = o.tempoGarantiaDias,
                            proximaKm = o.proximaTrocaKm,
                            proximaData = o.proximaTrocaData
                        )
                        previewText = html
                        previewHtml = html
                        previewChannel = 1
                        pendingOrderId = o.id
                        showPreview = true
                    }
                },
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures(onLongPress = {
                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Enviar por e-mail") }
                        })
                    }
                ) { Icon(Icons.Filled.Email, contentDescription = "Enviar por e-mail") }
            })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(text = { Text("Nova Ficha") }, onClick = {
                val v = state.vehicles.firstOrNull() ?: return@ExtendedFloatingActionButton
                navController.navigate("editOrder?clientId=${clientId}&vehicleId=${v.id}&orderId=-1")
            })
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) { Text("Dados", modifier = Modifier.padding(16.dp)) }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) { Text("Veículos", modifier = Modifier.padding(16.dp)) }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) { Text("Fichas", modifier = Modifier.padding(16.dp)) }
            }
            Divider()
            when (selectedTab) {
                0 -> LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
                    val c = state.client
                    item { Text("Telefone: ${c?.telefone ?: "-"}") }
                    item { Text("Email: ${c?.email ?: "-"}") }
                    item { Text("End.: ${listOfNotNull(c?.endereco, c?.numero).joinToString(", ")} – ${c?.bairro ?: "-"}") }
                    item { Text("Cidade/UF: ${c?.cidade ?: "-"}/${c?.uf ?: "-"}") }
                    item {
                        Button(onClick = { navController.navigate("editClient?clientId=${clientId}") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Editar dados do cliente")
                        }
                    }
                }
                1 -> LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
                    items(state.vehicles) { v ->
                        ListItem(
                            text = { Text("${v.marca} ${v.modelo}") },
                            secondaryText = { Text("${v.placa} • Km ${v.kmAtual ?: 0}") },
                            trailing = {
                                IconButton(
                                    onClick = { navController.navigate("editVehicle?clientId=${clientId}&vehicleId=${v.id}") },
                                    modifier = Modifier.pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Editar veículo") }
                                        })
                                    }
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Editar veículo")
                                }
                                IconButton(
                                    onClick = {
                                    val repo = (context.applicationContext as MagnataApp).repository
                                    scope.launch {
                                        repo.deleteVehicleDeep(v.id)
                                        vm.load(clientId)
                                    }
                                },
                                    modifier = Modifier.pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Excluir veículo") }
                                        })
                                    }
                                ) { Icon(Icons.Filled.Delete, contentDescription = "Excluir veículo") }
                            },
                            modifier = Modifier
                        )
                        Divider()
                    }
                    item {
                        Button(onClick = { navController.navigate("editVehicle?clientId=${clientId}&vehicleId=-1") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Adicionar veículo")
                        }
                    }
                }
                2 -> LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
                    items(state.orders) { o ->
                        ListItem(
                            text = { Text("OS #${o.id}") },
                            secondaryText = { Text("Total ${BrFormatters.currency(o.valorTotal)} • Entrada ${o.dataEntrada} ${o.horaEntrada}") },
                            trailing = {
                                IconButton(
                                    onClick = {
                                    val c = state.client ?: return@IconButton
                                    val v = state.vehicles.firstOrNull { it.id == o.vehicleId } ?: return@IconButton
                                    val repo = (context.applicationContext as MagnataApp).repository
                                    scope.launch {
                                        val itemsDb = repo.getItems(o.id)
                                        val items = itemsDb.map { PdfItem(it.descricao, it.valor) }
                                        val resumo = items.joinToString(", ") { it.descricao }.ifBlank { "-" }
                                        val texto = Templates.whatsappCurto(
                                            clienteNome = c.nome,
                                            veiculoMarca = v.marca,
                                            veiculoModelo = v.modelo,
                                            placa = v.placa,
                                            dataEntrada = o.dataEntrada,
                                            horaEntrada = o.horaEntrada,
                                            dataSaida = o.dataSaida,
                                            horaSaida = o.horaSaida,
                                            servicosResumo = resumo,
                                            valorTotal = String.format(Locale("pt","BR"), "%.2f", o.valorTotal),
                                            garantiaDias = o.tempoGarantiaDias,
                                            proximaKm = o.proximaTrocaKm,
                                            proximaData = o.proximaTrocaData
                                        )
                                        previewText = texto
                                        previewHtml = null
                                        previewChannel = 0
                                        pendingOrderId = o.id
                                        showPreview = true
                                    }
                                },
                                    modifier = Modifier.pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Compartilhar OS") }
                                        })
                                    }
                                ) { Icon(Icons.Filled.Share, contentDescription = "Exportar/Compartilhar PDF") }
                                IconButton(
                                    onClick = {
                                    val c = state.client ?: return@IconButton
                                    val v = state.vehicles.firstOrNull { it.id == o.vehicleId } ?: return@IconButton
                                    val repo = (context.applicationContext as MagnataApp).repository
                                    scope.launch {
                                        val itemsDb = repo.getItems(o.id)
                                        val items = itemsDb.map { PdfItem(it.descricao, it.valor) }
                                        val subject = Templates.emailAssunto(v.placa, o.dataSaida)
                                        val html = Templates.emailCorpoHtml(
                                            clienteNome = c.nome,
                                            veiculoMarca = v.marca,
                                            veiculoModelo = v.modelo,
                                            placa = v.placa,
                                            dataEntrada = o.dataEntrada,
                                            horaEntrada = o.horaEntrada,
                                            dataSaida = o.dataSaida,
                                            horaSaida = o.horaSaida,
                                            valorTotal = String.format(Locale("pt","BR"), "%.2f", o.valorTotal),
                                            garantiaDias = o.tempoGarantiaDias,
                                            proximaKm = o.proximaTrocaKm,
                                            proximaData = o.proximaTrocaData
                                        )
                                        previewText = html
                                        previewHtml = html
                                        previewChannel = 1
                                        pendingOrderId = o.id
                                        showPreview = true
                                    }
                                },
                                    modifier = Modifier.pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Enviar OS por e-mail") }
                                        })
                                    }
                                ) { Icon(Icons.Filled.Email, contentDescription = "Enviar por e-mail") }
                                IconButton(
                                    onClick = {
                                    val repo = (context.applicationContext as MagnataApp).repository
                                    scope.launch {
                                        repo.deleteOrderDeep(o.id)
                                        vm.load(clientId)
                                    }
                                },
                                    modifier = Modifier.pointerInput(Unit) {
                                        detectTapGestures(onLongPress = {
                                            scope.launch { scaffoldState.snackbarHostState.showSnackbar("Excluir OS") }
                                        })
                                    }
                                ) { Icon(Icons.Filled.Delete, contentDescription = "Excluir OS") }
                            },
                            modifier = Modifier.clickable { navController.navigate("editOrder?clientId=${clientId}&vehicleId=${o.vehicleId}&orderId=${o.id}") }
                        )
                        Divider()
                    }
                }
            }
        }

        if (showPreview) {
            AlertDialog(
                onDismissRequest = { showPreview = false },
                title = { Text("Pré-visualização do envio") },
                text = {
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                        Row { RadioButton(selected = previewChannel == 0, onClick = { previewChannel = 0 }); Text("WhatsApp") }
                        Row { RadioButton(selected = previewChannel == 1, onClick = { previewChannel = 1 }); Text("E-mail") }
                        Divider(Modifier.padding(vertical = 8.dp))
                        Text(previewText)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val c = state.client ?: return@TextButton
                        val v = state.vehicles.firstOrNull() ?: return@TextButton
                        val orderId = pendingOrderId ?: return@TextButton
                        val o = state.orders.firstOrNull { it.id == orderId } ?: return@TextButton
                        val repo = (context.applicationContext as MagnataApp).repository
                        scope.launch {
                            val itemsDb = repo.getItems(o.id)
                            val items = itemsDb.map { PdfItem(it.descricao, it.valor) }
                            val (name, uri) = PdfExporter.export(
                                context,
                                PdfClient(c.nome, c.telefone, c.celular, c.email, c.endereco, c.numero, c.bairro, c.cidade, c.uf),
                                PdfVehicle(v.marca, v.modelo, v.ano, v.kmAtual, v.placa),
                                PdfOrder(o.dataEntrada, o.horaEntrada, o.dataSaida, o.horaSaida, o.tempoGarantiaDias, o.proximaTrocaKm, o.proximaTrocaData, o.valorTotal, items)
                            )
                            uri?.let {
                                if (previewChannel == 0) {
                                    ShareUtil.sharePdf(context, it, subject = "Ficha $name", text = previewText)
                                } else {
                                    val subject = Templates.emailAssunto(v.placa, o.dataSaida)
                                    ShareUtil.sharePdfEmail(context, it, subject = subject, htmlBody = previewHtml ?: previewText)
                                }
                            }
                        }
                        showPreview = false
                    }) { Text("Compartilhar") }
                },
                dismissButton = { TextButton(onClick = { showPreview = false }) { Text("Cancelar") } }
            )
        }

        if (confirmDeleteClient) {
            AlertDialog(
                onDismissRequest = { confirmDeleteClient = false },
                title = { Text("Excluir cliente?") },
                text = { Text("Esta ação removerá o cliente, veículos e fichas associadas. Deseja continuar?") },
                confirmButton = {
                    TextButton(onClick = {
                        val repo = (context.applicationContext as MagnataApp).repository
                        scope.launch {
                            repo.deleteClientDeep(clientId)
                            confirmDeleteClient = false
                            navController.popBackStack()
                        }
                    }) { Text("Excluir") }
                },
                dismissButton = { TextButton(onClick = { confirmDeleteClient = false }) { Text("Cancelar") } }
            )
        }
    }
}

