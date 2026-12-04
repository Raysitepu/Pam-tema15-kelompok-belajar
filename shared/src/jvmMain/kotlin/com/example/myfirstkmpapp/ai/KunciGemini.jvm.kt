package com.example.myfirstkmpapp.ai

/** Membaca GEMINI_API_KEY dari environment variable lokal pada Desktop JVM. */
fun bacaKunciGeminiEnv(): String = System.getenv("GEMINI_API_KEY").orEmpty()
