package `in`.pawan.dogsapp

import android.app.Application
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsIntent.COLOR_SCHEME_DARK
import dagger.hilt.android.HiltAndroidApp
import io.branch.referral.Branch
import io.branch.referral.BranchLogger


@HiltAndroidApp
class DogApplication: Application() {
    override fun onCreate() {
        super.onCreate()

//        Branch.enableLogging()


//        Branch.expectDelayedSessionInitialization(true)
        Branch.enableLogging(BranchLogger.BranchLogLevel.VERBOSE)

        val customTabsIntent = CustomTabsIntent.Builder()
            .setColorScheme(COLOR_SCHEME_DARK)
            .build()

        Branch.getAutoInstance(this)
        Branch.getInstance().setCustomTabsIntent(customTabsIntent)

    }
}