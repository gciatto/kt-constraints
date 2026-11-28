package io.github.gciatto.ktconstraints.js.expression
import io.github.gciatto.ktconstraints.core.real.RealExpr
import io.github.gciatto.ktconstraints.js.platform.rationalOf

/** Immutable exact linear real expression; constants come from [real], integers embed through [asRealExpression]. */
@JsExport
class RealExpression internal constructor(
    internal val expr: RealExpr,
) {
    /** Exact sum. */
    fun plus(other: RealExpression): RealExpression = RealExpression(expr + other.expr)

    /** Exact difference. */
    fun minus(other: RealExpression): RealExpression = RealExpression(expr - other.expr)

    /**
     * Scales by an exact constant, a number read as the decimal it is written as or a string `p`, `p/q` or `p.d`, as
     * by [real]; products stay linear.
     */
    fun scale(factor: Any): RealExpression = RealExpression(expr * rationalOf(factor))

    /** Exact negation. */
    fun negate(): RealExpression = RealExpression(-expr)

    /** Symbolic equality. */
    fun eq(other: RealExpression): BoolExpression = BoolExpression(expr eq other.expr)

    /** Symbolic disequality. */
    fun neq(other: RealExpression): BoolExpression = BoolExpression(expr neq other.expr)

    /** Symbolic strict ordering. */
    fun lt(other: RealExpression): BoolExpression = BoolExpression(expr lt other.expr)

    /** Symbolic non-strict ordering. */
    fun le(other: RealExpression): BoolExpression = BoolExpression(expr le other.expr)

    /** Symbolic reversed strict ordering. */
    fun gt(other: RealExpression): BoolExpression = BoolExpression(expr gt other.expr)

    /** Symbolic reversed non-strict ordering. */
    fun ge(other: RealExpression): BoolExpression = BoolExpression(expr ge other.expr)
}
