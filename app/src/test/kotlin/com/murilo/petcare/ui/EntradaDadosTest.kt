package com.murilo.petcare.ui

import com.murilo.petcare.ui.common.amountToMoneyDigits
import com.murilo.petcare.ui.common.formatCents
import com.murilo.petcare.ui.common.formatMoneyDigits
import com.murilo.petcare.ui.common.isoToPickerMillis
import com.murilo.petcare.ui.common.moneyDigits
import com.murilo.petcare.ui.common.moneyDigitsToAmount
import com.murilo.petcare.ui.common.pickerMillisToIso
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class EntradaDadosTest {

    private val originalTz = TimeZone.getDefault()

    @After
    fun restoreTz() = TimeZone.setDefault(originalTz)

    @Test
    fun `data ISO ida e volta pelos millis UTC do picker`() {
        val millis = isoToPickerMillis("2026-07-04")
        assertEquals(1_783_123_200_000L, millis) // 2026-07-04T00:00:00Z
        assertEquals("2026-07-04", pickerMillisToIso(millis!!))
    }

    @Test
    fun `em UTC-4 o dia nao recua (millis UTC meia-noite)`() {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Manaus")) // UTC-4
        val millis = isoToPickerMillis("2026-07-04")!!
        // a conversão ingênua pelo fuso do aparelho daria o dia anterior...
        val ingenuo = Instant.ofEpochMilli(millis).atZone(TimeZone.getDefault().toZoneId()).toLocalDate().toString()
        assertEquals("2026-07-03", ingenuo)
        // ...e a nossa, não
        assertEquals("2026-07-04", pickerMillisToIso(millis))
    }

    @Test
    fun `data vazia ou invalida nao tem millis`() {
        assertNull(isoToPickerMillis(""))
        assertNull(isoToPickerMillis(null))
        assertNull(isoToPickerMillis("04/07/2026"))
        assertNull(isoToPickerMillis("2026-02-30"))
    }

    @Test
    fun `moeda vazio nao tem valor nem texto`() {
        assertEquals("", moneyDigits(""))
        assertEquals("", formatMoneyDigits(""))
        assertNull(moneyDigitsToAmount(""))
    }

    @Test
    fun `moeda digito 5 vira 0,05`() {
        assertEquals("0,05", formatMoneyDigits(moneyDigits("5")))
        assertEquals(0.05, moneyDigitsToAmount("5")!!, 0.0)
    }

    @Test
    fun `moeda com milhar`() {
        assertEquals("1.234,56", formatMoneyDigits("123456"))
        assertEquals("12.345.678,90", formatMoneyDigits("1234567890"))
        assertEquals("1.000,00", formatCents(100_000))
        assertEquals(1234.56, moneyDigitsToAmount("123456")!!, 0.0)
    }

    @Test
    fun `moeda ignora nao digitos, zeros a esquerda e limita o tamanho`() {
        assertEquals("123456", moneyDigits("R$ 1.234,56"))
        assertEquals("5", moneyDigits("0005"))
        assertEquals("", moneyDigits("000"))
        assertEquals(11, moneyDigits("9".repeat(30)).length)
    }

    @Test
    fun `valor existente volta para digitos da mascara`() {
        assertEquals("123456", amountToMoneyDigits(1234.56))
        assertEquals("1999", amountToMoneyDigits(19.99))
        assertEquals("", amountToMoneyDigits(0.0))
    }

    @Test
    fun `fuso ingenuo e o nosso diferem no caso testado`() {
        assertNotEquals("2026-07-03", pickerMillisToIso(1_783_123_200_000L))
    }
}
