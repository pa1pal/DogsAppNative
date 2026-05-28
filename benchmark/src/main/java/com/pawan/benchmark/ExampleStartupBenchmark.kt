package com.pawan.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Macrobenchmark suite that measures DogsApp load time.
 *
 * Reported metrics:
 *  - timeToInitialDisplayMs (TTID): time until the first frame of the launched activity is drawn.
 *  - timeToFullDisplayMs    (TTFD): time until [android.app.Activity.reportFullyDrawn] is called.
 *    The app reports fully drawn from `MainFragment` once the breed list is rendered, so this
 *    captures real "app load" time including the initial network fetch + first list render.
 *
 * Pre-requisites (already configured in this project):
 *  - `<profileable android:shell="true"/>` is set in the app manifest.
 *  - The app exposes a `benchmark` build type that is non-debuggable and signed with debug keys.
 *  - Run on a real device (emulators give noisy numbers).
 *
 * How to run:
 *   ./gradlew :benchmark:connectedBenchmarkAndroidTest
 *
 * Or from Android Studio: right-click a @Test method and choose Run.
 */
@LargeTest
@RunWith(AndroidJUnit4::class)
class ExampleStartupBenchmark {

    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun startupCold() = startup(StartupMode.COLD)

    @Test
    fun startupWarm() = startup(StartupMode.WARM)

    @Test
    fun startupHot() = startup(StartupMode.HOT)

    private fun startup(mode: StartupMode) = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = CompilationMode.DEFAULT,
        iterations = DEFAULT_ITERATIONS,
        startupMode = mode,
        setupBlock = { pressHome() }
    ) {
        startActivityAndWait()

        // Wait until the breed list view is on screen so that TTFD captures
        // the time until the user actually sees content (MainFragment calls
        // Activity.reportFullyDrawn() once the list is committed).
        device.wait(Until.hasObject(By.res(TARGET_PACKAGE, "breedsRv")), CONTENT_TIMEOUT_MS)
    }

    companion object {
        private const val TARGET_PACKAGE = "in.pawan.dogsapp"
        private const val DEFAULT_ITERATIONS = 5
        private const val CONTENT_TIMEOUT_MS = 5_000L
    }
}