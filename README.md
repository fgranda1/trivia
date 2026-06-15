# Trivia App

Aplicacion movil Android hecha con Kotlin y Jetpack Compose para responder preguntas de trivia por categorias. El proyecto fue construido con una idea simple y natural: una app pequena, facil de entender, sin sobrecargar dependencias ni patrones innecesarios.

## Big Picture

La aplicacion propone un flujo corto y claro:

1. El usuario entra a una pantalla principal.
2. Elige una categoria.
3. Responde una serie de preguntas con cuatro opciones.
4. Ve una pantalla final con sus resultados.

La idea general es separar la app en tres partes faciles de ubicar:

- `modelos`: describen como se representa una categoria y una pregunta.
- `pantallas`: muestran la interfaz de inicio, preguntas y resultados.
- `navegacion`: conecta las pantallas y les pasa los datos necesarios.

En este proyecto, todo eso vive de forma sencilla dentro de [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt) y [ModeloCategoria.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/ModeloCategoria.kt).

## Objetivo de la App

Permitir que una persona juegue una trivia corta desde el celular, con navegacion intuitiva y retroalimentacion inmediata. La app busca ser:

- Facil de usar.
- Facil de leer a nivel de codigo.
- Facil de extender con nuevas categorias o preguntas.

## Funcionalidades

- Pantalla principal con categorias de trivia.
- Pantalla de preguntas con una pregunta y cuatro opciones.
- Validacion de la respuesta elegida.
- Mensaje visual indicando si la respuesta fue correcta o incorrecta.
- Avance pregunta por pregunta.
- Pantalla final con total de respuestas correctas e incorrectas.
- Opcion para volver a jugar.
- Opcion para regresar al inicio.
- Manejo de categoria invalida para evitar errores de navegacion.

## Categorias Actuales

La aplicacion incluye tres categorias:

- `Programacion`
- `Cocina`
- `Ropa`

Cada categoria tiene una lista propia de preguntas. Actualmente, las preguntas estan definidas en memoria dentro del codigo, en la lista `categoriasTrivia` ubicada en [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt:385).

## Estructura General

### 1. Punto de entrada

La app inicia en `MainActivity`, que carga el tema visual y llama a `TriviaApp()`.

Referencia:
- [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt:44)

### 2. Navegacion

`TriviaApp()` define el `NavHost` y controla las rutas principales:

- `inicio`
- `preguntas/{categoriaId}`
- `resultado/{categoriaId}/{correctas}/{total}`

La navegacion se maneja con `NavController`, lo que permite pasar informacion basica entre pantallas usando argumentos simples.

Referencia:
- [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt:56)

### 3. Pantallas

La interfaz se divide en tres pantallas principales:

- `PantallaInicio`
- `PantallaPreguntas`
- `PantallaResultado`

Tambien existe una pantalla de respaldo:

- `PantallaCategoriaNoEncontrada`

Esto ayuda a mantener la app estable si se intenta abrir una categoria que no existe.

## Modelos de Datos

Los modelos estan definidos en [ModeloCategoria.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/ModeloCategoria.kt:3).

### `ModeloCategoria`

Representa una categoria completa de trivia.

Campos:

- `id`: identificador unico de la categoria.
- `nombre`: nombre visible para el usuario.
- `preguntas`: lista de preguntas pertenecientes a esa categoria.

### `PreguntaTrivia`

Representa una pregunta individual.

Campos:

- `enunciado`: texto de la pregunta.
- `opciones`: lista de 4 respuestas posibles.
- `respuestaCorrecta`: opcion correcta esperada.

## Como se Manejan los Datos

La app no usa base de datos, API ni almacenamiento local persistente. Toda la informacion actual vive en memoria mientras la app esta abierta.

Eso significa:

- Las categorias estan escritas directamente en el codigo.
- Cada categoria incluye sus preguntas y respuestas.
- Cuando el usuario cierra por completo la app, el progreso de una partida no se conserva.

Esta decision hace que el proyecto sea mas facil de entender para aprendizaje o entregas sencillas.

## Flujo de la Aplicacion

### Pantalla de inicio

En `PantallaInicio`, se recibe la lista de categorias y se dibuja un boton por cada una.

Cuando el usuario toca un boton:

- Se toma el `id` de la categoria.
- Se navega a `preguntas/{categoriaId}`.

Referencia:
- [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt:136)

### Pantalla de preguntas

En `PantallaPreguntas`, la app recibe una categoria completa y trabaja con tres estados principales:

- `indicePregunta`
- `respuestasCorrectas`
- `respuestaSeleccionada`

Estos estados se crean con `rememberSaveable`, lo que permite conservarlos frente a recomposiciones y cambios simples de configuracion.

Referencia:
- [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt:177)

#### `indicePregunta`

Guarda la posicion actual dentro de la lista de preguntas.

Ejemplo:

- `0` significa primera pregunta.
- `1` significa segunda pregunta.

Con ese valor, la app obtiene la pregunta actual:

- `categoria.preguntas[indicePregunta]`

#### `respuestaSeleccionada`

Guarda temporalmente la opcion que el usuario toco en la pregunta actual.

Comportamiento:

