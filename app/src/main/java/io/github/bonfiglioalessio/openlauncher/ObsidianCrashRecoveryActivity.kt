package io.github.bonfiglioalessio.openlauncher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.bonfiglioalessio.openlauncher.ui.components.ObsidianCrashRecoveryScreen
import io.github.bonfiglioalessio.openlauncher.ui.theme.ObsidianTheme

/**
 * Isolated crash recovery activity running in `:crash` process.
 * Displays [ObsidianCrashRecoveryScreen] with 1-tap Restore Launcher, Copy Error,
 * and System Default Launcher escape hatch.
 */
class ObsidianCrashRecoveryActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ERROR_SUMMARY = "obsidian_error_summary"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val errorSummary = intent.getStringExtra(EXTRA_ERROR_SUMMARY).orEmpty()

        setContent {
            ObsidianTheme {
                ObsidianCrashRecoveryScreen(
                    errorSummary = errorSummary,
                    onRestoreLauncher = {
                        val restart = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        }
                        startActivity(restart)
                        finish()
                    },
                )
            }
        }
    }
}
