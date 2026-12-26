package com.example.numconverter

import java.math.BigInteger

/** Most digits shown after the point. Many fractions never end in another base. */
private const val FRACTION_DIGITS = 12

/** Rewrites [number], written in base [from], in base [to]. Works for whole numbers of any size. */
fun convert(number: String, from: Int, to: Int): String {
    if (from == to) return number
    val whole = number.substringBefore('.').ifEmpty { "0" }.toBigInteger(from)
    val fraction = number.substringAfter('.', "")
    val result = whole.toString(to).uppercase()
    if (fraction.isEmpty()) return result

    val radix = to.toBigInteger()
    val denominator = from.toBigInteger().pow(fraction.length)
    var numerator = fraction.toBigInteger(from)
    val digits = StringBuilder()
    while (numerator != BigInteger.ZERO && digits.length < FRACTION_DIGITS) {
        val (digit, rest) = (numerator * radix).divideAndRemainder(denominator)
        digits.append(digit.toString(to).uppercase())
        numerator = rest
    }
    val shown = digits.trimEnd('0')
    return if (shown.isEmpty()) result else "$result.$shown"
}
