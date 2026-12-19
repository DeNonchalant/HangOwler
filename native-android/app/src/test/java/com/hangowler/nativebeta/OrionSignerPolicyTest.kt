package com.hangowler.nativebeta

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrionSignerPolicyTest {
    private val a = byteArrayOf(1, 2, 3, 4)
    private val b = byteArrayOf(9, 8, 7)

    @Test fun identicalSignersMatchEvenWhenOrderDiffers() {
        assertTrue(OrionPolicy.signersMatch(listOf(a, b), listOf(b.copyOf(), a.copyOf())))
    }

    @Test fun differentSignersDoNotMatch() {
        assertFalse(OrionPolicy.signersMatch(listOf(a), listOf(b)))
    }

    @Test fun anUnreadableSideNeverMatches() {
        assertFalse(OrionPolicy.signersMatch(emptyList(), listOf(a)))
        assertFalse(OrionPolicy.signersMatch(listOf(a), emptyList()))
        assertFalse(OrionPolicy.signersMatch(emptyList(), emptyList()))
    }

    @Test fun aSubsetOfSignersIsNotAMatch() {
        assertFalse(OrionPolicy.signersMatch(listOf(a, b), listOf(a)))
    }

    @Test fun fingerprintIsLowerCaseSha256() {
        val fp = OrionPolicy.certificateFingerprint("abc".toByteArray())
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", fp)
        assertEquals("ba7816bf", OrionPolicy.shortFingerprint("abc".toByteArray()))
    }
}
