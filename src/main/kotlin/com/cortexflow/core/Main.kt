package com.cortexflow.core

import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

fun main() {
    println("🚀 CortexFlow Core Engine - Initialisation...")
    println(buildSystemHeader(agentName = "CoderBot"))
    println(
        buildSystemHeader(
            "CreativeWriter", model = "gpt-4o", mode = "CREATIVE", maxTokens = 16384
        )
    )
    println(buildSystemHeader("FallbackBot", mode = "UNKNOWN_MODE"))
    println("--- Tests Tâche 2 : Null Safety ---")
    println(sanitizeUserPrompt("   Explique-moi les Coroutines   "))
    println(sanitizeUserPrompt("     "))
    println(sanitizeUserPrompt(null))

    println(extractToolParameter("query", "  kotlin null safety  "))
    println(extractToolParameter("timeout", null, defaultValue = "30s"))
    println(extractToolParameter("   ", "valeur"))
    println(extractToolParameter(null, "valeur"))

    println("--- Tests Tâche 3 : Smart Casts ---")
    println(routeMcpResponse(null))
    println(routeMcpResponse("  Fichier main.py lu avec succès  "))
    println(routeMcpResponse(0))
    println(routeMcpResponse(127))
    println(routeMcpResponse(true))
    println(routeMcpResponse(3.14159))

    println("--- Tests Jour 2 - Tâche 1 : Data Classes ---")
    val initialCtx = SessionContext(sessionId = "sess-100", agentName = "CoderBot")
    val sameInitialCtx = SessionContext(sessionId = "sess-100", agentName = "CoderBot")

    println("Égalité structurelle (==) : ${initialCtx == sameInitialCtx}")

    val step1Ctx = addTokens(initialCtx, 250)
    val step2Ctx = attachTool(step1Ctx, "read_file", """{"path": "build.gradle.kts"}""")
    val step3Ctx = addTokens(step2Ctx, 150)

// Déstructuration de la data class en 4 variables distinctes :
    val (id, agent, totalTokens, tool) = step3Ctx
    println("Original intact : $initialCtx")
    println("État final : $step3Ctx")
    println("Déstructuré -> Session: $id | Agent: $agent | Tokens: $totalTokens | Outil: ${tool?.toolName}")

    println("--- Tests Jour 2 - Tâche 2 : Sealed Interface ---")
    val lifecycle: List<AgentState> = listOf(
        AgentState.Idle,
        AgentState.Thinking(thought = "Analyse de l'intention utilisateur", iteration = 1),
        AgentState.AwaitingToolApproval(
            tool = ToolCallSpec("execute_bash", """{"cmd": "rm -rf /tmp/cache"}"""),
            riskLevel = "HIGH"
        ),
        AgentState.StreamingResponse(
            partialText = "Le cache temporaire a été nettoyé", tokensGenerated = 18
        ),
        AgentState.Terminated(finalAnswer = "Opération terminée avec succès."),
        AgentState.Terminated(finalAnswer = null, errorReason = "Timeout du serveur MCP après 30s")
    )

    for (state in lifecycle) {
        println(formatStateBanner(state))
    }
    println("--- Tests Jour 2 - Tâche 3 : Scope Functions ---")
    val env1 = prepareMcpEnvelope(
        toolName = "Search_Web",
        rawApiKey = "  sk-live-998877  ",
        rawPayload = """  {"query": "Kotlin 2.0"}  """
    )
    val env2 = prepareMcpEnvelope(
        toolName = "Ping", rawApiKey = "   ", rawPayload = null
    )
    println("Résultat 1 : ${env1.authHeader}")
    println("Résultat 2 : ${env2.authHeader}")

    println("--- Tests Jour 3 - Tâche 1 : Suspend & Dispatchers.IO ---")
    runBlocking {
        val result = executeMcpTool("read_local_file", 150L)
        println("Résultat : $result")

        println("--- Tests Jour 3 - Tâche 2 : Séquentiel vs Parallèle ---")
        val batchTools = listOf(
            "web_search" to 200L, "vector_db_lookup" to 200L, "github_fetch_pr" to 200L
        )

        var seqOutput: List<ToolExecutionResult>
        val seqTime = measureTimeMillis {
            seqOutput = runToolsSequentially(batchTools)
        }

        var parOutput: List<ToolExecutionResult>
        val parTime = measureTimeMillis {
            parOutput = runToolsInParallel(batchTools)
        }

        println("Outils exécutés (Parallèle) : ${parOutput.map { it.toolName }}")
        println("Séquentiel >= 600ms : ${seqTime >= 600}")
        println("Parallèle < 400ms (Gain x3 validé) : ${parTime < 400}")
        println("Résultats identiques : ${seqOutput == parOutput}")

        println("--- Tests Jour 3 - Tâche 3 : Circuit Breaker & Timeout ---")
        val fastCallState = executeToolWithCircuitBreaker(
            toolName = "fast_cache_lookup", simulatedLatencyMs = 100L, timeoutBudgetMs = 300L
        )
        val hangingCallState = executeToolWithCircuitBreaker(
            toolName = "frozen_sql_query", simulatedLatencyMs = 2000L, timeoutBudgetMs = 300L
        )

        println(formatStateBanner(fastCallState))
        println(formatStateBanner(hangingCallState))
    }
}