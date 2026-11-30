package com.example.lab10.view

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lab10.data.PacienteApiService
import com.example.lab10.data.PacienteModel

// Vuelve a la lista sin apilar pantallas repetidas
fun irAPacientes(navController: NavHostController) {
    navController.navigate("pacientes") {
        popUpTo("pacientes") { inclusive = true }
    }
}

@Composable
fun ContenidoPacientesListado(navController: NavHostController, servicio: PacienteApiService) {
    val lista = remember { mutableStateListOf<PacienteModel>() }
    var error by remember { mutableStateOf<String?>(null) }

    // READ: GET /paciente
    LaunchedEffect(Unit) {
        try {
            val datos = servicio.selectPacientes()
            lista.clear()
            lista.addAll(datos)
        } catch (e: Exception) {
            error = "No se pudo conectar con el servidor: ${e.message}"
            Log.e("PACIENTE-LIST", "Error", e)
        }
    }

    if (error != null) {
        Text(error!!, color = Color.Red, modifier = Modifier.padding(16.dp))
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text("Pacientes - Clínica Dental", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        items(lista) { p ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${p.nombres} ${p.apellidos}", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("DNI: ${p.dni}")
                        Text("Tel: ${p.telefono}   |   Nac: ${p.fecha_nacimiento}", fontSize = 13.sp)
                    }
                    IconButton(onClick = { navController.navigate("pacienteVer/${p.id}") }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { navController.navigate("pacienteDel/${p.id}") }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Eliminar", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun ContenidoPacienteEditar(navController: NavHostController, servicio: PacienteApiService, pid: Int = 0) {
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var dni by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var fechaNac by remember { mutableStateOf("") }
    var grabar by remember { mutableStateOf(false) }

    // Si es edición, cargamos el paciente: GET /paciente/{id}
    if (pid != 0) {
        LaunchedEffect(Unit) {
            try {
                val p = servicio.selectPaciente(pid.toString()).body()
                nombres = p?.nombres ?: ""
                apellidos = p?.apellidos ?: ""
                dni = p?.dni ?: ""
                telefono = p?.telefono ?: ""
                fechaNac = p?.fecha_nacimiento ?: ""
            } catch (e: Exception) {
                Log.e("PACIENTE-VER", "Error", e)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            if (pid == 0) "Nuevo paciente" else "Editar paciente #$pid",
            fontSize = 20.sp, fontWeight = FontWeight.Bold
        )
        OutlinedTextField(value = nombres, onValueChange = { nombres = it },
            label = { Text("Nombres") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = apellidos, onValueChange = { apellidos = it },
            label = { Text("Apellidos") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = dni, onValueChange = { if (it.length <= 8) dni = it },
            label = { Text("DNI (8 dígitos)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = telefono, onValueChange = { telefono = it },
            label = { Text("Teléfono") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = fechaNac, onValueChange = { fechaNac = it },
            label = { Text("Fecha de nacimiento (AAAA-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(onClick = { grabar = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Grabar", fontSize = 16.sp)
        }
    }

    // CREATE (POST) o UPDATE (PUT), y recién después volvemos a la lista
    if (grabar) {
        LaunchedEffect(Unit) {
            val p = PacienteModel(pid, nombres, apellidos, dni, telefono, fechaNac)
            try {
                if (pid == 0) servicio.insertPaciente(p)
                else servicio.updatePaciente(pid.toString(), p)
            } catch (e: Exception) {
                Log.e("PACIENTE-GRABAR", "Error", e)
            }
            grabar = false
            irAPacientes(navController)
        }
    }
}

@Composable
fun ContenidoPacienteEliminar(navController: NavHostController, servicio: PacienteApiService, id: Int) {
    var showDialog by remember { mutableStateOf(true) }
    var borrar by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                irAPacientes(navController)
            },
            title = { Text("Eliminar paciente") },
            text = { Text("¿Está seguro de eliminar este paciente?") },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    borrar = true
                }) { Text("Aceptar") }
            },
            dismissButton = {
                Button(onClick = {
                    showDialog = false
                    irAPacientes(navController)
                }) { Text("Cancelar") }
            }
        )
    }

    // DELETE /paciente/{id}
    if (borrar) {
        LaunchedEffect(Unit) {
            try {
                servicio.deletePaciente(id.toString())
            } catch (e: Exception) {
                Log.e("PACIENTE-DEL", "Error", e)
            }
            borrar = false
            irAPacientes(navController)
        }
    }
}