package `in`.pawan.dogsapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.AndroidEntryPoint
import `in`.pawan.dogsapp.ui.main.MainFragmentDirections
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import io.branch.referral.Branch
import io.branch.referral.Branch.BranchReferralInitListener
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var analytics: FirebaseAnalytics
    companion object {
        const val TAG = "MainActivity"
    }

    private lateinit var job: Job

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)
    }

    override fun onStart() {
        super.onStart()
        val myApplication = DogApplication()

        lifecycleScope.launch {
            DogApplication.taskCompletionFlow.collect { isCompleted ->
                withContext(Dispatchers.Default) {
                    if (isCompleted) {

                        Log.d("MyApp", "task completed, now running task")

                        Branch.sessionBuilder(this@MainActivity).withCallback { referringParams, error ->
                            if (error == null) {

                                Log.i("BRANCH SDK logs", referringParams.toString())
                                if (referringParams?.has("breed") == true) {
                                    val action =
                                        MainFragmentDirections.actionMainFragmentToDogsDetailsFragment(
                                            breed = if (referringParams?.has("breed") == true) {
                                                referringParams?.getString("breed")
                                            } else ""
                                        )

                                    this@MainActivity.findNavController(R.id.nav_host_fragment)
                                        .navigate(action)

                                }
                            } else {
                                Log.e("BRANCH SDK", error.message)
                            }

                        }.withData(this@MainActivity.intent.data).init()
                        Log.e("branch params", Branch.getInstance().latestReferringParams.toString())
                    }
                }
            }
        }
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
        if (intent != null &&
            intent.hasExtra("branch_force_new_session") &&
            intent.getBooleanExtra("branch_force_new_session", false)) {
            Log.i("onNewIntent", "Branch SDK reinitialized");
            Branch.sessionBuilder(this@MainActivity).withCallback(branchReferralInitListener).reInit();
        } else {
            Log.i("onNewIntent", "Intent is null");
        }
    }
}