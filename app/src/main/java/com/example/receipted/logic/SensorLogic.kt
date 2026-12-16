package com.example.receipted.logic

import kotlin.math.abs

object SensorLogic {

    // below this many lux counts as too dark to photograph a receipt (a dim room is about 10-50 lux)
    const val DARK_LUX = 15f

    // how much the accelerometer can change between two readings and still count as not moving
    private const val MOVEMENT_LIMIT = 0.6f

    // how long the phone has to be still before capture unlocks
    private const val STEADY_MILLIS = 1000L

    fun isTooDark(lux: Float): Boolean = lux < DARK_LUX

    // compares two accelerometer readings (x, y, z), a big change means the phone moved
    fun isMoving(previous: FloatArray, current: FloatArray): Boolean {
        val change = abs(current[0] - previous[0]) +
                abs(current[1] - previous[1]) +
                abs(current[2] - previous[2])
        return change > MOVEMENT_LIMIT
    }

    // steady means no movement for at least STEADY_MILLIS
    fun isSteady(lastMovementTime: Long, now: Long): Boolean = now - lastMovementTime >= STEADY_MILLIS
}