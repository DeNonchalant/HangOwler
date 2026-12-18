package com.hangowler.nativebeta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HangOwlerTotpTest {
    // RFC 6238 Appendix B SHA-1 test secret: ASCII "12345678901234567890".
    private val rfcSecret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"

    @Test fun matchesRfc6238Sha1EightDigitVectors() {
        assertEquals("94287082", HangOwlerTotp.code(rfcSecret, 59, 8))
        assertEquals("07081804", HangOwlerTotp.code(rfcSecret, 1_111_111_109, 8))
        assertEquals("14050471", HangOwlerTotp.code(rfcSecret, 1_111_111_111, 8))
        assertEquals("89005924", HangOwlerTotp.code(rfcSecret, 1_234_567_890, 8))
        assertEquals("69279037", HangOwlerTotp.code(rfcSecret, 2_000_000_000, 8))
        assertEquals("65353130", HangOwlerTotp.code(rfcSecret, 20_000_000_000, 8))
    }

    @Test fun base32RoundTripsAndProvisioningUriIsStandardsCompatible() {
        val source = "HangOwler-2FA".toByteArray()
        assertEquals(source.toList(), HangOwlerTotp.decodeBase32(HangOwlerTotp.encodeBase32(source)).toList())
        val uri = HangOwlerTotp.provisioningUri("JBSWY3DPEHPK3PXP", "owl@example.com")
        assertTrue(uri.startsWith("otpauth://totp/"))
        assertTrue(uri.contains("secret=JBSWY3DPEHPK3PXP"))
        assertTrue(uri.contains("issuer=HangOwler"))
        assertTrue(uri.contains("digits=6&period=30"))
    }

    @Test fun verificationAllowsOnlyConfiguredClockWindow() {
        val current = HangOwlerTotp.code(rfcSecret, 1_700_000_000)
        assertTrue(HangOwlerTotp.verify(rfcSecret, current, 1_700_000_000))
        assertTrue(HangOwlerTotp.verify(rfcSecret, current, 1_700_000_030))
        assertFalse(HangOwlerTotp.verify(rfcSecret, "12345", 1_700_000_000))
        assertFalse(HangOwlerTotp.verify(rfcSecret, "abcdef", 1_700_000_000))
        assertFalse(HangOwlerTotp.verify(rfcSecret, "000000", 1_700_000_000))
    }

    @Test fun matchingTimeStepIdentifiesAcceptedCounterForReplayProtection() {
        val now = 1_700_000_000L
        val currentCode = HangOwlerTotp.code(rfcSecret, now)
        assertEquals(now / 30L, HangOwlerTotp.matchingTimeStep(rfcSecret, currentCode, now))
        assertEquals(null, HangOwlerTotp.matchingTimeStep(rfcSecret, "12x456", now))
        assertEquals(null, HangOwlerTotp.matchingTimeStep(rfcSecret, currentCode, -1L))
    }

    @Test fun generatedSecretsAreRandomAndValid() {
        val first = HangOwlerTotp.generateSecret()
        val second = HangOwlerTotp.generateSecret()
        assertEquals(32, first.length)
        assertTrue(first.all { it in "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567" })
        assertTrue(first != second)
        assertEquals(20, HangOwlerTotp.decodeBase32(first).size)
    }
}
