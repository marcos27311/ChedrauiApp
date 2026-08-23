package com.example.chedrauiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.chedrauiapp.ui.theme.ChedrauiAppTheme
import com.google.firebase.firestore.FirebaseFirestore

data class Producto(
    val codigo: String,
    val nombre: String,
    val precio: Double,
    val proveedor: String,
    val unidades: Long
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ChedrauiAppTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ProductosScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ProductosScreen(modifier: Modifier = Modifier) {

    var productos by remember {
        mutableStateOf<List<Producto>>(emptyList())
    }

    var mostrarFormulario by remember {
        mutableStateOf(false)
    }

    var editando by remember {
        mutableStateOf(false)
    }

    var codigo by remember {
        mutableStateOf("")
    }

    var nombre by remember {
        mutableStateOf("")
    }

    var precio by remember {
        mutableStateOf("")
    }

    var proveedor by remember {
        mutableStateOf("")
    }

    var unidades by remember {
        mutableStateOf("")
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    fun cargarProductos() {

        FirebaseFirestore.getInstance()
            .collection("productos")
            .get()
            .addOnSuccessListener { resultado ->

                productos = resultado.documents.mapNotNull { documento ->

                    val codigoProducto =
                        documento.getString("codigo")
                            ?: return@mapNotNull null

                    val nombreProducto =
                        documento.getString("nombre")
                            ?: return@mapNotNull null

                    val precioProducto =
                        documento.getDouble("precio")
                            ?: 0.0

                    val proveedorProducto =
                        documento.getString("proveedor")
                            ?: ""

                    val unidadesProducto =
                        documento.getLong("unidades")
                            ?: 0L

                    Producto(
                        codigo = codigoProducto,
                        nombre = nombreProducto,
                        precio = precioProducto,
                        proveedor = proveedorProducto,
                        unidades = unidadesProducto
                    )
                }
            }
            .addOnFailureListener { exception ->
                mensaje = "Error al cargar: ${exception.message}"
            }
    }

    LaunchedEffect(Unit) {
        cargarProductos()
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "INVENTARIO CHEDRAUI",
            modifier = Modifier.padding(16.dp)
        )

        Button(
            onClick = {
                mostrarFormulario = !mostrarFormulario
                editando = false
                mensaje = ""

                if (!mostrarFormulario) {
                    codigo = ""
                    nombre = ""
                    precio = ""
                    proveedor = ""
                    unidades = ""
                }
            }
        ) {
            Text(
                text = if (mostrarFormulario)
                    "Cancelar"
                else
                    "Agregar producto"
            )
        }

        if (mostrarFormulario) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = codigo,
                    onValueChange = {
                        if (!editando) {
                            codigo = it
                        }
                    },
                    label = {
                        Text("Código")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !editando
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                    },
                    label = {
                        Text("Nombre")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = precio,
                    onValueChange = {
                        precio = it
                    },
                    label = {
                        Text("Precio")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = proveedor,
                    onValueChange = {
                        proveedor = it
                    },
                    label = {
                        Text("Proveedor")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = unidades,
                    onValueChange = {
                        unidades = it
                    },
                    label = {
                        Text("Unidades")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {

                        val precioNumero =
                            precio.toDoubleOrNull()

                        val unidadesNumero =
                            unidades.toLongOrNull()

                        if (
                            codigo.isBlank() ||
                            nombre.isBlank() ||
                            proveedor.isBlank() ||
                            precioNumero == null ||
                            unidadesNumero == null
                        ) {

                            mensaje =
                                "Completa todos los campos correctamente"

                        } else {

                            val datosProducto =
                                hashMapOf(
                                    "codigo" to codigo,
                                    "nombre" to nombre,
                                    "precio" to precioNumero,
                                    "proveedor" to proveedor,
                                    "unidades" to unidadesNumero
                                )

                            FirebaseFirestore.getInstance()
                                .collection("productos")
                                .document(codigo)
                                .set(datosProducto)
                                .addOnSuccessListener {

                                    mensaje =
                                        if (editando) {
                                            "Producto actualizado correctamente"
                                        } else {
                                            "Producto agregado correctamente"
                                        }

                                    codigo = ""
                                    nombre = ""
                                    precio = ""
                                    proveedor = ""
                                    unidades = ""

                                    mostrarFormulario = false
                                    editando = false

                                    cargarProductos()
                                }
                                .addOnFailureListener { exception ->

                                    mensaje =
                                        "Error al guardar: ${exception.message}"
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = if (editando)
                            "Actualizar producto"
                        else
                            "Guardar producto"
                    )
                }

                if (mensaje.isNotEmpty()) {

                    Text(
                        text = mensaje,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            items(productos) { producto ->

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {

                    Text(
                        text = "Código: ${producto.codigo}"
                    )

                    Text(
                        text = "Producto: ${producto.nombre}"
                    )

                    Text(
                        text = "Precio: $${producto.precio}"
                    )

                    Text(
                        text = "Proveedor: ${producto.proveedor}"
                    )

                    Text(
                        text = "Unidades: ${producto.unidades}"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            onClick = {

                                codigo = producto.codigo
                                nombre = producto.nombre
                                precio = producto.precio.toString()
                                proveedor = producto.proveedor
                                unidades = producto.unidades.toString()

                                editando = true
                                mostrarFormulario = true
                                mensaje = ""
                            }
                        ) {

                            Text("Editar")
                        }

                        Button(
                            onClick = {

                                FirebaseFirestore.getInstance()
                                    .collection("productos")
                                    .document(producto.codigo)
                                    .delete()
                                    .addOnSuccessListener {

                                        mensaje =
                                            "Producto eliminado correctamente"

                                        cargarProductos()
                                    }
                                    .addOnFailureListener { exception ->

                                        mensaje =
                                            "Error al eliminar: ${exception.message}"
                                    }
                            }
                        ) {

                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}