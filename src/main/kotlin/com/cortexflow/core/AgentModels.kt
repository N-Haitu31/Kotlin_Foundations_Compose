package com.cortexflow.core

data class ToolCallSpec(val toolName: String, val argumentsJson: String)

data class SessionContext (val sessionId: String, val agentName: String, val consumedTokens: Int = 0, val activeTool: ToolCallSpec? = null)

fun addTokens(context: SessionContext, newTokens: Int): SessionContext = context.copy(consumedTokens = context.consumedTokens + newTokens)

fun attachTool(context: SessionContext, toolName: String, jsonArgs: String): SessionContext = context.copy(activeTool = ToolCallSpec(toolName, jsonArgs))