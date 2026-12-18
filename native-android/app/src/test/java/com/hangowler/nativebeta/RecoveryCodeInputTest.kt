package com.hangowler.nativebeta

import org.junit.Assert.assertEquals
import org.junit.Test

class RecoveryCodeInputTest {
    @Test fun typedCodesAreUpperCasedAndStripped() {
        assertEquals("ABCDEFGHIJ", normalizeRecoveryCodeInput("abcde-fghij"))
        assertEquals("ABCDEFGHIJ", normalizeRecoveryCodeInput(" abcde fghij "))
    }

    @Test fun inputIsCappedAtTenCharacters() {
        assertEquals("ABCDEFGHIJ", normalizeRecoveryCodeInput("abcdefghijklmnop"))
    }

    @Test fun emptyInputStaysEmpty() {
        assertEquals("", normalizeRecoveryCodeInput("--- "))
    }
}
