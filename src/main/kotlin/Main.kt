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

    val prompt = prompt(
        id = "tool-by-hand",
        params = LLMParams(temperature = 0.7)
    ) {
        system("""
                You're a banking assistant. You can send money by writing the following JSON:
                {
                "name" : "send_money",
                "params" : {
                    "recipient": <recipient_name>,
                    "amount": <amount_in_euros>,
                    "purpose": "<purpose_of_the_transaction>
                    }
                }
            """.trimIndent())
        user("Send 40 euros to Rafal for dinner at the restaurant") //definicja prompta
    }

    val responses = client.execute(prompt,model)
    with(responses.first()) {
        println("Translated text: $content")
        println("Meta info: $metaInfo")
    }
}