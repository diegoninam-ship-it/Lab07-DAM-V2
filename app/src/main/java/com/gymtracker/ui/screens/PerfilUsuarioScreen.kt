package com.gymtracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.gymtracker.data.dao.UsuarioDao
import com.gymtracker.data.model.Usuario
import com.gymtracker.navigation.Rutas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilUsuarioScreen(
    navController: NavController,
    usuarioId: Int,
    usuarioDao: UsuarioDao
) {
    var usuario by remember { mutableStateOf<Usuario?>(null) }
    var totalRutinas by remember { mutableStateOf(0) }
    var volumenTotal by remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        usuario = usuarioDao.buscarPorId(usuarioId)
        totalRutinas = usuarioDao.contarRutinas(usuarioId)
        volumenTotal = usuarioDao.sumaVolumenTotal(usuarioId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(80.dp)
            )

            Text(
                text = usuario?.nombreCompleto ?: "Cargando...",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "@${usuario?.nombreUsuario ?: ""}")

            HorizontalDivider()

            Text("Estadísticas", fontWeight = FontWeight.Bold)
            
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total de rutinas: $totalRutinas")
                    Text("Volumen total: ${"%.1f".format(volumenTotal)} kg")
                }
            }

            Text("Información Personal", fontWeight = FontWeight.Bold)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Email: ${usuario?.email ?: ""}")
                    Text("Edad: ${usuario?.edad ?: ""} años")
                    Text("Miembro desde: ${usuario?.fechaRegistro ?: ""}")
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    navController.navigate(Rutas.Login.ruta) {
                        popUpTo(Rutas.Login.ruta) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Cerrar Sesión")
            }
        }
    }
}
