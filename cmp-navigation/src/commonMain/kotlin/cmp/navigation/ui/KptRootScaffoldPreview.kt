package cmp.navigation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cmp.navigation.generated.resources.Res
import cmp.navigation.generated.resources.app_name
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kpt.core.base.designsystem.KptTheme
import kpt.core.ui.NavigationItem
import kpt.core.ui.scaffold.rememberKptPullToRefreshState
import org.jetbrains.compose.resources.StringResource

private data class PreviewNavItem(
    override val selectedIcon: ImageVector,
    override val icon: ImageVector,
    override val labelRes: StringResource,
    override val contentDescriptionRes: StringResource,
    override val graphRoute: String,
    override val startDestinationRoute: String,
    override val testTag: String,
) : NavigationItem

private val previewNavigationItems: ImmutableList<NavigationItem> =
    persistentListOf(
        PreviewNavItem(
            selectedIcon = Icons.Filled.Home,
            icon = Icons.Outlined.Home,
            labelRes = Res.string.app_name,
            contentDescriptionRes = Res.string.app_name,
            graphRoute = "home_graph",
            startDestinationRoute = "home",
            testTag = "nav_home",
        ),
        PreviewNavItem(
            selectedIcon = Icons.Filled.Person,
            icon = Icons.Outlined.Person,
            labelRes = Res.string.app_name,
            contentDescriptionRes = Res.string.app_name,
            graphRoute = "profile_graph",
            startDestinationRoute = "profile",
            testTag = "nav_profile",
        ),
        PreviewNavItem(
            selectedIcon = Icons.Filled.Settings,
            icon = Icons.Outlined.Settings,
            labelRes = Res.string.app_name,
            contentDescriptionRes = Res.string.app_name,
            graphRoute = "settings_graph",
            startDestinationRoute = "settings",
            testTag = "nav_settings",
        ),
    )

private fun previewNavigationData(
    selected: NavigationItem? = null,
    shouldShowNavigation: Boolean = true,
): ScaffoldNavigationData =
    ScaffoldNavigationData(
        onNavigationClick = {},
        navigationItems = previewNavigationItems,
        selectedNavigationItem = selected ?: previewNavigationItems.first(),
        shouldShowNavigation = shouldShowNavigation,
    )

@Preview(
    name = "Phone - Bottom Bar",
    showBackground = true,
    device = "id:pixel_5",
)
@Preview(
    name = "Tablet - Navigation Rail",
    showBackground = true,
    device = "spec:width=1280dp,height=800dp,dpi=240",
)
@Composable
private fun KptRootScaffoldNavigationPreview() {
    KptTheme {
        KptRootScaffold(
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(text = "Preview Top Bar")
                }
            },
            utilityBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(text = "Utility Bar")
                }
            },
            navigationData = previewNavigationData(),
            pullToRefreshState = rememberKptPullToRefreshState(),
            content = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "Preview Content")
                }
            },
        )
    }
}

@Preview(
    name = "No Navigation",
    showBackground = true,
    device = "id:pixel_5",
)
@Composable
private fun KptRootScaffoldNoNavigationPreview() {
    KptTheme {
        KptRootScaffold(
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(text = "Preview Top Bar")
                }
            },
            navigationData = null,
            content = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "No Navigation")
                }
            },
        )
    }
}

@Preview(
    name = "Navigation Hidden",
    showBackground = true,
    device = "id:pixel_5",
)
@Composable
private fun KptRootScaffoldNavigationHiddenPreview() {
    KptTheme {
        KptRootScaffold(
            navigationData = previewNavigationData(
                shouldShowNavigation = false,
            ),
            content = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "Navigation Hidden")
                }
            },
        )
    }
}