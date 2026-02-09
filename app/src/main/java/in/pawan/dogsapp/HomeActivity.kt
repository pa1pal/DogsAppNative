package `in`.pawan.dogsapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.AndroidEntryPoint
import `in`.pawan.dogsapp.ui.main.MainFragmentDirections
import io.branch.referral.Branch
import io.branch.referral.Branch.BranchReferralInitListener


@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    companion object {
        const val TAG = "HomeActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("branch", "HomeActivity: onCreate")
        intent.putExtra("branch_force_new_session", true)
        setContentView(R.layout.activity_home)

        findViewById<android.widget.Button>(R.id.btnGoToMain).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

    }

    override fun onStart() {
        super.onStart()
        Log.d("branch", "HomeActivity: onStart")
//        Branch.sessionBuilder(this).withCallback(branchReferralInitListener).init()
    }

    override fun onResume() {
        super.onResume()
        Log.d("branch", "HomeActivity: onResume")
//        intent.putExtra("branch_force_new_session", true)
    }

    override fun onPause() {
        super.onPause()
        Log.d("branch", "HomeActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("branch", "HomeActivity: onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("branch", "HomeActivity: onDestroy")
    }

    private val branchReferralInitListener =
        BranchReferralInitListener { referringParams, error -> // do stuff with deep link data (nav to page, display content, etc)
            if (error == null) {
                Log.i("BRANCH SDK logs", referringParams.toString())

            } else {
                Log.e("Branch Init Config", "Error while initializing: " + error.message)
            }
        }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        Log.d("branch", "HomeActivity: onNewIntent")
        setIntent(intent)
        if (intent != null &&
            intent.hasExtra("branch_force_new_session") &&
            intent.getBooleanExtra("branch_force_new_session", false)) {
            Log.i("onNewIntent", "Branch SDK reinitialized");

//            Branch.sessionBuilder(this).withCallback(branchReferralInitListener).reInit()


        } else {
            Log.i("onNewIntent", "Intent is null");
        }
    }
}
