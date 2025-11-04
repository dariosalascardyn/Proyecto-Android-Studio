package com.example.proyectonovawear.controller

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.proyectonovawear.api.ApiService
import com.example.proyectonovawear.model.Productos
import com.example.proyectonovawear.network.RetrofitProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class crearProductosUiState(
    val nombre: String = "",
    val precio: String = "",
    val descripcion: String = "",
    val talla: String = "",
    val imagenUri: Uri? = null,
    val createError: String? = null,
    val created: Productos? = null,
    val isCreating: Boolean = false,

    //lista de productos
    val list: List<Productos> = emptyList(),
    val listaCargando: Boolean = false,
    val errorCargando: String? = null
)


class CrearProductosViewModel: ViewModel() {

    private val api = RetrofitProvider.create<ApiService>()

    private val _state = MutableStateFlow(crearProductosUiState())
    val state: StateFlow<crearProductosUiState> = _state.asStateFlow()

    init {
        cargarProductos()
    }

    // funcion para actualizar nombre
    fun onNombreChange(value: String){
        _state.update { it.copy(nombre = value, createError = null) }
    }

    //funcion para actualizar descripcion
    fun onDescripcionChange(value: String){
        _state.update { it.copy(descripcion = value, createError = null) }
    }

    fun ontallaChange(value: String){
        _state.update { it.copy(talla = value, createError = null) }
    }

    fun onPrecioChange(value: Int){
        _state.update { it.copy(precio = value.toString(), createError = null) }
    }

    fun oniImageChange(value: Uri?){
        _state.update { it.copy(imagenUri = value, createError = null) }
    }

    fun cargarProductos(){
        viewModelScope.launch {
            _state.update { it.copy(listaCargando = true, errorCargando = null) }
            flow{emit(api.getProductos()) }
                .onEach { productos  ->
                    _state.update{it.copy(list= productos, listaCargando = false)}
                }
                .catch { e ->
                    _state.update{it.copy(listaCargando = false, errorCargando = e.message)}
                }
                .collect()
        }

    }
    // --- Crear / Agregar producto ---
    fun agregarProducto() {
        val s = _state.value
        if (s.nombre.isBlank() || s.descripcion.isBlank() || s.talla.isBlank() || s.precio.isBlank()) {
            _state.update { it.copy(createError = "Completa todos los campos") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isCreating = true, createError = null, created = null) }
            try {
                val producto = Productos(
                    nombre = s.nombre,
                    descripcion = s.descripcion,
                    talla = s.talla,
                    precio = s.precio.toIntOrNull() ?: 0,
                    imagenUri = s.imagenUri
                )
                val creado = api.agregarProductos(producto) // POST /productos
                _state.update { it.copy(isCreating = false, created = creado) }

                cargarProductos() // actualizar lista
            } catch (e: Exception) {
                _state.update { it.copy(isCreating = false, createError = e.message ?: "Error al crear") }
            }
        }
    }

    fun limpiarResultado() {
        _state.update { it.copy(created = null, createError = null) }
    }
}





