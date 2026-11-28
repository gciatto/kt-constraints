@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.gciatto.ktconstraints.js.platform
import io.github.gciatto.ktconstraints.core.Rational
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.promise
import org.gciatto.kt.math.BigInteger
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsBigInt
import kotlin.js.Promise

internal fun BigInteger.toBigInt(): JsBigInt = bigInt(toString()).unsafeCast<JsBigInt>()

internal fun JsBigInt.toBigInteger(): BigInteger = BigInteger.of(toString())

private val bigInt: dynamic = js("BigInt")

private const val MAX_SAFE_INTEGER = 9007199254740991.0
private val INTEGER_TEXT = Regex("-?[0-9]+")

/** Whether [value] is a JS number holding an integer that every double represents exactly. */
internal fun isSafeInteger(value: Any?): Boolean =
    jsTypeOf(value) == "number" && (value as Double).let { it % 1.0 == 0.0 && it >= -MAX_SAFE_INTEGER && it <= MAX_SAFE_INTEGER }

/** Whether [value] is a string in integer notation. */
internal fun isIntegerText(value: Any?): Boolean = value is String && INTEGER_TEXT.matches(value)

/** Reads a bigint, a safe-integer number or an integer string exactly; anything else is rejected. */
internal fun integerOf(value: Any?): BigInteger =
    when {
        jsTypeOf(value) == "bigint" -> value.unsafeCast<JsBigInt>().toBigInteger()
        isSafeInteger(value) -> BigInteger.of((value as Double).toLong())
        isIntegerText(value) -> BigInteger.of(value as String)
        jsTypeOf(value) == "number" -> throw IllegalArgumentException("Not a safe integer: $value; pass a bigint or a string")
        else -> throw IllegalArgumentException("Not an integer: $value")
    }

/**
 * Reads a bigint, a number as the decimal it is written as (`0.1` is `1/10`), or a string `p`, `p/q` or `p.d` exactly;
 * anything else is rejected.
 */
internal fun rationalOf(value: Any?): Rational =
    when (jsTypeOf(value)) {
        "bigint" -> Rational.of(value.unsafeCast<JsBigInt>().toBigInteger())
        "number" -> Rational.of(value as Double)
        "string" -> Rational.parse(value as String)
        else -> throw IllegalArgumentException("Not a number: $value")
    }

/** Runs [block] in this scope; aborting [signal] cancels it and rejects the returned promise. */
internal fun <T> CoroutineScope.cancellable(
    signal: AbortSignal?,
    block: suspend () -> T,
): Promise<T> {
    val work = async { block() }
    signal?.let { if (it.aborted) work.cancel() else it.addEventListener("abort") { work.cancel() } }
    return promise { work.await() }
}
