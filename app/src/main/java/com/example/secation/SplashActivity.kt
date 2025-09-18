package com.example.secation

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import kotlin.random.Random

class SplashActivity : AppCompatActivity() {

    private lateinit var gyroscopeContainer: RelativeLayout
    private lateinit var ringOuter: View
    private lateinit var ringMiddle: View
    private lateinit var ringInner: View
    private lateinit var centerDot: View
    private lateinit var glowEffect: View
    private lateinit var appTitle: TextView
    private lateinit var appSubtitle: TextView
    private lateinit var loadingContainer: LinearLayout
    private lateinit var loadingText: TextView
    private lateinit var loadingProgress: View
    private lateinit var versionInfo: TextView
    private lateinit var particlesContainer: LinearLayout

    private val handler = Handler(Looper.getMainLooper())
    private var loadingAnimator: ValueAnimator? = null

    private val loadingMessages = arrayOf(
        "Preparing Secation System...",
        "Initializing sensors...",
        "Loading interface...",
        "Ready to launch!"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        initViews()
        startAnimations()
        startLoadingSequence()
    }

    private fun initViews() {
        gyroscopeContainer = findViewById(R.id.gyroscope_container)
        ringOuter = findViewById(R.id.ring_outer)
        ringMiddle = findViewById(R.id.ring_middle)
        ringInner = findViewById(R.id.ring_inner)
        centerDot = findViewById(R.id.center_dot)
        glowEffect = findViewById(R.id.glow_effect)
        appTitle = findViewById(R.id.app_title)
        appSubtitle = findViewById(R.id.app_subtitle)
        loadingContainer = findViewById(R.id.loading_container)
        loadingText = findViewById(R.id.loading_text)
        loadingProgress = findViewById(R.id.loading_progress)
        versionInfo = findViewById(R.id.version_info)
        particlesContainer = findViewById(R.id.particles_container)
    }

    private fun startAnimations() {
        // Float animation for gyroscope container
        startFloatAnimation()

        // Rotation animations for rings
        startRingRotations()

        // Pulse animation for center dot
        startPulseAnimation()

        // Glow effect animation
        startGlowAnimation()

        // Fade in animations for text elements
        startFadeInAnimations()

        // Create floating particles
        createParticles()
    }

    private fun startFloatAnimation() {
        val floatAnimator = ObjectAnimator.ofFloat(gyroscopeContainer, "translationY", 0f, -20f)
        floatAnimator.duration = 3000
        floatAnimator.repeatCount = ObjectAnimator.INFINITE
        floatAnimator.repeatMode = ObjectAnimator.REVERSE
        floatAnimator.interpolator = AccelerateDecelerateInterpolator()
        floatAnimator.start()
    }

    private fun startRingRotations() {
        // Outer ring - clockwise
        val outerRotation = ObjectAnimator.ofFloat(ringOuter, "rotation", 0f, 360f)
        outerRotation.duration = 4000
        outerRotation.repeatCount = ObjectAnimator.INFINITE
        outerRotation.interpolator = LinearInterpolator()
        outerRotation.start()

        // Middle ring - counter-clockwise
        val middleRotation = ObjectAnimator.ofFloat(ringMiddle, "rotation", 360f, 0f)
        middleRotation.duration = 3000
        middleRotation.repeatCount = ObjectAnimator.INFINITE
        middleRotation.interpolator = LinearInterpolator()
        middleRotation.start()

        // Inner ring - clockwise fast
        val innerRotation = ObjectAnimator.ofFloat(ringInner, "rotation", 0f, 360f)
        innerRotation.duration = 2000
        innerRotation.repeatCount = ObjectAnimator.INFINITE
        innerRotation.interpolator = LinearInterpolator()
        innerRotation.start()
    }

    private fun startPulseAnimation() {
        val pulseX = ObjectAnimator.ofFloat(centerDot, "scaleX", 1f, 1.2f)
        val pulseY = ObjectAnimator.ofFloat(centerDot, "scaleY", 1f, 1.2f)

        // Set repeat untuk masing-masing animator
        pulseX.repeatCount = ValueAnimator.INFINITE
        pulseX.repeatMode = ValueAnimator.REVERSE

        pulseY.repeatCount = ValueAnimator.INFINITE
        pulseY.repeatMode = ValueAnimator.REVERSE

        val pulseSet = AnimatorSet()
        pulseSet.playTogether(pulseX, pulseY)
        pulseSet.duration = 2000
        pulseSet.interpolator = AccelerateDecelerateInterpolator()
        pulseSet.start()
    }

    private fun startGlowAnimation() {
        val glowScaleX = ObjectAnimator.ofFloat(glowEffect, "scaleX", 1f, 1.2f)
        val glowScaleY = ObjectAnimator.ofFloat(glowEffect, "scaleY", 1f, 1.2f)
        val glowAlpha = ObjectAnimator.ofFloat(glowEffect, "alpha", 0.5f, 0.8f)

        // Set repeat untuk masing-masing animator
        glowScaleX.repeatCount = ValueAnimator.INFINITE
        glowScaleX.repeatMode = ValueAnimator.REVERSE

        glowScaleY.repeatCount = ValueAnimator.INFINITE
        glowScaleY.repeatMode = ValueAnimator.REVERSE

        glowAlpha.repeatCount = ValueAnimator.INFINITE
        glowAlpha.repeatMode = ValueAnimator.REVERSE

        val glowSet = AnimatorSet()
        glowSet.playTogether(glowScaleX, glowScaleY, glowAlpha)
        glowSet.duration = 3000
        glowSet.interpolator = AccelerateDecelerateInterpolator()
        glowSet.start()
    }

