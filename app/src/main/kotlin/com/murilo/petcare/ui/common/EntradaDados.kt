package com.murilo.petcare.ui.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/*
 * Funções puras da entrada de dados (DateField e máscara de moeda). Ficam fora
 * do Compose para serem testadas na JVM.
 */

/**
 * Data ISO → millis UTC à meia-noite, que é o que o DatePicker do Material 3
 * usa (ele trabalha sempre em UTC). Inválida ou vazia → null.
 */
fun isoToPickerMillis(iso: String?): Long? =
    iso?.takeIf { it.isNotBlank() }
        ?.let { runCatching { LocalDate.parse(it.trim()) }.getOrNull() }
        ?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()

/** Millis UTC do DatePicker → "yyyy-MM-dd". Nunca use o fuso do aparelho aqui. */
fun pickerMillisToIso(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

private const val MAX_MONEY_DIGITS = 11

/** Mantém só os dígitos, sem zeros à esquerda e com teto de tamanho. */
fun moneyDigits(input: String): String =
    input.filter { it in '0'..'9' }.trimStart('0').take(MAX_MONEY_DIGITS)

/** Dígitos → centavos ("5" = 5 centavos; vazio = 0). */
fun digitsToCents(digits: String): Long = digits.toLongOrNull() ?: 0L

/** Centavos → "1.234,56". */
fun formatCents(cents: Long): String {
    val reais = (cents / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    return "$reais,${(cents % 100).toString().padStart(2, '0')}"
}

/** Dígitos → texto exibido ("" quando vazio, para o rótulo/placeholder aparecer). */
fun formatMoneyDigits(digits: String): String =
    if (digits.isEmpty()) "" else formatCents(digitsToCents(digits))

/** Dígitos → valor que a API recebe (Double, como antes); vazio → null. */
fun moneyDigitsToAmount(digits: String): Double? =
    if (digits.isEmpty()) null else digitsToCents(digits) / 100.0

/** Valor existente (ex.: edição) → dígitos da máscara. */
fun amountToMoneyDigits(amount: Double): String =
    moneyDigits(Math.round(amount * 100).toString())
