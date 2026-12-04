package cmp.navigation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kpt.core.base.designsystem.theme.KptTheme
import kpt.core.designsystem.theme.spacing
import kpt.core.ui.bottombar.KptNavigationBar
import kpt.core.ui.bottombar.KptNavigationOrientation
import kpt.core.ui.scaffold.KptPullToRefreshState
import kpt.core.ui.scaffold.rememberKptPullToRefreshState

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongMethod")
@Composable
fun KptRootScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    utilityBar: @Composable () -> Unit = {},
    overlay: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    navigationData: ScaffoldNavigationData? = null,
    pullToRefreshState: KptPullToRefreshState = rememberKptPullToRefreshState(),
    containerColor: Color = Color.White,
    contentColor: Color = Color.Black,
    contentWindowInsets: WindowInsets = ScaffoldDefaults
        .contentWindowInsets
        .only(WindowInsetsSides.Horizontal),
    content: @Composable () -> Unit,
) {
    val adaptiveInfo = currentWindowAdaptiveInfo()
    val navigationSuiteType =
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)

    val isCompact =
        navigationSuiteType == NavigationSuiteType.NavigationBar

    val visibleNavigationData = navigationData
        ?.takeIf { it.shouldShowNavigation }

    val hasNavigationItems = visibleNavigationData != null

    val isNavigationBarVisible = isCompact && hasNavigationItems
    val isNavigationRailVisible = !isCompact && hasNavigationItems

    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = {
            AnimatedVisibility(
                visible = isNavigationBarVisible,
                enter = fadeIn() +
                        slideInVertically { it / 2 },
                exit = fadeOut() +
                        slideOutVertically { it / 2 },
            ) {
                visibleNavigationData?.let { data ->
                    ScaffoldNavigationBar(
                        navigationData = data,
                        orientation = KptNavigationOrientation.Horizontal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        snackbarHost = {
            Box(
                modifier = Modifier.imePadding(),
            ) {
                snackbarHost()
            }
        },
        floatingActionButton = floatingActionButton,
        floatingActionButtonPosition = floatingActionButtonPosition,
        containerColor = containerColor,
        contentColor = contentColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding(),
        ) {
            if (isNavigationRailVisible) {
                visibleNavigationData?.let { data ->
                    ScaffoldNavigationBar(
                        navigationData = data,
                        orientation = KptNavigationOrientation.Vertical,
                        modifier = Modifier.fillMaxHeight(),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (isNavigationBarVisible) {
                            Modifier.consumeWindowInsets(
                                WindowInsets.navigationBars.only(
                                    WindowInsetsSides.Bottom,
                                ),
                            )
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    utilityBar()

                    val internalPullToRefreshState =
                        rememberPullToRefreshState()

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .windowInsetsPadding(contentWindowInsets)
                            .pullToRefresh(
                                state = internalPullToRefreshState,
                                isRefreshing = pullToRefreshState.isRefreshing,
                                onRefresh = pullToRefreshState.onRefresh,
                                enabled = pullToRefreshState.isEnabled,
                            ),
                    ) {
                        content()

                        PullToRefreshDefaults.Indicator(
                            modifier = Modifier.align(Alignment.TopCenter),
                            isRefreshing = pullToRefreshState.isRefreshing,
                            state = internalPullToRefreshState,
                            containerColor = KptTheme.colorScheme.tertiary,
                            color = KptTheme.colorScheme.onTertiary,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(2f),
                ) {
                    overlay()
                }
            }
        }
    }
}

@Composable
private fun ScaffoldNavigationBar(
    navigationData: ScaffoldNavigationData,
    orientation: KptNavigationOrientation,
    modifier: Modifier = Modifier,
) {
    val isHorizontal =
        orientation == KptNavigationOrientation.Horizontal

    Box(
        modifier = if (isHorizontal) {
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        } else {
            modifier
                .fillMaxHeight()
                .padding(horizontal = 8.dp, vertical = 16.dp)
                .zIndex(1f)
        },
        contentAlignment = Alignment.Center,
    ) {
        KptNavigationBar(
            navigationItems = navigationData.navigationItems,
            selectedItem = navigationData.selectedNavigationItem,
            onClick = navigationData.onNavigationClick,
            orientation = orientation,
            modifier = Modifier
                .then(
                    if (isHorizontal) {
                        Modifier.wrapContentWidth()
                    } else {
                        Modifier
                            .fillMaxHeight()
                            .wrapContentWidth()
                    },
                )
                .testTag("NavigationBarContainer"),
        )
    }
}