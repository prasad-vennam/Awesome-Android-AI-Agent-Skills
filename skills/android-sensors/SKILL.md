---
name: android-sensors
description: "Use when reading device hardware sensors with SensorManager: accelerometer, gyroscope, rotation vector, step counter, significant motion, and ambient sensors. Covers registration lifecycle, sampling rates, background limits, coordinate systems, and manifest feature declarations."
category: hardware-form-factors
risk: low
source: community
date_added: "2026-12-08"
metadata:
  triggers:
    - "@sensors"
    - "sensor-manager"
    - "sensor-event-listener"
    - "accelerometer"
    - "gyroscope"
    - "step-counter"
    - "rotation-vector"
    - "significant-motion"
---

# Android Sensors 📡

Device sensors give your app motion, orientation, and environment data. The most common mistakes are leaving a listener registered when it is not needed, expecting events in the background, and assuming a sensor exists on every device. This skill covers the `SensorManager` API and the rules the platform enforces.

For the wider permission rules that apply to step counting and other activity data, see the [Permissions and Security skill](../android-security-hardened/SKILL.md). For Health Connect data, which is a separate API, see the [Health Connect skill](../android-health-connect/SKILL.md).

## ⚡ When to Use

- **Motion Input**: Reacting to shakes, tilts, or device rotation in a screen.
- **Orientation**: Reading the device pose for a camera, AR, or compass-style view.
- **Activity Data**: Counting steps or detecting motion events.
- **Sensor Availability**: Checking whether a device has a sensor before you use it.
- **Performance Review**: Auditing a listener that drains battery or fires too often.

## 🏗️ Core Rules / Pillars

### 1. Get the Sensor and Check It Exists

- **Pattern**: Get `SensorManager` from `getSystemService(Context.SENSOR_SERVICE)`. Call `getDefaultSensor(Sensor.TYPE_*)` and handle a null result.
- **Anti-Pattern**: Do not assume a sensor exists. `getDefaultSensor` returns null on devices without it, and a null `Sensor` passed to `registerListener` fails.
- **Implementation**:
  ```kotlin
  val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
  val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
  ```
- **Guiderail**: To list every sensor on the device, call `sensorManager.getSensorList(Sensor.TYPE_ALL)`.
- **Guiderail**: Declare the feature in the manifest. Use `required="false"` if the app still works without it:
  ```xml
  <uses-feature android:name="android.hardware.sensor.accelerometer" android:required="false" />
  ```

### 2. Register in the Foreground and Unregister

- **Pattern**: Register in `onResume` (or when the Compose screen is visible), and call `unregisterListener` in `onPause` or when the composable leaves the composition.
- **Anti-Pattern**: Do not leave a listener registered in the background. The system does not turn sensors off when the screen goes off, so the listener keeps draining battery.
- **Implementation**:
  ```kotlin
  class MotionActivity : ComponentActivity(), SensorEventListener {
      private lateinit var sensorManager: SensorManager
      private var accelerometer: Sensor? = null

      override fun onCreate(savedInstanceState: Bundle?) {
          super.onCreate(savedInstanceState)
          sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
          accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
      }

      override fun onResume() {
          super.onResume()
          accelerometer?.let {
              sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
          }
      }

      override fun onPause() {
          super.onPause()
          sensorManager.unregisterListener(this)
      }

      override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit

      override fun onSensorChanged(event: SensorEvent) {
          // Keep this short. Copy the values and hand them to a ViewModel or state holder.
      }
  }
  ```
- **Guiderail**: In Compose, use `DisposableEffect` to call `registerListener` and `unregisterListener`, so the listener stops when the composable leaves the composition.

### 3. Pick a Sampling Rate

- **Pattern**: Use `SENSOR_DELAY_NORMAL`, `SENSOR_DELAY_UI`, `SENSOR_DELAY_GAME`, or `SENSOR_DELAY_FASTEST`. Use `SENSOR_DELAY_UI` for screen updates, and `SENSOR_DELAY_GAME` for real-time input.
- **Guiderail**: The delay is a hint, not a guarantee. The system can deliver events faster or slower.
- **Guiderail**: To set an exact delay, pass microseconds to `registerListener`. This form is available from API 11.
- **Guiderail**: On API 31 and later, apps that target API 31 or later are capped at 200 Hz with `registerListener`. To go higher, declare `android.permission.HIGH_SAMPLING_RATE_SENSORS`. The cap clamps the rate, so check the gaps in `SensorEvent.timestamp` if the rate matters.

### 4. Know What Runs in the Background

