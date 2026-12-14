package com.cortexflow.core

fun sanitizeUserPrompt(rawPrompt: String?): String {
    // Étape 1 : Utilisez le Safe Call (?.) pour appeler .trim() sur rawPrompt.
    // Étape 2 : Chaînez avec .takeIf { it.isNotEmpty() }
    // (Astuce Kotlin : takeIf renvoie la chaîne si la condition est vraie, ou 'null' si elle est vide !)
    // Étape 3 : Utilisez l'opérateur Elvis (?:) pour retourner "[EMPTY_PROMPT_ABORT]" si le résultat est null.
    return rawPrompt?.trim()?.takeIf { it.isNotEmpty() } ?: "[EMPTY_PROMPT_ABORT]"
}

fun extractToolParameter(paramName: String?, rawValue: String?, defaultValue: String = "default"): String {
    val cleanName = paramName?.trim()?.takeIf { it.isNotEmpty() } ?: return "ERROR: INVALID_PARAM_NAME"
    val resolvedValue = rawValue?.trim()?.takeIf { it.isNotEmpty() } ?: defaultValue
    return "$cleanName=$resolvedValue"
}