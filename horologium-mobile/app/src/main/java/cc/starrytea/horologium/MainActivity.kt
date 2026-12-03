package cc.starrytea.horologium

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import cc.starrytea.horologium.Native
import cc.starrytea.horologium.data.RecordStore
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.ui.AppShell
import cc.starrytea.horologium.ui.screen.PermissionScreen
import cc.starrytea.horologium.ui.theme.*
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.wrapper.Horologium
import cc.starrytea.horologium.wrapper.loadOrCreateDeviceId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var hasAccess by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val ready by Horologium.ready.collectAsState()
            MagnoliaTheme {
                when {
                    !hasAccess -> PermissionScreen(onGrant = { openAllFilesSettings() })
                    !ready -> LoadingScreen()
                    else -> AppShell()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (Environment.isExternalStorageManager()) {
            if (!hasAccess) {
                hasAccess = true
                init()
            }
        } else {
            hasAccess = false
        }
    }

    private fun init() {
        lifecycleScope.launch {
            Horologium.init(this@MainActivity, loadOrCreateDeviceId(this@MainActivity))
        }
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
