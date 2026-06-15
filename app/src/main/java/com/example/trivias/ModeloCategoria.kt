package com.example.trivias

data class ModeloCategoria(
    val id: Int,
    val nombre: String,
    val preguntas: List<PreguntaTrivia>
)

data class PreguntaTrivia(
    val enunciado: String,
    val opciones: List<String>,
    val respuestaCorrecta: String
)


