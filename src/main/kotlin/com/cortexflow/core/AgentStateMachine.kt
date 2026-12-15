package com.cortexflow.core

sealed interface AgentState {
    data object Idle : AgentState
    data class Thinking(val thought: String, val iteration: Int) : AgentState
    data class AwaitingToolApproval(val tool: ToolCallSpec, val riskLevel: String) : AgentState
    data class StreamingResponse(val partialText: String, val tokensGenerated: Int) : AgentState
    data class Terminated(val finalAnswer: String?, val errorReason: String? = null) : AgentState
}

fun formatStateBanner(state: AgentState): String = when (state) {
    AgentState.Idle -> "[STATUS: IDLE] Agent prêt."
    is AgentState.Thinking -> "[STATUS: THINKING #${state.iteration}] ${state.thought}"
    is AgentState.AwaitingToolApproval -> "[STATUS: APPROVAL_REQUIRED (${state.riskLevel})] Outil: ${state.tool.toolName} | Args: ${state.tool.argumentsJson}"
    is AgentState.StreamingResponse -> "[STATUS: STREAMING (${state.tokensGenerated} tok)] ${state.partialText}..."
    is AgentState.Terminated ->
        if (state.errorReason != null) "[STATUS: FAILED] Erreur: ${state.errorReason}"
        else "[STATUS: COMPLETED] Réponse: ${state.finalAnswer ?: "Aucune réponse"}"
}