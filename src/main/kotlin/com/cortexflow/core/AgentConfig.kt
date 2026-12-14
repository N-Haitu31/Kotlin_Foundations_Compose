package com.cortexflow.core

fun resolveTemperature(mode: String): Double = when (mode) {
    "CREATIVE" -> 0.9
    "BALANCED" -> 0.5
    "PRECISE", "CODING" -> 0.1
    else -> 0.7
}

fun buildSystemHeader(
    agentName: String,
    model: String = "claude-3-7-sonnet",
    mode: String = "PRECISE",
    maxTokens: Int = 4096
): String {
    val temp = resolveTemperature(mode)
    val tokenCategory = if (maxTokens > 8000)"LONG_CONTEXT" else "STANDARD_CONTEXT"
    return "AGENT[$agentName] | MODEL[$model] | MODE[${mode.uppercase()}(temp=$temp)] | CTX[$tokenCategory:$maxTokens]"
}

