package com.example.lab10.view

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.lab10.data.SerieApiService
import com.example.lab10.data.SerieModel

// FIX: la guía usa ScreenInicio() pero nunca la define
@Composable
fun ScreenInicio() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Bienvenido a SERIES APP", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Toca \"Series\" abajo para ver el listado")
    }
}

// Navega a la lista sin apilar pantallas repetidas
fun irASeries(navController: NavHostController) {
    navController.navigate("series") {
        popUpTo("series") { inclusive = true }
    }
}

@Composable
fun ContenidoSeriesListado(navController: NavHostController, servicio: SerieApiService) {
    val listaSeries: SnapshotStateList<SerieModel> = remember { mutableStateListOf() }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        // FIX: si el servidor no responde, mostramos el error en vez de cerrar la app
        try {
            val listado = servicio.selectSeries()
            listaSeries.clear()
            listado.forEach { listaSeries.add(it) }
        } catch (e: Exception) {
            error = "No se pudo conectar con el servidor: ${e.message}"
            Log.e("SERIE-LIST", "Error", e)
        }
    }

    if (error != null) {
        Text(error!!, color = Color.Red, modifier = Modifier.padding(16.dp))
        return
    }

    LazyColumn {
        item {
            Row(
                modifier = Modifier.fillParentMaxWidth().padding(start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ID", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.1f))
                Text("SERIE", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                Text("Accion", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.2f))
            }
        }
        items(listaSeries) { item ->
            Row(
                modifier = Modifier.padding(start = 8.dp).fillParentMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${item.id}", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.1f))
                Text(item.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                IconButton(
                    onClick = {
                        navController.navigate("serieVer/${item.id}")
                        Log.e("SERIE-VER", "ID = ${item.id}")
                    },
                    Modifier.weight(0.1f)
                ) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Editar")
                }
                IconButton(
                    onClick = {
                        navController.navigate("serieDel/${item.id}")
                        Log.e("SERIE-DEL", "ID = ${item.id}")
                    },
                    Modifier.weight(0.1f)
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Eliminar")
                }
            }
        }
    }
}

@Composable
fun ContenidoSerieEditar(navController: NavHostController, servicio: SerieApiService, pid: Int = 0) {
    val id by remember { mutableStateOf(pid) }
    var name by remember { mutableStateOf("") }
    var releaseDate by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var grabar by remember { mutableStateOf(false) }

    // Si es edición (id != 0), cargamos los datos desde la API
    if (id != 0) {
        LaunchedEffect(Unit) {
            try {
                val objSerie = servicio.selectSerie(id.toString()).body()
                name = objSerie?.name ?: ""
                releaseDate = objSerie?.release_date ?: ""
                rating = objSerie?.rating?.toString() ?: ""
                category = objSerie?.category ?: ""
            } catch (e: Exception) {
                Log.e("SERIE-VER", "Error", e)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        TextField(value = id.toString(), onValueChange = { }, label = { Text("ID (solo lectura)") },
            readOnly = true, singleLine = true, modifier = Modifier.fillMaxWidth())
        TextField(value = name, onValueChange = { name = it }, label = { Text("Name:") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        TextField(value = releaseDate, onValueChange = { releaseDate = it }, label = { Text("Release Date (AAAA-MM-DD):") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        TextField(value = rating, onValueChange = { rating = it }, label = { Text("Rating:") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        TextField(value = category, onValueChange = { category = it }, label = { Text("Category:") },
            singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Button(onClick = { grabar = true }) {
            Text("Grabar", fontSize = 16.sp)
        }
    }

    // FIX: guardamos y RECIÉN DESPUÉS navegamos (la guía navegaba antes y cancelaba la petición)
    if (grabar) {
        LaunchedEffect(Unit) {
            // FIX: toIntOrNull evita que la app se cierre si el rating está vacío
            val objSerie = SerieModel(id, name, releaseDate, rating.toIntOrNull() ?: 0, category)
            try {
                if (id == 0) servicio.insertSerie(objSerie)
                else servicio.updateSerie(id.toString(), objSerie)
            } catch (e: Exception) {
                Log.e("SERIE-GRABAR", "Error", e)
            }
            grabar = false
            irASeries(navController)
        }
    }
}

@Composable
fun ContenidoSerieEliminar(navController: NavHostController, servicio: SerieApiService, id: Int) {
    var showDialog by remember { mutableStateOf(true) }
    var borrar by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                irASeries(navController)
            },
            title = { Text("Confirmar Eliminación") },
            text = { Text("¿Está seguro de eliminar la Serie?") },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    borrar = true
                }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                // FIX: navigate va en onClick, no dentro del Text
                Button(onClick = {
                    showDialog = false
                    irASeries(navController)
                }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (borrar) {
        LaunchedEffect(Unit) {
            try {
                servicio.deleteSerie(id.toString())
            } catch (e: Exception) {
                Log.e("SERIE-DEL", "Error", e)
            }
            borrar = false
            irASeries(navController)
        }
    }
}