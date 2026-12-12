package com.hangowler.nativebeta

/**
 * Pure signup rules shared by the signup screens. Nothing here touches Android, so the rules are
 * covered by plain JVM unit tests and cannot drift from what the screens enforce.
 */
enum class UsernameProblem { Empty, TooShort, TooLong, BadCharacters, Reserved }

enum class AuthFailure {
    EmailExists, InvalidEmail, WeakPassword, TooManyAttempts, NotEnabled,
    WrongCredentials, Disabled, Network, ServerUpdatePending, Unknown
}

data class PasswordRule(val label: String, val met: Boolean)

object SignupRules {
    const val USERNAME_MIN = 3
    const val USERNAME_MAX = 24
    const val PASSWORD_MIN = 8

    /** Keep in step with RESERVED_USERNAMES in worker/index.ts; the Worker is the authority. */
    private val reservedUsernames = setOf(
        "admin", "administrator", "root", "support", "help", "hangowler", "owler", "owlerai",
        "official", "moderator", "staff", "system", "security", "null", "undefined", "me", "api"
    )

    private val usernamePattern = Regex("^[A-Za-z0-9_]+$")
    private val domainPattern = Regex("^(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}$")
    private val localPattern = Regex("^[A-Za-z0-9._%+'-]{1,64}$")

    fun isValidEmail(value: String): Boolean {
        val email = value.trim()
        if (email.length > 254) return false
        val at = email.indexOf('@')
        if (at <= 0 || at != email.lastIndexOf('@')) return false
        val local = email.substring(0, at)
        val domain = email.substring(at + 1)
        if (local.startsWith('.') || local.endsWith('.') || local.contains("..")) return false
        return localPattern.matches(local) && domainPattern.matches(domain)
    }

    /** Removes a leading @ and surrounding spaces, the way the username field and the Worker do. */
    fun normalizeUsername(value: String): String = value.trim().removePrefix("@").trim().take(USERNAME_MAX)

    fun usernameProblem(value: String): UsernameProblem? {
        val name = value.trim().removePrefix("@")
        return when {
            name.isEmpty() -> UsernameProblem.Empty
            name.length < USERNAME_MIN -> UsernameProblem.TooShort
            name.length > USERNAME_MAX -> UsernameProblem.TooLong
            !usernamePattern.matches(name) -> UsernameProblem.BadCharacters
            name.lowercase() in reservedUsernames -> UsernameProblem.Reserved
            else -> null
        }
    }

    fun isUsernameFormatValid(value: String): Boolean = usernameProblem(value) == null

    /** Requirement labels are English keys; the UI localises them through appText. */
    fun passwordRules(password: String): List<PasswordRule> = listOf(
        PasswordRule("At least 8 characters", password.length >= PASSWORD_MIN),
        PasswordRule("Contains a letter", password.any { it.isLetter() }),
        PasswordRule("Contains a number", password.any { it.isDigit() })
    )

    fun passwordMeetsRequirements(password: String): Boolean = passwordRules(password).all { it.met }

    /** 0 = empty, 1 = weak, 2 = okay, 3 = strong. Advisory only; requirements decide acceptance. */
    fun passwordStrength(password: String): Int {
        if (password.isEmpty()) return 0
        var score = passwordRules(password).count { it.met }
        if (password.length >= 12) score += 1
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score += 1
        if (password.any { !it.isLetterOrDigit() }) score += 1
        return when {
            !passwordMeetsRequirements(password) -> 1
            score >= 5 -> 3
            else -> 2
        }
    }

    /**
     * Classifies a failed Firebase or Worker call so the screens can show one clear, actionable message
     * instead of a transport dump. [code] is the Worker's machine-readable error code, if any.
     */
    fun classifyFailure(status: Int, raw: String, code: String = ""): AuthFailure {
        val text = raw.uppercase()
        return when {
            code == "session_schema_missing" || code == "schema_not_ready" || code == "account_schema_missing" -> AuthFailure.ServerUpdatePending
            code == "account_exists" || text.contains("EMAIL_EXISTS") -> AuthFailure.EmailExists
            text.contains("INVALID_EMAIL") -> AuthFailure.InvalidEmail
            text.contains("WEAK_PASSWORD") -> AuthFailure.WeakPassword
            text.contains("TOO_MANY_ATTEMPTS") || status == 429 -> AuthFailure.TooManyAttempts
            text.contains("OPERATION_NOT_ALLOWED") -> AuthFailure.NotEnabled
            text.contains("USER_DISABLED") -> AuthFailure.Disabled
            text.contains("INVALID_PASSWORD") || text.contains("INVALID_LOGIN_CREDENTIALS") ||
                text.contains("INVALID_CREDENTIAL") || text.contains("EMAIL_NOT_FOUND") -> AuthFailure.WrongCredentials
            status == 0 -> AuthFailure.Network
            else -> AuthFailure.Unknown
        }
    }

    /** Short diagnostic suffix so a real server error is never hidden behind friendly wording. */
    fun diagnostic(status: Int, code: String): String = when {
        status <= 0 -> ""
        code.isNotBlank() -> " (HTTP $status · $code)"
        else -> " (HTTP $status)"
    }

    /** Seconds left before another verification email may be requested. */
    fun resendSecondsLeft(lastSentAtMillis: Long, nowMillis: Long, cooldownSeconds: Int = 30): Int {
        val elapsed = ((nowMillis - lastSentAtMillis) / 1000L).toInt()
        return (cooldownSeconds - elapsed).coerceIn(0, cooldownSeconds)
    }
}
