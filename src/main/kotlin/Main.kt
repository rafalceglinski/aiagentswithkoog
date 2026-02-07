package org.example


import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.LLMClient
import ai.koog.prompt.executor.ollama.client.OllamaClient
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.llm.OllamaModels
import ai.koog.prompt.params.LLMParams



suspend fun main() {
    val client : LLMClient = OllamaClient()

    val model : LLModel = OllamaModels.Meta.LLAMA_3_2

    val codeToReview = """
        fun saveData(d: String) {
            var data = d
            println("Zapisuję: " + data)
        }
    """.trimIndent()

    val prompt = prompt(
        id = "code-reviewer",
        params = LLMParams(temperature = 0.3)
    ) {
        system("""
            Jesteś ekspertem programowania w Kotlinie. 
            Twoim zadaniem jest analiza kodu pod kątem:
            1. Idiomatyczności (Kotlin style).
            2. Optymalizacji.
            3. Czytelności.
            Zwracaj krótkie, konkretne punkty.
        """.trimIndent())
        user("Oto mój kod do sprawdzenia:\n\n$codeToReview")
    }


    println("Wysyłanie kodu do analizy...")
    val responses = client.execute(prompt, model)

    with(responses.first()) {
        println("\n--- FEEDBACK AI ---")
        println(content)
        println("\nModel: ${metaInfo}")
    }
}