    private fun startFadeInAnimations() {
        // Title animation
        animateFadeInUp(appTitle, 500)

        // Subtitle animation
        animateFadeInUp(appSubtitle, 800)

        // Loading container animation
        animateFadeInUp(loadingContainer, 1200)

        // Version info animation
        animateFadeInUp(versionInfo, 1500)
    }

    private fun animateFadeInUp(view: View, delay: Long) {
        view.translationY = 30f
        view.alpha = 0f

        val fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)
        val slideUp = ObjectAnimator.ofFloat(view, "translationY", 30f, 0f)

        val animSet = AnimatorSet()
        animSet.playTogether(fadeIn, slideUp)
        animSet.duration = 1000
        animSet.startDelay = delay
        animSet.interpolator = AccelerateDecelerateInterpolator()
        animSet.start()
    }

    private fun createParticles() {
        val particleCount = 15

        for (i in 0 until particleCount) {
            val particle = View(this)
            particle.setBackgroundResource(R.drawable.particle)

            val layoutParams = RelativeLayout.LayoutParams(
                resources.getDimensionPixelSize(R.dimen.particle_size),
                resources.getDimensionPixelSize(R.dimen.particle_size)
            )

            particle.layoutParams = layoutParams
            particle.x = Random.nextFloat() * resources.displayMetrics.widthPixels
            particle.y = resources.displayMetrics.heightPixels.toFloat()

            particlesContainer.addView(particle)

            // Animate particle floating up
            animateParticle(particle, (Random.nextFloat() * 3000 + 5000).toLong())
        }
    }

    private fun animateParticle(particle: View, duration: Long) {
        val startY = resources.displayMetrics.heightPixels.toFloat()
        val endY = -100f

        val moveUp = ObjectAnimator.ofFloat(particle, "translationY", startY, endY)
        val rotate = ObjectAnimator.ofFloat(particle, "rotation", 0f, 360f)
        val fade = ObjectAnimator.ofFloat(particle, "alpha", 0f, 1f, 1f, 0f)

        val animSet = AnimatorSet()
        animSet.playTogether(moveUp, rotate, fade)
        animSet.duration = duration
        animSet.startDelay = Random.nextLong(8000)
        animSet.interpolator = LinearInterpolator()

        animSet.start()

        // Repeat animation
        handler.postDelayed({
            if (!isFinishing) {
                animateParticle(particle, duration)
            }
        }, duration + Random.nextLong(2000))
    }

    private fun startLoadingSequence() {
        // Start loading progress bar animation
        startLoadingBarAnimation()

        // Change loading messages
        var currentMessage = 0
        val messageInterval = 1500L

        val messageRunnable = object : Runnable {
            override fun run() {
                if (currentMessage < loadingMessages.size) {
                    loadingText.text = loadingMessages[currentMessage]

                    // Blink animation for loading text
                    val blinkAnimator = ObjectAnimator.ofFloat(loadingText, "alpha", 1f, 0.5f)
                    blinkAnimator.duration = 1500
                    blinkAnimator.repeatCount = ObjectAnimator.INFINITE
                    blinkAnimator.repeatMode = ObjectAnimator.REVERSE
                    blinkAnimator.start()

                    currentMessage++

                    if (currentMessage < loadingMessages.size) {
                        handler.postDelayed(this, messageInterval)
                    } else {
                        // Final message and transition
                        handler.postDelayed({
                            loadingText.text = "Launching..."
                            handler.postDelayed({
                                finishSplash()
                            }, 1000)
                        }, 1000)
                    }
                }
            }
        }

        handler.postDelayed(messageRunnable, messageInterval)
    }

    private fun startLoadingBarAnimation() {
        loadingAnimator = ValueAnimator.ofInt(0, 200)
        loadingAnimator?.duration = 6000
        loadingAnimator?.interpolator = AccelerateDecelerateInterpolator()

        loadingAnimator?.addUpdateListener { animator ->
            val progress = animator.animatedValue as Int
            val layoutParams = loadingProgress.layoutParams
            layoutParams.width = progress * resources.displayMetrics.density.toInt()
            loadingProgress.layoutParams = layoutParams
        }

        loadingAnimator?.start()
    }

    private fun finishSplash() {
        // Fade out animation
        val fadeOut = ObjectAnimator.ofFloat(findViewById<View>(android.R.id.content), "alpha", 1f, 0f)
        val scaleDown = ObjectAnimator.ofFloat(findViewById<View>(android.R.id.content), "scaleX", 1f, 0.9f)
        val scaleDownY = ObjectAnimator.ofFloat(findViewById<View>(android.R.id.content), "scaleY", 1f, 0.9f)

        val exitAnimSet = AnimatorSet()
        exitAnimSet.playTogether(fadeOut, scaleDown, scaleDownY)
        exitAnimSet.duration = 800
        exitAnimSet.interpolator = AccelerateDecelerateInterpolator()

        exitAnimSet.start()

        // Launch main activity
        handler.postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 800)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        loadingAnimator?.cancel()
    }
}