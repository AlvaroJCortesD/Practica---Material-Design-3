package ni.edu.uam.practicainterfaz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// 🧠 Modelo de tarea
data class Task(val title: String, val status: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScreen() {

    var text by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Escribe una tarea") }
    var expanded by remember { mutableStateOf(false) }

    val estados = listOf("Pendiente", "En proceso", "Finalizada")
    var selectedEstado by remember { mutableStateOf(estados[0]) }

    val tasks = remember { mutableStateListOf<Task>() }

    // 🔥 SOLO 3 FILTROS
    val filtros = listOf("Pendiente", "En proceso", "Finalizada")
    var filtroSeleccionado by remember { mutableStateOf("Pendiente") }

    Scaffold { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            // 🔥 HEADER
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Gestor de Tareas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        "Organiza tu día",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {

                // 🧾 FORMULARIO
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        OutlinedTextField(
                            value = text,
                            onValueChange = { text = it },
                            label = { Text("Nueva tarea") },
                            placeholder = { Text("Ej: Comprar comida") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Dropdown estado
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedEstado,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Estado") },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                estados.forEach {
                                    DropdownMenuItem(
                                        text = { Text(it) },
                                        onClick = {
                                            selectedEstado = it
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (text.isNotBlank()) {
                                    tasks.add(Task(text, selectedEstado))
                                    message = "Tarea agregada"
                                    text = ""
                                } else {
                                    message = "El campo no puede estar vacío"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Agregar")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(message, color = MaterialTheme.colorScheme.primary)

                Spacer(modifier = Modifier.height(10.dp))

                // 🔥 FILTROS
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    filtros.forEach { filtro ->
                        FilterChip(
                            selected = filtroSeleccionado == filtro,
                            onClick = { filtroSeleccionado = filtro },
                            label = { Text(filtro) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 🔥 FILTRADO CORRECTO
                val tareasFiltradas = tasks.filter { it.status == filtroSeleccionado }

                LazyColumn {
                    items(tareasFiltradas) { task ->
                        TaskCard(task) { updatedTask ->

                            // 🔥 SOLUCIÓN REAL DE RECOMPOSICIÓN
                            val index = tasks.indexOf(task)
                            if (index != -1) {
                                tasks[index] = updatedTask
                            }
                        }
                    }
                }
            }
        }
    }
}

// 🧱 CARD CON ACTUALIZACIÓN REAL
@Composable
fun TaskCard(task: Task, onUpdate: (Task) -> Unit) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(task.title, style = MaterialTheme.typography.bodyLarge)
            Text(task.status, color = MaterialTheme.colorScheme.primary)

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                if (task.status == "Pendiente") {
                    Button(onClick = {
                        onUpdate(task.copy(status = "En proceso"))
                    }) {
                        Text("En proceso")
                    }
                }

                if (task.status != "Finalizada") {
                    Button(onClick = {
                        onUpdate(task.copy(status = "Finalizada"))
                    }) {
                        Text("Finalizar")
                    }
                }
            }
        }
    }
}