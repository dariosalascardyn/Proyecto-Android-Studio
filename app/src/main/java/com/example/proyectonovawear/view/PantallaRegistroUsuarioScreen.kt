package com.example.proyectonovawear.view

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.proyectonovawear.api.ApiService
import com.example.proyectonovawear.model.RegistroDTO
import com.example.proyectonovawear.network.RetrofitProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun registroUsuario(appNavController: NavController) {
    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }


    var cargando by remember { mutableStateOf(false) }
    var progreso by remember {mutableFloatStateOf(0f)}
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var mostrarDialogo by remember { mutableStateOf(false) }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Registro exitoso") },
            text = { Text("El usuario ha sido registrado correctamente.") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogo = false
                        appNavController.navigate("login")
                    }
                ) {

                    Text("Aceptar")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Registro de usuario") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    Button(
                        onClick = { appNavController.navigate("login")},
                        enabled = !cargando
                    ) {
                        Text("Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                readOnly = cargando
            )
            OutlinedTextField(
                value = apellido,
                onValueChange = { apellido = it },
                label = { Text("Apellido") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                readOnly = cargando
            )
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                readOnly = cargando
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                readOnly = cargando
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (cargando){
                LinearProgressIndicator(
                    progress =  progreso ,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(),
                    color = ProgressIndicatorDefaults.linearColor,
                    trackColor = ProgressIndicatorDefaults.linearTrackColor,
                    strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
                )
                Spacer(modifier = Modifier.height(10.dp))

            }
            Button(
                onClick = {
                    if (nombre.isBlank() || apellido.isBlank() || correo.isBlank() || password.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("No pueden haber campos vacios")
                        }
                        return@Button
                    }


                    scope.launch {
                        cargando = true
                        // Simulación de progreso
                        for (i in 1..100) {
                            progreso = i / 100f
                            kotlinx.coroutines.delay(10)
                        }
                        cargando = false
                        mostrarDialogo = true
                        // definimos el servico y nos trajimos la conexion de la api por medio de retrofitprovider al asignar servicio a el
                        val apiService = RetrofitProvider.create<ApiService>()
                        val response = apiService.signup(RegistroDTO(nombre, apellido, correo, password))
                        if (response.isSuccessful) {
                            mostrarDialogo = true
                            Log.i("MiApp","caso exitoso")
                        } else {
                            snackbarHostState.showSnackbar("Error en el registro")
                            Log.e("MiApp","Error: ${response.code()}")
                        }

                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                enabled = !cargando

            ) {
                Text("Guardar Registro")
            }
        }
    }
}