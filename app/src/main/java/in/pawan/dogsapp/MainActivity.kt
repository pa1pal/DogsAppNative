package `in`.pawan.dogsapp

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.AndroidEntryPoint
import `in`.pawan.dogsapp.ui.main.MainFragmentDirections
import io.branch.referral.Branch
import io.branch.referral.Branch.BranchReferralInitListener
import io.branch.referral.Defines

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var analytics: FirebaseAnalytics
    private lateinit var prefs: SharedPreferences
    private var consentChecked = false

    companion object {
        const val TAG = "MainActivity"
        private const val PREFS_NAME = "cookie_consent_prefs"
        private const val KEY_CONSENT_GIVEN = "consent_given"
        private const val KEY_CONSENT_ACCEPTED = "consent_accepted"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        findViewById<Button>(R.id.bottom_button).setOnClickListener {
            startActivity(Intent(this, SecondActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
//        Log.e("branch params", Branch.getInstance().latestReferringParams.toString())

        if (prefs.getBoolean(KEY_CONSENT_GIVEN, false)) {
            applyConsentAndInitBranch(prefs.getBoolean(KEY_CONSENT_ACCEPTED, false))
        } else if (!consentChecked) {
            showCookieConsentDialog()
        }
    }

    private fun showCookieConsentDialog() {
        consentChecked = true
        AlertDialog.Builder(this)
            .setTitle("Cookie Consent")
            .setMessage("We use cookies to improve your experience and for analytics purposes. Do you accept cookies?")
            .setCancelable(false)
            .setPositiveButton("Accept") { dialog, _ ->
                prefs.edit()
                    .putBoolean(KEY_CONSENT_GIVEN, true)
                    .putBoolean(KEY_CONSENT_ACCEPTED, true)
                    .apply()
                applyConsentAndInitBranch(true)
                dialog.dismiss()
            }
            .setNegativeButton("Decline") { dialog, _ ->
                prefs.edit()
                    .putBoolean(KEY_CONSENT_GIVEN, true)
                    .putBoolean(KEY_CONSENT_ACCEPTED, false)
                    .apply()
                applyConsentAndInitBranch(false)
                dialog.dismiss()
            }
            .show()
    }

    private fun applyConsentAndInitBranch(accepted: Boolean) {
        if (accepted) {
            Branch.getInstance().setConsumerProtectionAttributionLevel(Defines.BranchAttributionLevel.FULL)
            Log.d(TAG, "Cookie consent accepted - Attribution level set to FULL")
        } else {
            Branch.getInstance().setConsumerProtectionAttributionLevel(Defines.BranchAttributionLevel.MINIMAL)
            Log.d(TAG, "Cookie consent declined - Attribution level set to NONE")
        }
        Branch.sessionBuilder(this).withCallback(branchReferralInitListener).init()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    private val branchReferralInitListener =
        BranchReferralInitListener { referringParams, error ->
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
        Log.d(TAG, "onNewIntent")
        intent?.putExtra("branch_force_new_session", true)
        setIntent(intent)
        if (intent != null &&
            intent.hasExtra("branch_force_new_session") &&
            intent.getBooleanExtra("branch_force_new_session", false)) {
            Log.i("onNewIntent", "Branch SDK reinitialized")
            Branch.sessionBuilder(this).withCallback(branchReferralInitListener).reInit()
        } else {
            Log.i("onNewIntent", "Intent is null")
        }
    }
}