package com.mirageui.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mirageui.app.theme.catalog.BuiltInThemeCatalog
import com.mirageui.app.theme.data.SharedPrefsThemeDataSource
import com.mirageui.app.theme.diagnostics.InMemoryThemeDiagnosticsLogger
import com.mirageui.app.theme.domain.ThemeManager
import com.mirageui.app.theme.ui.MirageApp
import com.mirageui.app.theme.ui.ThemeStateHolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class MainActivity : ComponentActivity() {

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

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
        val stateHolder = ThemeStateHolder(
            themeManager = themeManager,
            diagnostics = diagnostics,
            scope = engineScope
        )
        stateHolder.restoreOnLaunch()

        setContent {
            MirageApp(stateHolder = stateHolder)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        engineScope.cancel()
    }
}
