package cc.starrytea.horologium

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import cc.starrytea.horologium.ui.AppShell
import cc.starrytea.horologium.ui.screen.PermissionScreen
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.MagnoliaTheme
import cc.starrytea.horologium.wrapper.Horologium
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var hasStorageAccess by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val ready by Horologium.ready.collectAsState()
            MagnoliaTheme {
                when {
                    !hasStorageAccess -> PermissionScreen(onGrant = ::openAllFilesSettings)
                    !ready -> LoadingScreen()
                    else -> AppShell()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val granted = Environment.isExternalStorageManager()
        if (granted && !hasStorageAccess) {
            lifecycleScope.launch { Horologium.init(this@MainActivity) }
        }
        hasStorageAccess = granted
    }

    private fun openAllFilesSettings() {
        startActivity(
            Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName"),
            ),
        )
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Magnolia.colors.neutrals.base),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = Magnolia.colors.accent.full,
            trackColor = Magnolia.colors.accent.t15,
        )
    }
}
