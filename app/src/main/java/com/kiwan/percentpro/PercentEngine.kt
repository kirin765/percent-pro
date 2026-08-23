package com.kiwan.percentpro

/** Pure percentage / discount / VAT math, no Android dependency so it is unit-testable. */
object PercentEngine {

    data class Discount(val finalPrice: Double, val saved: Double)

    /** Discounted price and amount saved for a list price and discount percent. */
    fun discount(listPrice: Double, percentOff: Double): Discount {
        val saved = listPrice * percentOff / 100.0
        return Discount(listPrice - saved, saved)
    }

    /** part is what percent of whole. Returns 0 when whole is 0. */
    fun percentOf(part: Double, whole: Double): Double =
        if (whole == 0.0) 0.0 else part / whole * 100.0

    /** Percent change from [from] to [to]; positive = increase. Returns 0 when from is 0. */
    fun changeRate(from: Double, to: Double): Double =
        if (from == 0.0) 0.0 else (to - from) / from * 100.0

    data class Vat(val net: Double, val vat: Double, val gross: Double)

    /** Treat [amount] as VAT-exclusive (net): add [rate]% on top. */
    fun addVat(amount: Double, rate: Double = 10.0): Vat {
        val vat = amount * rate / 100.0
        return Vat(amount, vat, amount + vat)
    }

    /** Treat [amount] as VAT-inclusive (gross): split out the net and VAT. */
    fun removeVat(amount: Double, rate: Double = 10.0): Vat {
        val net = amount / (1.0 + rate / 100.0)
        return Vat(net, amount - net, amount)
    }
}
