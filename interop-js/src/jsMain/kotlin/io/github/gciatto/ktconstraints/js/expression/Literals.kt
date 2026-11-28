package io.github.gciatto.ktconstraints.js.expression

import io.github.gciatto.ktconstraints.core.Rational
import io.github.gciatto.ktconstraints.core.integer.IntLiteral
import io.github.gciatto.ktconstraints.core.real.RealLiteral
import io.github.gciatto.ktconstraints.js.platform.integerOf
import io.github.gciatto.ktconstraints.js.platform.isIntegerText
import io.github.gciatto.ktconstraints.js.platform.isSafeInteger
import io.github.gciatto.ktconstraints.js.platform.rationalOf

/**
 * Exact constant whose sort follows its value: a bigint, a safe-integer number or an integer string is an integer;
 * a fractional number (read as the decimal it is written as) or a `p.d` or `p/q` string is a real. Two arguments make
 * the real [numerator] / [denominator], as [rational]. Numbers cannot tell `4.0` from `4`: use [real] for real ones.
 */
@JsExport
fun constant(
    numerator: Any,
    denominator: Any? = null,
): Any =
    when {
        denominator != null -> rational(numerator, denominator)
        jsTypeOf(numerator) == "bigint" || isSafeInteger(numerator) || isIntegerText(numerator) -> int(numerator)
        jsTypeOf(numerator) == "number" && (numerator as Double) % 1.0 == 0.0 ->
            throw IllegalArgumentException("Not a safe integer: $numerator; pass a bigint or a string")
        else -> real(numerator)
    }

/** Exact integer constant from a bigint, a safe-integer number or an integer string; anything else is rejected. */
@JsExport
fun int(value: Any): IntExpression = IntExpression(IntLiteral(integerOf(value)))

/**
 * Exact real constant from a number, read as the decimal it is written as (`0.1` is `1/10`), a bigint, or a string
 * `p`, `p/q` or `p.d`; other notations are rejected.
 */
@JsExport
fun real(value: Any): RealExpression = RealExpression(RealLiteral(rationalOf(value)))

/** Exact real constant [numerator] / [denominator], each read as by [real]; a zero denominator is rejected. */
@JsExport
fun rational(
    numerator: Any,
    denominator: Any? = null,
): RealExpression = RealExpression(RealLiteral(rationalOf(numerator) / (denominator?.let(::rationalOf) ?: Rational.ONE)))
