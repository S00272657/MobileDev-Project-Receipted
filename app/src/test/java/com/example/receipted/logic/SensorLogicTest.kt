package com.example.receipted.logic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensorLogicTest {

    @Test
    fun isTooDark_dimRoom_isTrue() {
        assertTrue(SensorLogic.isTooDark(10f))
    }

    @Test
    fun isTooDark_exactlyAtLimit_isFalse() {
        assertFalse(SensorLogic.isTooDark(15f))
    }

    @Test
    fun isTooDark_office_isFalse() {
        assertFalse(SensorLogic.isTooDark(300f))
    }

    @Test
    fun isMoving_sameReading_isFalse() {
        val reading = floatArrayOf(0f, 9.8f, 0f)
        assertFalse(SensorLogic.isMoving(reading, reading))
    }

    @Test
    fun isMoving_tinyWobble_isFalse() {
        assertFalse(SensorLogic.isMoving(floatArrayOf(0f, 9.8f, 0f), floatArrayOf(0.1f, 9.9f, 0.1f)))
    }

    @Test
    fun isMoving_bigChange_isTrue() {
        assertTrue(SensorLogic.isMoving(floatArrayOf(0f, 9.8f, 0f), floatArrayOf(2f, 8f, 1f)))
    }

    @Test
    fun isSteady_halfSecondStill_isFalse() {
        assertFalse(SensorLogic.isSteady(lastMovementTime = 1000L, now = 1500L))
    }

    @Test
    fun isSteady_oneSecondStill_isTrue() {
        assertTrue(SensorLogic.isSteady(lastMovementTime = 1000L, now = 2000L))
    }
}
