package com.campsitecommander2
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.campsitecommander2.databinding.ActivitySplashBinding
class SplashActivity : AppCompatActivity() {
    // Handler to post a delayed action (transition after 3 seconds)
    private val splashHandler = Handler(Looper.getMainLooper())
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
// View Binding — inflates activity_splash.xml
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
// ── Animations ──────────────────────────────────────────────────────
// Fade-in on the pine-tree logo
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.ivLogo.startAnimation(fadeIn)
// Slide-up on the title text
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        binding.tvAppTitle.startAnimation(slideUp)
// Sub-title / tagline fade
        val fadeInDelayed = AnimationUtils.loadAnimation(this, R.anim.fade_in_delayed)
        binding.tvTagline.startAnimation(fadeInDelayed)
// ── Navigation: jump to MainActivity after 3 000 ms ─────────────────
        splashHandler.postDelayed({
            val intent = Intent(this@SplashActivity, MainActivity::class.java)
            startActivity(intent)
// Smooth cross-fade transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish() // Remove SplashActivity from the back-stack
        }, SPLASH_DELAY_MS)
    }
    override fun onDestroy() {
        super.onDestroy()
// Cancel the pending callback if the activity is destroyed early
        splashHandler.removeCallbacksAndMessages(null)
    }
    companion object {
        private const val SPLASH_DELAY_MS = 3000L // 3 seconds
    }
}