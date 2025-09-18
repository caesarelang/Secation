package com.example.secation

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var gyroscopeSensor: Sensor? = null
    private var accelerometerSensor: Sensor? = null

    // TextViews untuk menampilkan data
    private lateinit var tvGyroX: TextView
    private lateinit var tvGyroY: TextView
    private lateinit var tvGyroZ: TextView
    private lateinit var tvGForce: TextView
    private lateinit var tvEstimateMag: TextView
    private lateinit var tvCalibrateStatus: TextView

    // Buttons
    private lateinit var btnCalibrate: Button
    private lateinit var btnReset: Button

    // Variabel untuk menyimpan data sensor
    private var gyroX = 0f
    private var gyroY = 0f
    private var gyroZ = 0f
    private var gForce = 0f
    private var gyroMagnitude = 0f // Renamed from estimateMag for clarity

    // Variabel untuk kalibrasi
    private var isCalibrating = false
    private var calibrationCount = 0
    private var calibrationSamples = 0
    private var gravityOffsetX = 0f
    private var gravityOffsetY = 0f
    private var gravityOffsetZ = 0f
    private var isCalibrated = false

    // Raw accelerometer values
    private var rawAccelX = 0f
    private var rawAccelY = 0f
    private var rawAccelZ = 0f

    private val calibrationDuration = 3000 // 3 detik
    private val calibrationSampleRate = 100 // 100ms per sample
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi views
        initViews()

        // Inisialisasi sensor manager
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        // Dapatkan sensor gyroscope dan accelerometer
        gyroscopeSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        accelerometerSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Cek apakah sensor tersedia
        if (gyroscopeSensor == null) {
            tvGyroX.text = "Gyroscope tidak tersedia"
        }

        if (accelerometerSensor == null) {
            tvGForce.text = "Accelerometer tidak tersedia"
        }
    }

    private fun initViews() {
        tvGyroX = findViewById(R.id.tv_gyro_x)
        tvGyroY = findViewById(R.id.tv_gyro_y)
        tvGyroZ = findViewById(R.id.tv_gyro_z)
        tvGForce = findViewById(R.id.tv_gforce)
        tvEstimateMag = findViewById(R.id.tv_estimate_mag)
        tvCalibrateStatus = findViewById(R.id.tv_calibrate_status)

        btnCalibrate = findViewById(R.id.btn_calibrate)
        btnReset = findViewById(R.id.btn_reset)

        // Set button listeners
        btnCalibrate.setOnClickListener {
            startCalibration()
        }

        btnReset.setOnClickListener {
            resetCalibration()
        }
    }

    override fun onResume() {
        super.onResume()

        // Daftarkan listener untuk sensor
        gyroscopeSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        accelerometerSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()

        // Batalkan registrasi listener
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            when (it.sensor.type) {
                Sensor.TYPE_GYROSCOPE -> {
                    // Update data gyroscope (dalam rad/s)
                    gyroX = it.values[0]
                    gyroY = it.values[1]
                    gyroZ = it.values[2]

                    // Hitung magnitude dari gyroscope (dalam rad/s)
                    gyroMagnitude = sqrt(gyroX * gyroX + gyroY * gyroY + gyroZ * gyroZ)

                    // Update tampilan
                    updateGyroscopeDisplay()
                }

                Sensor.TYPE_ACCELEROMETER -> {
                    // Simpan raw values (dalam m/s²)
                    rawAccelX = it.values[0]
                    rawAccelY = it.values[1]
                    rawAccelZ = it.values[2]

                    // Proses kalibrasi jika sedang berjalan
                    if (isCalibrating) {
                        processCalibrationSample()
                    }

                    // Hitung G-Force dengan atau tanpa kalibrasi
                    val x = if (isCalibrated) rawAccelX - gravityOffsetX else rawAccelX
                    val y = if (isCalibrated) rawAccelY - gravityOffsetY else rawAccelY
                    val z = if (isCalibrated) rawAccelZ - gravityOffsetZ else rawAccelZ

                    // Hitung magnitude acceleration dalam m/s²
                    val accelMagnitude = sqrt(x * x + y * y + z * z)

                    // Konversi ke G-Force (1G = 9.81 m/s²)
                    gForce = accelMagnitude / SensorManager.GRAVITY_EARTH

                    // Update tampilan G-Force
                    updateGForceDisplay()
                }
            }
        }
    }

    private fun startCalibration() {
        if (isCalibrating) return

        isCalibrating = true
        calibrationCount = 0
        calibrationSamples = 0
        gravityOffsetX = 0f
        gravityOffsetY = 0f
        gravityOffsetZ = 0f

        btnCalibrate.isEnabled = false
        btnReset.isEnabled = false

        Toast.makeText(this, "Kalibrasi dimulai! Jangan gerakkan perangkat selama 3 detik", Toast.LENGTH_SHORT).show()

        // Update status
        updateCalibrationStatus()

        // Mulai countdown kalibrasi
        startCalibrationCountdown()
    }

    private fun startCalibrationCountdown() {
        val totalSamples = calibrationDuration / calibrationSampleRate

        val countdownRunnable = object : Runnable {
            override fun run() {
                calibrationCount++
                updateCalibrationStatus()

                if (calibrationCount < totalSamples) {
                    handler.postDelayed(this, calibrationSampleRate.toLong())
                } else {
                    finishCalibration()
                }
            }
        }

        handler.post(countdownRunnable)
    }

    private fun processCalibrationSample() {
        if (isCalibrating) {
            gravityOffsetX += rawAccelX
            gravityOffsetY += rawAccelY
            gravityOffsetZ += rawAccelZ
            calibrationSamples++
        }
    }

    private fun finishCalibration() {
        if (calibrationSamples > 0) {
            // Hitung rata-rata offset gravitasi
            gravityOffsetX /= calibrationSamples
            gravityOffsetY /= calibrationSamples
            gravityOffsetZ /= calibrationSamples

            isCalibrated = true
            Toast.makeText(this, "Kalibrasi selesai! Gravitasi telah dikompensasi", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Kalibrasi gagal! Tidak ada data yang dikumpulkan", Toast.LENGTH_SHORT).show()
        }

        isCalibrating = false
        btnCalibrate.isEnabled = true
        btnReset.isEnabled = true

        updateCalibrationStatus()
    }

    private fun resetCalibration() {
        isCalibrated = false
        gravityOffsetX = 0f
        gravityOffsetY = 0f
        gravityOffsetZ = 0f

        Toast.makeText(this, "Kalibrasi direset! Gravitasi dikembalikan", Toast.LENGTH_SHORT).show()
        updateCalibrationStatus()
    }

    private fun updateCalibrationStatus() {
        when {
            isCalibrating -> {
                val progress = (calibrationCount * 100) / (calibrationDuration / calibrationSampleRate)
                tvCalibrateStatus.text = "Kalibrasi: $progress%"
            }
            isCalibrated -> {
                tvCalibrateStatus.text = "Status: Terkalibrasi ✓"
            }
            else -> {
                tvCalibrateStatus.text = "Status: Tidak Terkalibrasi"
            }
        }
    }

    private fun calculateEarthquakeMagnitude(gForce: Float): Float {
        // Konversi G-Force ke cm/s² (1g = 981 cm/s²)
        val accelerationCmPerSec2 = gForce * 981f

        // Rumus empiris untuk estimasi magnitudo gempa berdasarkan PGA
        // Menggunakan rumus: M = log10(PGA) + 3.0
        // Dimana PGA dalam cm/s²

        // Untuk nilai yang sangat kecil, set minimum threshold
        val minAcceleration = 0.1f // cm/s²
        val effectiveAcceleration = maxOf(accelerationCmPerSec2, minAcceleration)

        // Hitung magnitudo
        val magnitude = kotlin.math.log10(effectiveAcceleration) + 3.0f

        // Batasi magnitudo dalam range yang masuk akal (0.0 - 10.0)
        return maxOf(0.0f, minOf(magnitude, 10.0f))
    }

    private fun updateGyroscopeDisplay() {
        // Unit yang benar untuk gyroscope adalah rad/s
        tvGyroX.text = "X: ${String.format("%.3f", gyroX)} rad/s"
        tvGyroY.text = "Y: ${String.format("%.3f", gyroY)} rad/s"
        tvGyroZ.text = "Z: ${String.format("%.3f", gyroZ)} rad/s"

        // Hitung dan tampilkan estimasi magnitudo gempa
        val earthquakeMagnitude = calculateEarthquakeMagnitude(gForce)
        tvEstimateMag.text = "${String.format("%.2f", earthquakeMagnitude)} M"
    }

    // Fungsi tambahan untuk interpretasi magnitudo
    private fun getMagnitudeDescription(magnitude: Float): String {
        return when {
            magnitude < 2.0f -> "Micro"
            magnitude < 3.0f -> "Minor"
            magnitude < 4.0f -> "Light"
            magnitude < 5.0f -> "Moderate"
            magnitude < 6.0f -> "Strong"
            magnitude < 7.0f -> "Major"
            magnitude < 8.0f -> "Great"
            else -> "Extreme"
        }
    }

    private fun updateGForceDisplay() {
        val statusText = if (isCalibrated) " (Cal)" else ""
        tvGForce.text = "${String.format("%.3f", gForce)} g$statusText"
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Tidak digunakan dalam implementasi ini
    }
}