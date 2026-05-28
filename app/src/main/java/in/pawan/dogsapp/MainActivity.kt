package `in`.pawan.dogsapp

import android.content.Intent
import android.net.Uri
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
import org.json.JSONException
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
        this.intent.data?.let { handleDeepLink(it) }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        this.intent.data?.let { handleDeepLink(it) }
    }

    private fun handleDeepLink(data: Uri) {
        Branch.getInstance().requestDeepLinkData(data, object : BranchReferralInitListener {
            override fun onInitFinished(referringParams: JSONObject?, error: BranchError?) {
                if (error == null) {
                    if (referringParams != null) {
                        try {
                            Log.d("BranchSDK_Testbed", "Deep Link Params: " + referringParams.toString(2))

                            Log.i("BRANCH SDK logs", referringParams.toString())
                            if (referringParams?.has("breed") == true) {
                                val action = MainFragmentDirections.actionMainFragmentToDogsDetailsFragment(
                                    breed = if (referringParams?.has("breed") == true) {
                                        referringParams?.getString("breed")
                                    } else ""
                                )

                                this@MainActivity.findNavController(R.id.nav_host_fragment).navigate(action)

                            }

                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    }
                } else {
                    Log.e(
                        "BranchSDK_Testbed",
                        "Deep Link Error: " + error.getMessage() + " (Code: " + error.getErrorCode() + ")"
                    )
                }
            }
        })
    }
}