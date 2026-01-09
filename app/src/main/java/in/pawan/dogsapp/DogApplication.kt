package `in`.pawan.dogsapp

import android.app.Application
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import io.branch.referral.Branch
import io.branch.referral.BranchLogger
import io.branch.referral.Defines

@HiltAndroidApp
class DogApplication: Application() {
    override fun onCreate() {
        super.onCreate()

//        Branch.enableLogging()


//        Branch.expectDelayedSessionInitialization(true)
        Branch.enableLogging(BranchLogger.BranchLogLevel.VERBOSE)
        Branch.expectDelayedSessionInitialization(true)


        Branch.getAutoInstance(this)
        // Set consumer preference level to "Analytics Only"
//        Branch.getInstance().setConsumerProtectionAttributionLevel(Defines.BranchAttributionLevel.)
//        Branch.getAutoInstance(this)

    }
}