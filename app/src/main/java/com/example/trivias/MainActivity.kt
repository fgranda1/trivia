package com.example.trivias

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trivias.ui.theme.TriviasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TriviasTheme {
                TriviaApp()
            }
        }
    }
}

@Composable
fun TriviaApp() {

    val navController = rememberNavController()


    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "inicio",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("inicio") {
                PantallaInicio(
                    categorias = categoriasTrivia,
                    alSeleccionarCategoria = { categoriaId ->
                        navController.navigate("preguntas/$categoriaId")
                    }
                )
            }

            composable(
                route = "preguntas/{categoriaId}",
                arguments = listOf(navArgument("categoriaId") { type = NavType.IntType })
            ) { backStackEntry ->
                val categoriaId = backStackEntry.arguments?.getInt("categoriaId") ?: 0
                val categoria = categoriasTrivia.firstOrNull { it.id == categoriaId }

                if (categoria == null) {
                    PantallaCategoriaNoEncontrada(
                        volverAlInicio = {
                            navController.navigate("inicio") {
                                popUpTo("inicio") { inclusive = true }
                            }
                        }
                    )
                } else {
                    PantallaPreguntas(
                        categoria = categoria,
                        alVolver = { navController.popBackStack() },
                        alFinalizar = { correctas, total ->
                            navController.navigate("resultado/${categoria.id}/$correctas/$total") {
                                popUpTo("preguntas/${categoria.id}") { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(
                route = "resultado/{categoriaId}/{correctas}/{total}",
                arguments = listOf(
                    navArgument("categoriaId") { type = NavType.IntType },
                    navArgument("correctas") { type = NavType.IntType },
                    navArgument("total") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val categoriaId = backStackEntry.arguments?.getInt("categoriaId") ?: 0
                val correctas = backStackEntry.arguments?.getInt("correctas") ?: 0
                val total = backStackEntry.arguments?.getInt("total") ?: 0
                val categoria = categoriasTrivia.firstOrNull { it.id == categoriaId }

                PantallaResultado(
                    nombreCategoria = categoria?.nombre ?: "Trivia",
                    respuestasCorrectas = correctas,
                    respuestasIncorrectas = total - correctas,
                    jugarDeNuevo = {
                        navController.navigate("preguntas/$categoriaId") {
                            popUpTo("inicio")
                        }
                    },
                    irAlInicio = {
                        navController.navigate("inicio") {
                            popUpTo("inicio") { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PantallaInicio(
    categorias: List<ModeloCategoria>,
    alSeleccionarCategoria: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Trivia App",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Elige una categoria y responde las preguntas.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        categorias.forEach { categoria ->
            Button(
                onClick = { alSeleccionarCategoria(categoria.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text(text = categoria.nombre)
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun PantallaPreguntas(
    categoria: ModeloCategoria,
    alVolver: () -> Unit,
    alFinalizar: (Int, Int) -> Unit
) {
    var indicePregunta by rememberSaveable(categoria.id) { mutableIntStateOf(0) }
    var respuestasCorrectas by rememberSaveable(categoria.id) { mutableIntStateOf(0) }
    var respuestaSeleccionada by rememberSaveable(categoria.id) { mutableStateOf<String?>(null) }

    val preguntaActual = categoria.preguntas[indicePregunta]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = categoria.nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = alVolver) {
                    Text("Salir")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Pregunta ${indicePregunta + 1} de ${categoria.preguntas.size}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = preguntaActual.enunciado,
                    modifier = Modifier.padding(20.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            preguntaActual.opciones.forEach { opcion ->
                Button(
                    onClick = { respuestaSeleccionada = opcion },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = respuestaSeleccionada == null,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Text(
                        text = opcion,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Column {
            if (respuestaSeleccionada != null) {
                val esCorrecta = respuestaSeleccionada == preguntaActual.respuestaCorrecta
                Text(
                    text = if (esCorrecta) {
                        "Respuesta correcta"
                    } else {
                        "Incorrecta. La respuesta era: ${preguntaActual.respuestaCorrecta}"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = {
                    val esCorrecta = respuestaSeleccionada == preguntaActual.respuestaCorrecta
                    if (esCorrecta) {
                        respuestasCorrectas += 1
                    }

                    val ultimaPregunta = indicePregunta == categoria.preguntas.lastIndex
                    if (ultimaPregunta) {
                        alFinalizar(
                            respuestasCorrectas + if (esCorrecta) 1 else 0,
                            categoria.preguntas.size
                        )
                    } else {
                        indicePregunta += 1
                        respuestaSeleccionada = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = respuestaSeleccionada != null,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Text(
                    text = if (indicePregunta == categoria.preguntas.lastIndex) {
                        "Ver resultados"
                    } else {
                        "Siguiente"
                    }
                )
            }
        }
    }
}

@Composable
fun PantallaResultado(
    nombreCategoria: String,
    respuestasCorrectas: Int,
    respuestasIncorrectas: Int,
    jugarDeNuevo: () -> Unit,
    irAlInicio: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Resultados",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = nombreCategoria,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Correctas: $respuestasCorrectas",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Incorrectas: $respuestasIncorrectas",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = jugarDeNuevo,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Jugar de nuevo")
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = irAlInicio,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Volver al inicio")
                }
            }
        }
    }
}

@Composable
fun PantallaCategoriaNoEncontrada(volverAlInicio: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No encontramos esa categoria.",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = volverAlInicio) {
                Text("Ir al inicio")
            }
        }
    }
}

val categoriasTrivia = listOf(
    ModeloCategoria(
        id = 1,
        nombre = "Programacion",
        preguntas = listOf(
            PreguntaTrivia(
                enunciado = "¿Que lenguaje se usa mucho para desarrollar aplicaciones Android modernas con Compose?",
                opciones = listOf("Kotlin", "PHP", "Swift", "Ruby"),
                respuestaCorrecta = "Kotlin"
            ),
            PreguntaTrivia(
                enunciado = "¿Como se llama la estructura que repite un bloque de codigo varias veces?",
                opciones = listOf("Bucle", "Pantalla", "Variable", "Clase"),
                respuestaCorrecta = "Bucle"
            ),
            PreguntaTrivia(
                enunciado = "¿Que simbolo se usa normalmente para iniciar un comentario de una sola linea en Kotlin?",
                opciones = listOf("/*", "//", "#", "<!--"),
                respuestaCorrecta = "//"
            )
        )
    ),
    ModeloCategoria(
        id = 2,
        nombre = "Cocina",
        preguntas = listOf(
            PreguntaTrivia(
                enunciado = "¿Cual de estos utensilios se usa para freir alimentos en la estufa?",
                opciones = listOf("Sarten", "Tenedor", "Vaso", "Colador"),
                respuestaCorrecta = "Sarten"
            ),
            PreguntaTrivia(
                enunciado = "¿Que ingrediente es basico para hacer una tortilla simple?",
                opciones = listOf("Huevos", "Chocolate", "Gelatina", "Cafe"),
                respuestaCorrecta = "Huevos"
            ),
            PreguntaTrivia(
                enunciado = "¿Que accion se hace con el agua cuando empieza a hervir la pasta?",
                opciones = listOf("Congelarla", "Escurrirla", "Encenderla", "Pintarla"),
                respuestaCorrecta = "Escurrirla"
            )
        )
    ),
    ModeloCategoria(
        id = 3,
        nombre = "Ropa",
        preguntas = listOf(
            PreguntaTrivia(
                enunciado = "¿Que prenda se usa normalmente en los pies?",
                opciones = listOf("Zapatos", "Gorra", "Bufanda", "Camisa"),
                respuestaCorrecta = "Zapatos"
            ),
            PreguntaTrivia(
                enunciado = "¿Que prenda se suele usar para cubrir la cabeza del sol?",
                opciones = listOf("Gorra", "Medias", "Cinturon", "Chaqueta"),
                respuestaCorrecta = "Gorra"
            ),
            PreguntaTrivia(
                enunciado = "¿Cual de estas prendas se usa comunmente en la parte superior del cuerpo?",
                opciones = listOf("Camisa", "Sandalias", "Jean corto", "Calcetines"),
                respuestaCorrecta = "Camisa"
            )
        )
    )
)
