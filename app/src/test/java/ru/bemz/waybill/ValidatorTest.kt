package ru.bemz.waybill

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ru.bemz.waybill.util.Validator

class ValidatorTest {

    @Test
    fun parse_acceptsCommaAndDot() {
        assertEquals(28.4, Validator.parse("28,4")!!, 0.0001)
        assertEquals(28.4, Validator.parse(" 28.4 ")!!, 0.0001)
        assertNull(Validator.parse(""))
        assertNull(Validator.parse("abc"))
    }

    @Test
    fun numberError_checksRange() {
        assertNull(Validator.numberError("84520", Validator.MAX_KM))
        assertEquals("Заполните поле", Validator.numberError("", Validator.MAX_KM))
        assertNull(Validator.numberError("", Validator.MAX_KM, required = false))
        assertEquals("Значение не может быть отрицательным", Validator.numberError("-5", Validator.MAX_LITRES))
        assertEquals("Слишком большое значение", Validator.numberError("99999999", Validator.MAX_KM))
        assertEquals("Введите число", Validator.numberError("12a", Validator.MAX_KM))
    }

    @Test
    fun loginError_requiresBothFields() {
        assertEquals("Введите логин", Validator.loginError(" ", "Disp123456"))
        assertEquals("Введите пароль", Validator.loginError("disp", ""))
        assertNull(Validator.loginError("disp", "Disp123456"))
    }
}
