package `in`.pawan.dogsapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import `in`.pawan.dogsapp.ui.main.MainFragmentDirections
import io.branch.referral.Branch
import io.branch.referral.Branch.BranchReferralInitListener

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("branch", "SplashActivity: onCreate")
        setContentView(R.layout.activity_splash)


        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish()
        }, 3000)
    }

    override fun onStart() {
        super.onStart()
        Log.d("branch", "SplashActivity: onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("branch", "SplashActivity: onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("branch", "SplashActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("branch", "SplashActivity: onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("branch", "SplashActivity: onDestroy")
    }

}
