package `in`.pawan.dogsapp

import android.app.Application
import android.os.StrictMode
import android.util.Log
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.HiltAndroidApp
import io.branch.referral.Branch
import io.branch.referral.BranchLogger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@HiltAndroidApp
class DogApplication: Application() {
    companion object {
        private val _taskCompletionFlow = MutableSharedFlow<Boolean>(replay = 1)
        val taskCompletionFlow: SharedFlow<Boolean> = _taskCompletionFlow.asSharedFlow()
    }

    override fun onCreate() {
        super.onCreate()
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()          // Detects when your app reads from disk on the main thread
                .detectDiskWrites()         // Detects when your app writes to disk on the main thread
                .detectNetwork()            // Detects when your app performs network access on the main thread
                .detectCustomSlowCalls()    // Detects other slow custom calls
                .penaltyLog()               // Logs a message to Logcat when a violation is found
                .penaltyFlashScreen()       // Flashes the screen red to indicate a violation
                .build()
        )
        Branch.expectDelayedSessionInitialization(true)
        Log.d("MyApp", "Main Thread sleep started")
        //Thread.sleep(4000)
        Log.d("MyApp", "Main Thread block done")
        GlobalScope.launch(Dispatchers.IO) {
            try {
                // Your background work here
                Branch.enableLogging(BranchLogger.BranchLogLevel.VERBOSE)
                Branch.getAutoInstance(applicationContext)
                Log.d("MyApp", "Branch SDK init started")
                delay(5000)
                Log.d("MyApp", "Branch SDK initialized successfully")

                // Emit completion signal
                _taskCompletionFlow.emit(true)
            } catch (e: Exception) {
                _taskCompletionFlow.emit(false)
            }
        }
    }
}