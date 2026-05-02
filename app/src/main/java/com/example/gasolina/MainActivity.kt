package com.example.gasolina

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import androidx.navigation.compose.rememberNavController
import com.example.gasolina.data.CombustibleManager
import com.example.gasolina.data.RegistroCombustible
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CombustibleApp()
            }
        }
    }
}

/* ======================= APP ======================= */

@Composable
fun CombustibleApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(padding)
        ) {
            composable("inicio") { PantallaInicio(navController) }
            composable("historial") { PantallaHistorial() }
            composable("agregar") { PantallaAgregar(navController) }
        }
    }
}

/* ======================= NAV BAR ======================= */

@Composable
fun BarraNavegacion(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    val ruta = backStack?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = ruta == "inicio",
            onClick = { navController.navigate("inicio") },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Inicio") }
        )
        NavigationBarItem(
            selected = ruta == "historial",
            onClick = { navController.navigate("historial") },
            icon = { Icon(Icons.Default.List, null) },
            label = { Text("Historial") }
        )
    }
}

/* ======================= INICIO ======================= */

@Composable
fun PantallaInicio(navController: NavController) {
    val context = LocalContext.current

    var registros by remember { mutableStateOf(listOf<RegistroCombustible>()) }

    LaunchedEffect(Unit) {
        registros = CombustibleManager.leerTodos(context)
    }

    fun ultimo(tipo: String) =
        registros.firstOrNull { it.tipo == tipo }

    val regular = ultimo("Regular")
    val superG = ultimo("Super")
    val diesel = ultimo("Diesel")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4FF))
            .padding(16.dp)
    ) {

        Text("Precios actuales", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        Spacer(Modifier.height(16.dp))

        Tarjeta("Regular", regular)
        Tarjeta("Super", superG)
        Tarjeta("Diesel", diesel)

        Spacer(Modifier.weight(1f))

        FloatingActionButton(
            onClick = { navController.navigate("agregar") },
            modifier = Modifier.align(Alignment.End)
        ) {
            Icon(Icons.Default.Add, null)
        }
    }
}

@Composable
fun Tarjeta(tipo: String, reg: RegistroCombustible?) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(tipo)
            Text(reg?.let { "Q${it.precio}" } ?: "Sin datos")
        }
    }
}

/* ======================= AGREGAR ======================= */

@Composable
fun PantallaAgregar(navController: NavController) {
    val context = LocalContext.current

    var tipo by remember { mutableStateOf("Regular") }
    var precioTexto by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text("Agregar precio", fontSize = 22.sp)

        Spacer(Modifier.height(16.dp))

        listOf("Regular", "Super", "Diesel").forEach {
            Button(
                onClick = { tipo = it },
                modifier = Modifier.fillMaxWidth().padding(4.dp)
            ) {
                Text(it)
            }
        }

        OutlinedTextField(
            value = precioTexto,
            onValueChange = {
                precioTexto = it
                mensajeError = ""
            },
            label = { Text("Precio") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        if (mensajeError.isNotEmpty()) {
            Text(mensajeError, color = Color.Red)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val precio = precioTexto.replace(",", ".").toDoubleOrNull()

                if (precio == null || precio <= 0) {
                    mensajeError = "Precio inválido"
                } else {
                    CombustibleManager.guardar(
                        context,
                        RegistroCombustible(tipo, precio, fecha, "")
                    )
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar")
        }
    }
}

/* ======================= HISTORIAL ======================= */

@Composable
fun PantallaHistorial() {
    val context = LocalContext.current

    var lista by remember { mutableStateOf(listOf<RegistroCombustible>()) }

    LaunchedEffect(Unit) {
        lista = CombustibleManager.leerTodos(context)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(lista) { reg ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(reg.tipo, fontWeight = FontWeight.Bold)
                    Text("Q${reg.precio}")
                    Text(reg.fecha, fontSize = 12.sp)
                }
            }
        }
    }
}