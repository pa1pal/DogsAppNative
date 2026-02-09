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
class MainActivity : AppCompatActivity() {

    private lateinit var analytics: FirebaseAnalytics

    companion object {
        const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("branch", "MainActivity: onCreate")

        setContentView(R.layout.activity_main)

        findViewById<android.widget.Button>(R.id.btnRestart).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }

    }

    override fun onStart() {
        super.onStart()
        Log.d("branch", "MainActivity: onStart")

        Log.e("branch params", Branch.getInstance().latestReferringParams.toString())
        Log.i("BranchSDK", "onStart call");

//        Branch.sessionBuilder(this).withCallback(branchReferralInitListener).init()
    }

    override fun onResume() {
        super.onResume()
        Log.d("branch", "MainActivity: onResume")
//        intent.putExtra("branch_force_new_session", true)
    }

    override fun onPause() {
        super.onPause()
        Log.d("branch", "MainActivity: onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("branch", "MainActivity: onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("branch", "MainActivity: onDestroy")
    }

    private val branchReferralInitListener =
        BranchReferralInitListener { referringParams, error -> // do stuff with deep link data (nav to page, display content, etc)
            if (error == null) {
                    Log.i("BRANCH SDK logs", referringParams.toString())
                    if (referringParams?.has("breed") == true) {
                        val action = MainFragmentDirections.actionMainFragmentToDogsDetailsFragment(
                            breed = if (referringParams?.has("breed") == true) {
                                referringParams?.getString("breed")
                            } else ""
                        )

                        this.findNavController(R.id.nav_host_fragment).navigate(action)

                    }
            } else {
                Log.e("Branch Init Config", "Error while initializing: " + error.message)
                if (error.message?.contains("Warning. Session initialization already happened") == true) {
                    intent.putExtra("branch_force_new_session", true)
//                    val reInit = Branch.sessionBuilder(this@MainActivity)
//                        .withCallback(branchReferralInitListener).reInit()
//
//

                }
            }
        }

    override fun onNewIntent(intent: Intent?) {

        super.onNewIntent(intent)
        Log.d("branch", "MainActivity: onNewIntent")
        setIntent(intent)

//        intent.putExtras("branch_force_new_session", true)


        Log.d("BranchSDK", "onnewintent call");
//        Branch.sessionBuilder(this).withCallback(branchReferralInitListener).reInit()

        if (intent != null &&
            intent.hasExtra("branch_force_new_session") &&
            intent.getBooleanExtra("branch_force_new_session", false)) {
            Log.i("onNewIntent", "Branch SDK reinitialized");

        } else {
            Log.i("onNewIntent", "Intent is null");
        }
    }
}