- **Pattern**: Use the sensor from a foreground Activity, or from a foreground service that the user can see.
- **Anti-Pattern**: Do not expect events from a background app. On API 28 and later, background apps get no events from continuous sensors (such as the accelerometer or gyroscope), on-change sensors, or one-shot sensors.
- **Guiderail**: For a long-running task, such as a fitness session, run a foreground service with a visible notification. See the [Notifications skill](../android-notifications/SKILL.md) and the [Background Execution skill](../android-background-execution/SKILL.md).

### 5. Understand the Coordinate System

- **Rule**: The axes are fixed to the device. X points right, Y points up, and Z points out of the screen face. The axes do not swap when the screen rotates.
- **Guiderail**: To map readings to the screen, use `Display.getRotation()` with `SensorManager.remapCoordinateSystem()`.
- **Guiderail**: Filter the raw values before you use them. The official documentation shows a low-pass filter with `alpha = 0.8f` as an example only. Tune the value for your use case.

### 6. Pick the Right Sensor Type

- **Accelerometer** (`TYPE_ACCELEROMETER`): acceleration in m/s². It includes gravity.
- **Linear acceleration** (`TYPE_LINEAR_ACCELERATION`): acceleration without gravity.
- **Gravity** (`TYPE_GRAVITY`): the gravity vector.
- **Gyroscope** (`TYPE_GYROSCOPE`): rotation rate in rad/s.
- **Rotation vector** (`TYPE_ROTATION_VECTOR`): a unitless quaternion that gives device orientation. Prefer it to deriving orientation from raw accelerometer data.
- **Step counter** (`TYPE_STEP_COUNTER`): cumulative steps since boot. Needs `ACTIVITY_RECOGNITION` on API 29 and later.
- **Step detector** (`TYPE_STEP_DETECTOR`): one event per step. Also needs `ACTIVITY_RECOGNITION`.
- **Significant motion** (`TYPE_SIGNIFICANT_MOTION`): a one-shot trigger. Register it with `requestTriggerSensor(TriggerEventListener, sensor)`.
- **Ambient temperature** (`TYPE_AMBIENT_TEMPERATURE`): use this for room temperature. `TYPE_TEMPERATURE` is deprecated.
- **Orientation** (`TYPE_ORIENTATION`) is deprecated. Use `TYPE_ROTATION_VECTOR` with `SensorManager.getRotationMatrixFromVector()` and `SensorManager.getOrientation()`.

## 🚧 Critical Anti-Hallucination Guards

- **Trap**: `getDefaultSensor` returns null when the device does not have the sensor. Check it before you register.
- **Trap**: Do not expect events while the app is in the background. On API 28 and later, the system stops continuous, on-change, and one-shot sensor events for background apps.
- **Trap**: `onSensorChanged` runs on the main thread by default. Keep it short, and do not do I/O or heavy math inside it.
- **Trap**: The delay constants are hints. Use `SensorEvent.timestamp` to measure time between events.
- **Trap**: `TYPE_STEP_COUNTER` and `TYPE_STEP_DETECTOR` need `ACTIVITY_RECOGNITION` on API 29 and later. Request it at runtime before you register.
- **Trap**: On API 31 and later, rates above 200 Hz are clamped to 200 Hz unless the app declares `HIGH_SAMPLING_RATE_SENSORS`. Do not assume the requested rate was granted.
- **Trap**: `TYPE_ORIENTATION` and `TYPE_TEMPERATURE` are deprecated. Do not generate new code that uses them.
- **Trap**: Calling `unregisterListener(this)` in `onPause` unregisters every sensor for that listener. Use a separate listener object if different screens need different sensors.

## 🧪 Verification

- **Availability**: Run the app on a device without the sensor, such as an emulator with the sensor disabled. Confirm the app degrades without a crash.
- **Lifecycle**: Open the screen, press Home, and confirm `onSensorChanged` stops firing. Add a log line in `onSensorChanged` to make the check visible.
- **Rate**: On API 31 and later, register at a rate above 200 Hz without the permission. Confirm the `SensorEvent.timestamp` gaps show no more than about 200 Hz.
- **Emulator**: The Android Emulator supplies sensor values through the extended controls.

## 🔗 Related Resources

- [Sensors overview](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview)
- [Motion sensors](https://developer.android.com/develop/sensors-and-location/sensors/sensors_motion)
- [Position sensors](https://developer.android.com/develop/sensors-and-location/sensors/sensors_position)
- [Background Execution Skill](../android-background-execution/SKILL.md)
- [Jetpack Compose Skill](../android-jetpack-compose/SKILL.md)
- [Health Connect Skill](../android-health-connect/SKILL.md)
