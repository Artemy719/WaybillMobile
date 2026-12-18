package ru.bemz.waybill

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.bemz.waybill.util.PasswordHasher

/** Модульные тесты хеширования паролей (PBKDF2, как в десктопной версии). */
class PasswordHasherTest {

    private val salt = "AAECAwQFBgcICQoLDA0ODw=="

    @Test
    fun hash_matchesReferenceValue() {
        assertEquals("hm50rqCxG5E3F3hfr5U2vW76aMytFRXAt2sHam2DFug=", PasswordHasher.hash("Disp123456", salt))
    }

    @Test
    fun verify_acceptsOnlyCorrectPassword() {
        val hash = PasswordHasher.hash("Disp123456", salt)
        assertTrue(PasswordHasher.verify("Disp123456", salt, hash))
        assertFalse(PasswordHasher.verify("Disp123457", salt, hash))
        assertFalse(PasswordHasher.verify("", salt, hash))
    }

    @Test
    fun newSalt_isRandom() {
        assertNotEquals(PasswordHasher.newSalt(), PasswordHasher.newSalt())
    }
}
