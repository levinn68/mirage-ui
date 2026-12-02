package com.mirageui.app.launcher

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mirageui.app.theme.catalog.BuiltInThemeCatalog
import com.mirageui.app.theme.data.SharedPrefsThemeDataSource
import com.mirageui.app.theme.diagnostics.InMemoryThemeDiagnosticsLogger
import com.mirageui.app.theme.domain.ThemeManager
import com.mirageui.app.theme.ui.ThemeStateHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow

class MirageHomeActivity : ComponentActivity() {

    private val launcherScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val resumeSignal = MutableStateFlow(0)
    private lateinit var stateHolder: ThemeStateHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyFullScreenIphoneStatusBarMode()

        // Keep the launcher alive when Back is pressed at root level
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Intentional no-op: Home launcher should never exit on Back
                }
            }
        )

        val diagnostics = InMemoryThemeDiagnosticsLogger()
        val catalog = BuiltInThemeCatalog(diagnostics = diagnostics)
        val repository = SharedPrefsThemeDataSource(context = applicationContext)
        val themeManager = ThemeManager(
            catalog = catalog,
            repository = repository,
            diagnostics = diagnostics
        )
        stateHolder = ThemeStateHolder(
            themeManager = themeManager,
            diagnostics = diagnostics,
            scope = launcherScope
        )
        val appsRepository = InstalledAppsRepository(applicationContext)
        stateHolder.restoreOnLaunch()

        setContent {
            MirageHomeScreen(
                stateHolder = stateHolder,
                appsRepository = appsRepository,
                resumeSignal = resumeSignal
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyFullScreenIphoneStatusBarMode()
        resumeSignal.value = resumeSignal.value + 1
    }

    override fun onResume() {
        super.onResume()
        applyFullScreenIphoneStatusBarMode()
        resumeSignal.value = resumeSignal.value + 1
        if (::stateHolder.isInitialized) {
            stateHolder.restoreOnLaunch()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        launcherScope.cancel()
    }

    private fun applyFullScreenIphoneStatusBarMode() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.statusBars())
    }
}
