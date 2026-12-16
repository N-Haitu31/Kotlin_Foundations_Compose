package com.cortexflow.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.system.measureTimeMillis

data class ToolExecutionResult(val toolName: String, val output: String, val latencyMs: Long)

suspend fun executeMcpTool(toolName: String, simulatedLatencyMs: Long): ToolExecutionResult {
    return withContext(Dispatchers.IO) {
        delay(simulatedLatencyMs)
        val isWorkerThread = Thread.currentThread().name.contains("DefaultDispatcher-worker")
        ToolExecutionResult(
            toolName = toolName,
            output = "ACK:$toolName(ioWorker=$isWorkerThread)",
            latencyMs = simulatedLatencyMs
        )
    }
}

suspend fun runToolsSequentially(tools: List<Pair<String, Long>>): List<ToolExecutionResult> {
    val results = mutableListOf<ToolExecutionResult>()
    for ((name, latency) in tools) {
        // Chaque appel attend la fin du précédent avant de démarrer !
        results.add(executeMcpTool(name, latency))
    }
    return results
}

suspend fun runToolsInParallel(tools: List<Pair<String, Long>>): List<ToolExecutionResult> =
    coroutineScope {
        // 1. On transforme chaque paire en Deferred via async { }
        val deferredList = tools.map { (name, latency) ->
            async { executeMcpTool(name, latency) }
        }
        // 2. On attend que toutes les coroutines aient terminé
        deferredList.awaitAll()
    }

suspend fun executeToolWithCircuitBreaker(
    toolName: String,
    simulatedLatencyMs: Long,
    timeoutBudgetMs: Long
): AgentState {
    val result: ToolExecutionResult? = withTimeoutOrNull(timeoutBudgetMs) {
        executeMcpTool(toolName, simulatedLatencyMs)
    }
    return if (result != null) {
        AgentState.Terminated(finalAnswer = "Succès de ${result.toolName} en ${result.latencyMs}ms")
    } else {
        AgentState.Terminated(finalAnswer = null, errorReason = "CIRCUIT_BREAKER: $toolName a dépassé le budget de ${timeoutBudgetMs}ms")
    }
}