- Empieza en `null`.
- Cuando el usuario toca una opcion, pasa a tener el texto de esa respuesta.
- Mientras ya exista una respuesta elegida, los botones quedan deshabilitados para evitar doble seleccion.

#### `respuestasCorrectas`

Lleva el conteo acumulado de respuestas correctas durante la partida.

Cada vez que el usuario confirma y la respuesta coincide con `respuestaCorrecta`, este contador aumenta.

### Validacion de respuestas

La validacion se hace comparando:

- `respuestaSeleccionada`
- `preguntaActual.respuestaCorrecta`

Si ambas coinciden:

- La respuesta se considera correcta.
- Se incrementa el contador.

Si no coinciden:

- La app muestra un mensaje indicando la respuesta correcta.

### Avance entre preguntas

Cuando el usuario pulsa el boton `Siguiente` o `Ver resultados`:

- Se evalua si la respuesta actual fue correcta.
- Se revisa si era la ultima pregunta de la categoria.

Si no era la ultima:

- Se incrementa `indicePregunta`.
- Se limpia `respuestaSeleccionada`.
- Se carga la siguiente pregunta.

Si era la ultima:

- Se navega a la pantalla de resultados.
- Se envian por ruta la cantidad de respuestas correctas y el total de preguntas.

### Pantalla de resultados

`PantallaResultado` recibe:

- `nombreCategoria`
- `respuestasCorrectas`
- `respuestasIncorrectas`

Con eso muestra el resumen final de la partida y ofrece dos acciones:

- `Jugar de nuevo`
- `Volver al inicio`

Referencia:
- [MainActivity.kt](/Users/fgranda/AndroidStudioProjects/trivias/app/src/main/java/com/example/trivias/MainActivity.kt:300)

## Como se Maneja el Guardado de las Respuestas

En la implementacion actual no se guarda un historial completo de cada respuesta, por ejemplo:

- que opcion eligio el usuario en la pregunta 1
- que opcion eligio en la pregunta 2
- en cuales fallo exactamente

Lo que si se guarda es el estado minimo necesario para terminar la partida:

- la pregunta actual
- la respuesta elegida en esa pantalla
- la cantidad de aciertos acumulados

Este enfoque tiene estas ventajas:

- Menos codigo.
- Flujo mas simple.
- Menos complejidad para una app basica.

Si en el futuro se quisiera guardar mas detalle, se podria agregar una lista de respuestas del usuario, por ejemplo:

- una lista de objetos con pregunta, opcion elegida y si fue correcta

## Decisiones de Implementacion

### Jetpack Compose

Se uso Compose porque permite construir pantallas de forma declarativa y compacta. Para una app pequena como esta, hace que el codigo sea rapido de modificar y facil de leer.

### Estado local en pantalla

El estado de la partida se maneja dentro de `PantallaPreguntas`, sin ViewModel ni capa extra, porque el requerimiento es simple y se priorizo una solucion amateur, clara y directa.

### Navegacion con argumentos

Se pasan datos pequenos por la ruta de navegacion:

- `categoriaId`
- `correctas`
- `total`

Esto evita introducir estructuras mas complejas para compartir estado entre pantallas.

### Datos estaticos en memoria

Las preguntas estan escritas directamente en el codigo. Esto simplifica mucho el proyecto, aunque limita la escalabilidad si se quisieran decenas de categorias o contenido remoto.

## Caracteristicas Tecnicas

- Lenguaje: `Kotlin`
- UI: `Jetpack Compose`
- Navegacion: `Navigation Compose`
- Tema visual: `Material 3`
- Min SDK: `26`

## Ventajas del Enfoque Actual

- Muy facil de entender para estudiantes o proyectos iniciales.
- Facil de modificar.
- Pocas dependencias.
- Flujo de usuario rapido.
- Separacion suficiente entre datos y UI para una app simple.

## Limitaciones Actuales

- Las preguntas no vienen de internet ni de una base de datos.
- No hay persistencia real del progreso.
- No existe sistema de puntaje historico.
- No hay temporizador por pregunta.
- No hay mezcla aleatoria de preguntas.
- No hay perfil de usuario.

Ademas, hay un detalle a revisar en el conteo final: la ultima respuesta correcta puede sumarse dos veces por como esta armado el bloque final de validacion en `PantallaPreguntas`. Es una mejora puntual pendiente para dejar el resultado completamente exacto en todos los casos.

## Posibles Mejoras Futuras

- Guardar resultados con `DataStore` o base de datos local.
- Agregar mas categorias.
- Mezclar preguntas aleatoriamente.
- Mostrar barra de progreso.
- Resaltar visualmente la opcion elegida.
- Guardar historial completo de respuestas.
- Agregar sonidos o animaciones simples.
- Separar datos, navegacion y pantallas en archivos distintos.
- Introducir `ViewModel` si la app crece.

## Como Ejecutar el Proyecto

1. Abrir el proyecto en Android Studio.
2. Esperar a que Gradle sincronice dependencias.
3. Ejecutar la app en un emulador o dispositivo Android.

Tambien se puede comprobar que compile con:

```bash
./gradlew :app:compileDebugKotlin
```

