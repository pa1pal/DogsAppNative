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

        setContentView(R.layout.activity_main)
    }

    override fun onStart() {
        super.onStart()

//        AlertDialog.Builder(this)
//            .setTitle("Navigate to Details?")
//            .setMessage("Accept cookies")
//            .setPositiveButton("Yes") { dialog, _ ->
//               Branch.getInstance().disableTracking(false)
//            }
//            .setNegativeButton("No") { dialog, _ ->
//                Branch.getInstance().disableTracking(true)
//                dialog.dismiss()
//            }
//            .show()

//        this.intent.putExtra("branch_force_new_session", "true")
//        onNewIntent(this.intent)

//        Branch.sessionBuilder(null).withCallback(branchReferralInitListener).withData(this.intent.data).init()

//        Branch.sessionBuilder(null).withCallback { referringParams, error ->
//            if (error == null) {
//
//                Log.i("BRANCH SDK logs", referringParams.toString())
//                if (referringParams?.has("breed") == true) {
//                    val action = MainFragmentDirections.actionMainFragmentToDogsDetailsFragment(
//                        breed = if (referringParams?.has("breed") == true) {
//                            referringParams?.getString("breed")
//                        } else ""
//                    )
//
//                    this.findNavController(R.id.nav_host_fragment).navigate(action)
//
//                }
//            } else {
//                Log.e("BRANCH SDK", error.message)
//            }
//
//        }.withData(this.intent.data).init()
        Log.e("branch params", Branch.getInstance().latestReferringParams.toString())

//        Branch.sessionBuilder(this).withCallback { branchUniversalObject, linkProperties, error ->
//
//            if (error == null) {
//
//                Log.i("BRANCH SDK logs", linkProperties.toString())
////                if (linkProperties?.has("breed") == true) {
////                    val action = MainFragmentDirections.actionMainFragmentToDogsDetailsFragment(
////                        breed = if (linkProperties?.has("breed") == true) {
////                            linkProperties?.getString("breed")
////                        } else ""
////                    )
////
////                    this.findNavController(R.id.nav_host_fragment).navigate(action)
////
////                }
//            } else {
//                Log.e("BRANCH SDK", error.message)
//            }
//
//
////            if (error != null) {
////                Log.e("BranchSDK_Tester", "branch init failed. Caused by -" + error.message)
////            } else {
////                Log.i("BranchSDK_Tester", "branch init complete!")
////                if (branchUniversalObject != null) {
////                    Log.i("BranchSDK_Tester", "title " + branchUniversalObject.title)
////                    Log.i("BranchSDK_Tester", "CanonicalIdentifier " + branchUniversalObject.canonicalIdentifier)
////                    Log.i("BranchSDK_Tester", "metadata " + branchUniversalObject.contentMetadata.convertToJson())
////                }
////                if (linkProperties != null) {
////                    Log.i("BranchSDK_Tester", "Channel " + linkProperties.channel)
////                    Log.i("BranchSDK_Tester", "control params " + linkProperties.controlParams)
////                }
////            }
//        }.withData(this.intent.data).init()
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