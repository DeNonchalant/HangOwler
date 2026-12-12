package com.hangowler.nativebeta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SignupLogicTest {
    @Test fun validEmailsAreAccepted() {
        listOf("owl@example.com", "first.last+tag@sub.example.co.tz", "  spaced@example.org  ", "o'brien@example.ie")
            .forEach { assertTrue(it, SignupRules.isValidEmail(it)) }
    }

    @Test fun invalidEmailsAreRejected() {
        listOf("", "owl", "owl@", "@example.com", "owl@example", "owl@@example.com", "o wl@example.com",
            ".owl@example.com", "owl.@example.com", "ow..l@example.com", "owl@-example.com", "owl@example.c",
            "owl@exa_mple.com", "a".repeat(250) + "@example.com")
            .forEach { assertFalse(it, SignupRules.isValidEmail(it)) }
    }

    @Test fun usernameRulesMatchTheWorker() {
        assertNull(SignupRules.usernameProblem("owl_one"))
        assertNull(SignupRules.usernameProblem("@Owl_One"))
        assertEquals(UsernameProblem.Empty, SignupRules.usernameProblem(""))
        assertEquals(UsernameProblem.Empty, SignupRules.usernameProblem("@"))
        assertEquals(UsernameProblem.TooShort, SignupRules.usernameProblem("ab"))
        assertEquals(UsernameProblem.TooLong, SignupRules.usernameProblem("a".repeat(25)))
        assertEquals(UsernameProblem.BadCharacters, SignupRules.usernameProblem("owl one"))
        assertEquals(UsernameProblem.BadCharacters, SignupRules.usernameProblem("owl@example.com"))
        assertEquals(UsernameProblem.BadCharacters, SignupRules.usernameProblem("owl-one"))
        assertEquals(UsernameProblem.Reserved, SignupRules.usernameProblem("Admin"))
        assertEquals(UsernameProblem.Reserved, SignupRules.usernameProblem("HangOwler"))
    }

    @Test fun anEmailAddressIsNeverAcceptedAsAUsername() {
        assertFalse(SignupRules.isUsernameFormatValid("person@example.com"))
        assertFalse(SignupRules.isUsernameFormatValid("person.name"))
    }

    @Test fun normalizeUsernameStripsAtSignAndSpaces() {
        assertEquals("owl_one", SignupRules.normalizeUsername("  @owl_one "))
        assertEquals(24, SignupRules.normalizeUsername("a".repeat(40)).length)
    }

    @Test fun passwordRequirementsAreReportedIndividually() {
        assertEquals(listOf(false, false, false), SignupRules.passwordRules("").map { it.met })
        assertEquals(listOf(false, true, false), SignupRules.passwordRules("abc").map { it.met })
        assertEquals(listOf(false, true, true), SignupRules.passwordRules("abc123").map { it.met })
        assertEquals(listOf(true, true, false), SignupRules.passwordRules("abcdefgh").map { it.met })
        assertEquals(listOf(true, false, true), SignupRules.passwordRules("12345678").map { it.met })
        assertEquals(listOf(true, true, true), SignupRules.passwordRules("owlowl12").map { it.met })
    }

    @Test fun weakPasswordsAreRejectedAndStrongOnesAccepted() {
        listOf("", "short1", "alllettersonly", "1234567890").forEach { assertFalse(it, SignupRules.passwordMeetsRequirements(it)) }
        listOf("owlowl12", "Correct-Horse-9", "a1b2c3d4").forEach { assertTrue(it, SignupRules.passwordMeetsRequirements(it)) }
    }

    @Test fun strengthIsAdvisoryAndMonotonic() {
        assertEquals(0, SignupRules.passwordStrength(""))
        assertEquals(1, SignupRules.passwordStrength("abc"))
        assertEquals(2, SignupRules.passwordStrength("owlowl12"))
        assertEquals(3, SignupRules.passwordStrength("Correct-Horse-Battery-9"))
    }

    @Test fun failuresAreClassifiedFromFirebaseAndWorkerResponses() {
        assertEquals(AuthFailure.EmailExists, SignupRules.classifyFailure(400, "EMAIL_EXISTS"))
        assertEquals(AuthFailure.EmailExists, SignupRules.classifyFailure(409, "x", "account_exists"))
        assertEquals(AuthFailure.InvalidEmail, SignupRules.classifyFailure(400, "INVALID_EMAIL"))
        assertEquals(AuthFailure.WeakPassword, SignupRules.classifyFailure(400, "WEAK_PASSWORD : Password should be at least 6 characters"))
        assertEquals(AuthFailure.TooManyAttempts, SignupRules.classifyFailure(400, "TOO_MANY_ATTEMPTS_TRY_LATER"))
        assertEquals(AuthFailure.TooManyAttempts, SignupRules.classifyFailure(429, ""))
        assertEquals(AuthFailure.WrongCredentials, SignupRules.classifyFailure(400, "INVALID_LOGIN_CREDENTIALS"))
        assertEquals(AuthFailure.NotEnabled, SignupRules.classifyFailure(400, "OPERATION_NOT_ALLOWED"))
        assertEquals(AuthFailure.Network, SignupRules.classifyFailure(0, "Unable to resolve host"))
        assertEquals(AuthFailure.Unknown, SignupRules.classifyFailure(500, "boom"))
    }

    @Test fun aPendingServerMigrationIsRecognisedAndNotReportedAsAnAccountProblem() {
        assertEquals(AuthFailure.ServerUpdatePending, SignupRules.classifyFailure(503, "anything", "session_schema_missing"))
        assertEquals(AuthFailure.ServerUpdatePending, SignupRules.classifyFailure(503, "anything", "schema_not_ready"))
    }

    @Test fun diagnosticsKeepRealServerErrorsVisible() {
        assertEquals(" (HTTP 503 · session_schema_missing)", SignupRules.diagnostic(503, "session_schema_missing"))
        assertEquals(" (HTTP 500)", SignupRules.diagnostic(500, ""))
        assertEquals("", SignupRules.diagnostic(0, ""))
    }

    @Test fun resendCooldownCountsDownAndNeverGoesNegative() {
        assertEquals(30, SignupRules.resendSecondsLeft(1_000L, 1_000L))
        assertEquals(20, SignupRules.resendSecondsLeft(1_000L, 11_000L))
        assertEquals(0, SignupRules.resendSecondsLeft(1_000L, 99_000L))
        assertEquals(30, SignupRules.resendSecondsLeft(50_000L, 10_000L))
    }
}
