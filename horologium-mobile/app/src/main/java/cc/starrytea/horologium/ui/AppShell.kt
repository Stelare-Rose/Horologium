@file:Suppress("FunctionName")

package cc.starrytea.horologium.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import cc.starrytea.horologium.data.Store
import cc.starrytea.horologium.model.Record
import cc.starrytea.horologium.ui.components.EventBar
import cc.starrytea.horologium.ui.components.IndexPill
import cc.starrytea.horologium.ui.components.RunningIndicator
import cc.starrytea.horologium.ui.components.RunningRow
import cc.starrytea.horologium.ui.nav.HomeRoute
import cc.starrytea.horologium.ui.nav.ProjectsRoute
import cc.starrytea.horologium.ui.nav.RecordRoute
import cc.starrytea.horologium.ui.nav.SettingsRoute
import cc.starrytea.horologium.ui.nav.SummaryRoute
import cc.starrytea.horologium.ui.nav.TagsRoute
import cc.starrytea.horologium.ui.nav.topLevel
import cc.starrytea.horologium.ui.screen.HomeScreen
import cc.starrytea.horologium.ui.screen.PlaygroundScreen
import cc.starrytea.horologium.ui.screen.ProjectsScreen
import cc.starrytea.horologium.ui.screen.SummaryScreen
import cc.starrytea.horologium.ui.theme.Magnolia
import cc.starrytea.horologium.ui.theme.Radius
import cc.starrytea.horologium.ui.theme.Space
import cc.starrytea.horologium.wrapper.Horologium
import cc.starrytea.horologium.wrapper.Horologium.IndexStatus
import kotlinx.coroutines.launch

private const val SCRIM_ALPHA = 0.32f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell() {
    val backStack = rememberNavBackStack(HomeRoute)
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val latest by Store.latest.collectAsState()
    val index by Horologium.index.collectAsState()
    val error by Horologium.error.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }
    var composerExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { Store.refresh() }

    LaunchedEffect(error) {
        val message = error ?: return@LaunchedEffect
        snackbarHost.showSnackbar(message)
        Horologium.clearError()
    }

    val current = backStack.lastOrNull()
    val currentTopLevel = backStack.lastOrNull { key -> topLevel.any { it.route == key } }

    val goTo: (NavKey) -> Unit = { route ->
        backStack.clear()
        backStack.add(route)
        scope.launch { drawerState.close() }
    }

    ProvideClock {
        ModalNavigationDrawer(
            drawerState = drawerState,
            scrimColor =
                Magnolia.colors.neutrals.highlight
                    .copy(alpha = SCRIM_ALPHA),
            drawerContent = {
                NavigationDrawer(
                    running = latest,
                    selected = currentTopLevel,
                    onSelect = goTo,
                )
            },
        ) {
            Scaffold(
                snackbarHost = {
                    SnackbarHost(snackbarHost) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = Magnolia.colors.neutrals.cream,
                            contentColor = Magnolia.colors.neutrals.text,
                            shape = Radius.shapeMd,
                        )
                    }
                },
                bottomBar = {
                    EventBar(
                        latest = latest,
                        expanded = composerExpanded,
                        onExpandedChange = { composerExpanded = it },
                    )
                },
                topBar = {
                    AppTopBar(
                        index = index,
                        running = latest.takeIf { current != HomeRoute },
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onRunningClick = { goTo(HomeRoute) },
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier =
                        Modifier
                            .padding(innerPadding)
                            .fillMaxSize(),
                ) {
                    PullToRefreshBox(
                        isRefreshing = index is IndexStatus.Indexing,
                        onRefresh = { scope.launch { Horologium.refresh() } },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Screens(backStack)
                    }
                    if (composerExpanded) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .background(
                                        Magnolia.colors.neutrals.highlight
                                            .copy(alpha = SCRIM_ALPHA),
                                    ).clickable(
                                        interactionSource = null,
                                        indication = null,
                                    ) { composerExpanded = false },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Screens(backStack: NavBackStack<NavKey>) {
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider =
            entryProvider {
                entry<HomeRoute> { HomeScreen() }
                entry<SummaryRoute> { SummaryScreen() }
                entry<ProjectsRoute> { ProjectsScreen() }
                entry<TagsRoute> { Placeholder("Tags") }
                entry<SettingsRoute> { PlaygroundScreen() }
                entry<RecordRoute> { route -> Placeholder("Record ${route.id}") }
            },
    )
}

@Composable
private fun NavigationDrawer(
    running: Record?,
    selected: NavKey?,
    onSelect: (NavKey) -> Unit,
) {
    ModalDrawerSheet(
        drawerContainerColor = Magnolia.colors.neutrals.cream,
        drawerContentColor = Magnolia.colors.neutrals.text,
        drawerShape = RoundedCornerShape(topEnd = Radius.lg, bottomEnd = Radius.lg),
    ) {
        RunningRow(
            record = running,
            onClick = { onSelect(HomeRoute) },
            modifier = Modifier.padding(vertical = Space.s5),
        )
        HorizontalDivider(
            color = Magnolia.colors.border,
            modifier = Modifier.padding(bottom = Space.s3),
        )
        topLevel.forEach { item ->
            NavigationDrawerItem(
                label = { Text(item.label, style = Magnolia.type.bodyStrong) },
                selected = item.route == selected,
                onClick = { onSelect(item.route) },
                shape = Radius.shapeMd,
                colors =
                    NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = Magnolia.colors.accent.t25,
                        unselectedContainerColor = Color.Transparent,
                        selectedTextColor = Magnolia.colors.neutrals.highlight,
                        unselectedTextColor = Magnolia.colors.textMuted,
                        selectedIconColor = Magnolia.colors.neutrals.highlight,
                        unselectedIconColor = Magnolia.colors.textSubtle,
                    ),
                modifier = Modifier.padding(horizontal = Space.s3, vertical = Space.s1),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(
    index: IndexStatus,
    running: Record?,
    onOpenDrawer: () -> Unit,
    onRunningClick: () -> Unit,
) {
    CenterAlignedTopAppBar(
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = Magnolia.colors.neutrals.base,
            ),
        title = { IndexPill(status = index) },
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        actions = {
            if (running != null) {
                RunningIndicator(record = running, onClick = onRunningClick)
            }
        },
    )
}

@Composable
private fun Placeholder(name: String) {
    Text(name, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(Space.s4))
}
