package com.example.servmanager.domain.usecase

import javax.inject.Inject

class TerminalCommandValidator @Inject constructor() {
    private val forbiddenPatterns = listOf(
        ";", "&&", "||", "|", "`", "$(", "rm -rf /", "mkfs", ":(){ :|:& };:"
    )

    fun isSafe(command: String): Boolean {
        val normalized = command.trim().lowercase()
        if (normalized.isEmpty()) return false
        return forbiddenPatterns.none { pattern -> normalized.contains(pattern) }
    }
}