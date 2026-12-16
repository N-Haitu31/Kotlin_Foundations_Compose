package com.cortexflow.core

class McpRequestEnvelope {
    var endpoint: String = ""
    var method: String = "POST"
    var authHeader: String = "NONE"
    var payload: String = "{}"
    var traceId: String = "untraced"

    override fun toString(): String {
        return "Envelope[$method $endpoint | Auth=$authHeader | Trace=$traceId | Body=$payload]"
    }
}

fun prepareMcpEnvelope(
    toolName: String,
    rawApiKey: String?,
    rawPayload: String?
): McpRequestEnvelope =
    McpRequestEnvelope().apply{
    endpoint = "/v1/tools/${toolName.lowercase()}"
    traceId = "trace-${toolName.length * 42}"
    rawApiKey?.trim()?.takeIf { it.isNotEmpty() }?.let { validKey -> authHeader = "Bearer $validKey" }
        rawPayload?.trim()?.takeIf { it.isNotEmpty() }?.let { validJson -> payload = validJson }
} .also { println("[PIPELINE AUDIT] Enveloppe prête -> $it") }