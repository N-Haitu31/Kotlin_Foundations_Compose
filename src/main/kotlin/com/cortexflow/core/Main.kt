package com.cortexflow.core

fun main() {
    println("🚀 CortexFlow Core Engine - Initialisation...")
    println(buildSystemHeader(agentName = "CoderBot"))
    println(buildSystemHeader("CreativeWriter", model = "gpt-4o", mode = "CREATIVE", maxTokens = 16384))
    println(buildSystemHeader("FallbackBot", mode = "UNKNOWN_MODE"))
}