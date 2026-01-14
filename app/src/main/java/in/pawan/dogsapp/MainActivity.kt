package `in`.pawan.dogsapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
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

        setContentView(R.layout.activity_main)
    }

    override fun onStart() {
        super.onStart()
        Branch.sessionBuilder(this).withCallback(branchReferralInitListener).withData(this.intent.data).init()
    }

    private val branchReferralInitListener =
        BranchReferralInitListener { referringParams, error ->
            if (error == null) {
                Log.i("BRANCH SDK logs", referringParams.toString())
                if (referringParams?.has("breed") == true) {
                    val action = MainFragmentDirections.actionMainFragmentToDogsDetailsFragment(
                        breed = referringParams.getString("breed") ?: ""
                    )

                    val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
                    navHostFragment.navController.navigate(action)
                }
            } else {
                Log.e("Branch Init Config", "Error while initializing: " + error.message)
            }
        }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent != null) {
            Log.i("onNewIntent", "Branch SDK reinitialized")
            Branch.sessionBuilder(this).withCallback(branchReferralInitListener).reInit()
        }
    }
}