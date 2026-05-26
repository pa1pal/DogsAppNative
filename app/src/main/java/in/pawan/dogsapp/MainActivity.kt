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
import io.branch.referral.BranchError
import io.branch.referral.ServerRequestGetLATD
import io.branch.referral.ServerRequestGetLATD.BranchLastAttributedTouchDataListener
import org.json.JSONObject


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


        val sharedPreferences = getSharedPreferences("BranchPrefs", MODE_PRIVATE)
        val hasOpenedBefore = sharedPreferences.getString("branchAppOpenedBefore", null)
        Log.i("Branch", "hasOpenedBefore retrieved from SharedPreferences: $hasOpenedBefore")

        if (hasOpenedBefore == null) {
            sharedPreferences.edit().putString("branchAppOpenedBefore", "true").apply()
            Log.i("Branch", "First app open detected. Skipping Branch identity setup.")
        } else {
            val identitySet = sharedPreferences.getString("branchIdentitySet", null)
            Log.i("Branch", "identitySet retrieved from SharedPreferences: $identitySet")

            if (identitySet == null) {
                Log.i("Branch", "Identity not set. Setting Branch identity to user123...")
                Branch.getInstance().setIdentity("user123")
                sharedPreferences.edit().putString("branchIdentitySet", "true").apply()
                Log.i("Branch", "Identity set successfully and saved to SharedPreferences.")
            } else {
                Log.i("Branch", "Identity was already set.")
            }
        }


        Branch.sessionBuilder(null).withCallback(branchReferralInitListener).withData(this.intent.data).init()
        Log.e("branch params", Branch.getInstance().latestReferringParams.toString())

//        Branch.getInstance().getLastAttributedTouchData(
//            ServerRequestGetLATD.BranchLastAttributedTouchDataListener { jsonObject, error ->
//                if (error == null) {
//                    Log.i("BRANCH LATD", "Last Attributed Touch Data:")
//                    jsonObject?.keys()?.forEach { key ->
//                        val value = jsonObject.get(key)
//                        Log.i("BRANCH LATD", "Key: $key, Value: $value")
//                    }
//                } else {
//                    Log.e("BRANCH LATD", "Error getting LATD: ${error.message}")
//                }
//            }
//        )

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
            }



        }

    override fun onNewIntent(intent: Intent?) {

        super.onNewIntent(intent)
        setIntent(intent)

//        intent.putExtras("branch_force_new_session", true)

        if (intent != null &&
            intent.hasExtra("branch_force_new_session") &&
            intent.getBooleanExtra("branch_force_new_session", false)) {
            Log.i("onNewIntent", "Branch SDK reinitialized");
            Branch.sessionBuilder(null).withCallback(branchReferralInitListener).reInit();
        } else {
            Log.i("onNewIntent", "Intent is null");
        }
    }
}