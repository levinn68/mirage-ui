package com.mirageui.app.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mirageui.app.theme.catalog.BuiltInThemeCatalog
import com.mirageui.app.theme.data.SharedPrefsThemeDataSource
import com.mirageui.app.theme.diagnostics.InMemoryThemeDiagnosticsLogger
import com.mirageui.app.theme.domain.ThemeManager
import com.mirageui.app.theme.ui.ThemeStateHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class MirageHomeActivity : ComponentActivity() {

    private val launcherScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var stateHolder: ThemeStateHolder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
                appsRepository = appsRepository
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::stateHolder.isInitialized) {
            stateHolder.restoreOnLaunch()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        launcherScope.cancel()
    }
}
