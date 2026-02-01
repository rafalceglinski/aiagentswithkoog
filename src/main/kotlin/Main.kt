package org.example


import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.tool
import ai.koog.agents.features.eventHandler.feature.handleEvents

import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.llm.OllamaModels

@Tool
@LLMDescription("Sends money to a recipient with given amount and purpose.")
fun sendMoney(
    @LLMDescription("Amount of money to send in euros.") amount: Double,
    @LLMDescription("Recipient of the money.") recipient: String,
    @LLMDescription("Purpose of the transaction.") purpose: String
): String  {
    println("-------------------")
    println("Sending $amount euros to $recipient for $purpose.")
    println("Please confirm the transaction (yes/no):")
    println("-------------------")
    val confirmation = readln()
    return if (confirmation.lowercase() == "yes") "Money sent" else "Transaction cancelled"
}
suspend fun main() {
   val executor = simpleOllamaAIExecutor()

    val model : LLModel = OllamaModels.Meta.LLAMA_3_2

    val toolRegistry = ToolRegistry {
        tool(::sendMoney)
    }

    val agent = AIAgent(
        executor = executor,
        llmModel = model,
        toolRegistry = toolRegistry,
        systemPrompt = "You're a banking assistant. Accompany the user with their request."
    ) {
        handleEvents {
            onBeforeLLMCall {  ctx ->
                println("Request to LLM:")
                println(" # Messages:")
                ctx.prompt.messages.forEach { println("    - $it") }
                println(" #Tools")
                ctx.tools.forEach { println("      - $it") }
            }
            onAfterLLMCall { ctx ->
                println("Response from LLM:")
                ctx.responses.forEach { println("  - $it") }
            }
        }
    }

    val userMessage = "Send 25 euros to Daniel for dinner at the restaurant."
    val result = agent.run(userMessage)
    println("Final result: $result")
}