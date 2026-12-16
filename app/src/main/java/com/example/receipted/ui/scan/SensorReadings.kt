package com.example.receipted.ui.scan

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.receipted.logic.SensorLogic

// what the two sensors are saying right now
data class SensorReadings(
    val hasLightSensor: Boolean = false,
    val hasAccelerometer: Boolean = false,
    val lightLevel: Float? = null,      // null until the first reading comes in
    val isSteady: Boolean = false
)

// listens to the light sensor and accelerometer and gives back the latest readings.
// sensors switch on when the screen resumes and off when it pauses, to save battery
@Composable
fun rememberSensorReadings(): SensorReadings {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var readings by remember { mutableStateOf(SensorReadings()) }

    DisposableEffect(lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

        // null means this device doesn't have that sensor
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        readings = readings.copy(
            hasLightSensor = lightSensor != null,
            hasAccelerometer = accelerometer != null
        )

        // kept between accelerometer readings to tell if the phone moved
        var lastValues: FloatArray? = null
        var lastMovementTime = System.currentTimeMillis()

        // one listener for both sensors, android calls onSensorChanged with each new reading
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // check which sensor sent the reading
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> {
                        readings = readings.copy(lightLevel = event.values[0])
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        val current = event.values.copyOf()
                        val previous = lastValues
                        if (previous != null && SensorLogic.isMoving(previous, current)) {
                            lastMovementTime = System.currentTimeMillis()
                        }
                        lastValues = current

                        // only update the screen when steady actually changes
                        val steady = SensorLogic.isSteady(lastMovementTime, System.currentTimeMillis())
                        if (steady != readings.isSteady) {
                            readings = readings.copy(isSteady = steady)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                // not needed - sensorEventListener is an event with 2 func, both need to be written
            }
        }

        // switch the sensors on when the screen is showing, off when it isn't
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (lightSensor != null) {
                    sensorManager.registerListener(
                        listener,
                        lightSensor,
                        SensorManager.SENSOR_DELAY_UI
                    )
                }
                if (accelerometer != null) {
                    sensorManager.registerListener(
                        listener,
                        accelerometer,
                        SensorManager.SENSOR_DELAY_UI
                    )
                }
            }
            if (event == Lifecycle.Event.ON_PAUSE) {
                sensorManager.unregisterListener(listener)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        // runs when the scan screen is closed, stop listening for good
        onDispose {
            sensorManager.unregisterListener(listener)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return readings
}