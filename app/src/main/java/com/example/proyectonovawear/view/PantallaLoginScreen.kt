package com.example.proyectonovawear.view

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.proyectonovawear.api.ApiService
import com.example.proyectonovawear.db.AppDatabase
import com.example.proyectonovawear.model.LoginDTO
import com.example.proyectonovawear.model.UsuarioLocal
import com.example.proyectonovawear.network.RetrofitProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(appNavController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var mostrarDialogo by remember { mutableStateOf(false) }
    // para traer el nombre de el room y ponerlo en el alert
    var nombreUsuario by remember { mutableStateOf("") }


    // papra instancias la bd local
    val context = LocalContext.current

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Usuario Correcto") },
            text = { Text("Bienvenido $nombreUsuario") },
            confirmButton = {
                Button(
                    onClick = {

                        appNavController.navigate("barraInferior")
                        {
                            popUpTo("login") { inclusive = true }
                        }

                    }
                ) {

                    Text("Aceptar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Login") },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF9E9E9E),
                    titleContentColor = Color.Black
                )
            )

        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar("No pueden haber campos vacios")
                        }
                        return@Button
                    }
                    scope.launch {
                        try {
                            val apiServiceLogin = RetrofitProvider.create<ApiService>()
                            val response = withContext(Dispatchers.IO){ apiServiceLogin.loginUp(LoginDTO(email, password))}

                            if (response.isSuccessful) {
                                Log.i("MiApp", "Login exitoso: ${response.code()}")
                                val persona = response.body()
                                if (persona != null) {
                                    withContext(Dispatchers.IO) {
                                        val usuarioLocal = UsuarioLocal(
                                            id = persona.id.toInt(), // Room usa Int como clave primaria
                                            nombre = persona.nombre,
                                            correo = persona.email
                                        )
                                        val db = AppDatabase.get(context)
                                        db.usuarioDao().guardarUsuario(usuarioLocal)

                                        val usuarioGuardado = db.usuarioDao().obtenerUsuario()
                                        if (usuarioGuardado != null) {
                                            nombreUsuario = usuarioGuardado.nombre
                                        }
                                    }
                                }
                                mostrarDialogo = true
                            } else {
                                snackbarHostState.showSnackbar("Credenciales incorrectas")
                                Log.e("MiApp", "Error login: ${response.code()}")
                            }

                        }catch (e: Exception) {
                            snackbarHostState.showSnackbar("Error en el login")
                            Log.e("MiApp", "Error): ${e.message}")
                            e.printStackTrace()

                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(5.dp) //se usa para definir la forma del contorno de un componente
            ) {
                Text("INGRESAR")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { appNavController.navigate("registroUsuario") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(5.dp)

            ) {
                Text("REGISTRARSE")
            }
        }


    }
}