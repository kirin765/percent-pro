package com.kiwan.percentpro

import org.junit.Assert.assertEquals
import org.junit.Test

class PercentEngineTest {

    private val eps = 1e-9

    @Test
    fun discount_computesFinalAndSaved() {
        val d = PercentEngine.discount(10000.0, 30.0)
        assertEquals(3000.0, d.saved, eps)
        assertEquals(7000.0, d.finalPrice, eps)
    }

    @Test
    fun discount_zeroPercentIsNoChange() {
        val d = PercentEngine.discount(5000.0, 0.0)
        assertEquals(0.0, d.saved, eps)
        assertEquals(5000.0, d.finalPrice, eps)
    }

    @Test
    fun percentOf_basic() {
        assertEquals(25.0, PercentEngine.percentOf(50.0, 200.0), eps)
    }

    @Test
    fun percentOf_zeroWholeIsZero() {
        assertEquals(0.0, PercentEngine.percentOf(10.0, 0.0), eps)
    }

    @Test
    fun changeRate_increaseIsPositive() {
        assertEquals(50.0, PercentEngine.changeRate(100.0, 150.0), eps)
    }

    @Test
    fun changeRate_decreaseIsNegative() {
        assertEquals(-20.0, PercentEngine.changeRate(100.0, 80.0), eps)
    }

    @Test
    fun changeRate_zeroFromIsZero() {
        assertEquals(0.0, PercentEngine.changeRate(0.0, 80.0), eps)
    }

    @Test
    fun addVat_addsTenPercent() {
        val v = PercentEngine.addVat(10000.0)
        assertEquals(10000.0, v.net, eps)
        assertEquals(1000.0, v.vat, eps)
        assertEquals(11000.0, v.gross, eps)
    }

    @Test
    fun removeVat_splitsTenPercent() {
        val v = PercentEngine.removeVat(11000.0)
        assertEquals(10000.0, v.net, eps)
        assertEquals(1000.0, v.vat, eps)
        assertEquals(11000.0, v.gross, eps)
    }

    @Test
    fun addThenRemoveVat_roundTrips() {
        val gross = PercentEngine.addVat(7777.0).gross
        assertEquals(7777.0, PercentEngine.removeVat(gross).net, 1e-6)
    }
}
