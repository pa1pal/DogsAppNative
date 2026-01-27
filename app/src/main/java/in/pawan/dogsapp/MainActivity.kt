package `in`.pawan.dogsapp

import android.Manifest
import android.app.PendingIntent
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.hilt.android.AndroidEntryPoint
import `in`.pawan.dogsapp.ui.main.MainFragmentDirections
import io.branch.referral.Branch
import io.branch.referral.Branch.BranchReferralInitListener
import org.json.JSONObject


@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var analytics: FirebaseAnalytics

    companion object {
        const val TAG = "MainActivity"

        private const val NOTIFICATION_CHANNEL_ID = "dogsapp_local_channel"
        private const val NOTIFICATION_CHANNEL_NAME = "DogsApp Local"
        private const val NOTIFICATION_ID = 1001

        private const val EXTRA_NOTIFICATION_PAYLOAD = "extra_notification_payload"

        private const val REQUEST_CODE_POST_NOTIFICATIONS = 2001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        createNotificationChannelIfNeeded()

        findViewById<Button>(R.id.btn_local_notification).setOnClickListener {
            postLocalNotification(actionId = 123)
        }
    }

    override fun onStart() {
        super.onStart()

        handleNotificationPayloadIfAny()

        Branch.sessionBuilder(null).withCallback(branchReferralInitListener).withData(this.intent.data).init()

//
        Log.e("branch params", Branch.getInstance().latestReferringParams.toString())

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
        if (intent == null) {
            Log.i("onNewIntent", "Intent is null")
            return
        }

        setIntent(intent)
        intent.putExtra("branch_force_new_session", true)

        val hadNotificationPayload = intent?.hasExtra(EXTRA_NOTIFICATION_PAYLOAD) == true
        if (hadNotificationPayload) {
            handleNotificationPayloadIfAny()
            Branch.sessionBuilder(null)
                .withCallback(branchReferralInitListener)
                .withData(this.intent.data)
                .reInit()
        }

//

        if (intent.hasExtra("branch_force_new_session") &&
            intent.getBooleanExtra("branch_force_new_session", false)) {
            Log.i("onNewIntent", "Branch SDK reinitialized")
            Branch.sessionBuilder(null).withCallback(branchReferralInitListener).reInit()
        } else {
            Log.i("onNewIntent", "No Branch reinit requested")
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (granted) {
                postLocalNotification(actionId = 123)
            }
        }
    }

    private fun createNotificationChannelIfNeeded() {
        val manager = NotificationManagerCompat.from(this)
        val channel = NotificationChannelCompat.Builder(
            NOTIFICATION_CHANNEL_ID,
            NotificationManager.IMPORTANCE_DEFAULT
        )
            .setName(NOTIFICATION_CHANNEL_NAME)
            .build()

        manager.createNotificationChannel(channel)
    }

    private fun postLocalNotification(actionId: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_CODE_POST_NOTIFICATIONS
                )
                return
            }
        }

        val payload = JSONObject().apply {
            put("actionId", actionId)
            put("branch_force_new_session", true)
            put("branch", "https://pawanpal1.app.link/?breed=bluetick")
            put("123", "https://pawanpal1.app.link/?breed=pug")
            put("234", "https://pawanpal1.app.link/?breed=beagle")
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NOTIFICATION_PAYLOAD, payload.toString())
        }

        val pendingIntentFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(this, 0, openIntent, pendingIntentFlags)

        val notification = NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("DogsApp")
            .setContentText("Open from local notification")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
    }

    private fun handleNotificationPayloadIfAny() {
        val raw = intent.getStringExtra(EXTRA_NOTIFICATION_PAYLOAD) ?: return

        Log.i(TAG, "notification payload raw: $raw")

        val payload = try {
            JSONObject(raw)
        } catch (t: Throwable) {
            Log.e(TAG, "notification payload parse failed", t)
            return
        }

        val actionIdKey = payload.opt("actionId")?.toString()
        val resolvedBranch = if (!actionIdKey.isNullOrBlank() && payload.has(actionIdKey)) {
            payload.optString(actionIdKey, null)
        } else {
            null
        }

        if (!resolvedBranch.isNullOrBlank()) {
            payload.put("branch", resolvedBranch)
            val updatedIntent = Intent(intent).apply {
                data = Uri.parse(resolvedBranch)
                removeExtra(EXTRA_NOTIFICATION_PAYLOAD)
            }
            setIntent(updatedIntent)
        } else {
            val updatedIntent = Intent(intent).apply {
                removeExtra(EXTRA_NOTIFICATION_PAYLOAD)
            }
            setIntent(updatedIntent)
        }

        Log.i(TAG, "notification payload final: $payload")
    }
}