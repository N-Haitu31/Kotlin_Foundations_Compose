package com.cortexflow.core

fun main() {
    println("🚀 CortexFlow Core Engine - Initialisation...")
    println(buildSystemHeader(agentName = "CoderBot"))
    println(buildSystemHeader("CreativeWriter", model = "gpt-4o", mode = "CREATIVE", maxTokens = 16384))
    println(buildSystemHeader("FallbackBot", mode = "UNKNOWN_MODE"))
    println("--- Tests Tâche 2 : Null Safety ---")
    println(sanitizeUserPrompt("   Explique-moi les Coroutines   "))
    println(sanitizeUserPrompt("     "))
    println(sanitizeUserPrompt(null))

    println(extractToolParameter("query", "  kotlin null safety  "))
    println(extractToolParameter("timeout", null, defaultValue = "30s"))
    println(extractToolParameter("   ", "valeur"))
    println(extractToolParameter(null, "valeur"))
}
