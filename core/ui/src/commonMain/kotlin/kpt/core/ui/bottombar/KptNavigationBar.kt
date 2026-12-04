package kpt.core.ui.bottombar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.KptTheme
import kpt.core.base.designsystem.theme.KptTheme
import kpt.core.designsystem.icon.AppIcons
import kpt.core.ui.NavigationItem
import org.jetbrains.compose.resources.stringResource


enum class KptNavigationOrientation {
    Horizontal,
    Vertical,
}

internal data class KptNavigationBarEntry(
    val label: String,
    val contentDescription: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isSelected: Boolean,
    val testTag: String,
    val onClick: () -> Unit,
)

@Composable
fun KptNavigationBar(
    navigationItems: List<NavigationItem>,
    selectedItem: NavigationItem?,
    onClick: (NavigationItem) -> Unit,
    orientation: KptNavigationOrientation,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets? = null,
) {
    val entries = navigationItems.map { item ->
        KptNavigationBarEntry(
            label = stringResource(item.labelRes),
            contentDescription = stringResource(item.contentDescriptionRes),
            selectedIcon = item.selectedIcon,
            unselectedIcon = item.icon,
            isSelected = item == selectedItem,
            testTag = item.testTag,
            onClick = { onClick(item) },
        )
    }

    KptNavigationBarContent(
        entries = entries,
        orientation = orientation,
        modifier = modifier,
        windowInsets = windowInsets,
    )
}

@Composable
internal fun KptNavigationBarContent(
    entries: List<KptNavigationBarEntry>,
    orientation: KptNavigationOrientation,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets? = null,
) {
    val resolvedWindowInsets = windowInsets ?: when (orientation) {
        KptNavigationOrientation.Horizontal ->
            BottomAppBarDefaults.windowInsets

        KptNavigationOrientation.Vertical ->
            NavigationRailDefaults.windowInsets
    }

    val containerModifier = modifier
        .windowInsetsPadding(resolvedWindowInsets)
        .then(
            if (orientation == KptNavigationOrientation.Vertical) {
                Modifier
                    .fillMaxHeight()
                    .widthIn(
                        min = 80.dp,
                        max = 120.dp,
                    )
            } else {
                Modifier
            }
        )

    Surface(
        modifier = containerModifier,
        shape = RoundedCornerShape(28.dp),
        color = KptTheme.colorScheme.surface,
        contentColor = KptTheme.colorScheme.onSurface,
        shadowElevation = 8.dp,
    ) {
        when (orientation) {
            KptNavigationOrientation.Horizontal -> {
                Row(
                    modifier = Modifier
                        .width(IntrinsicSize.Max)
                        .selectableGroup()
                        .horizontalScroll(rememberScrollState())
                        .padding(
                            horizontal = 8.dp,
                            vertical = 8.dp,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    entries.forEach { entry ->
                        KptNavigationBarItem(
                            label = entry.label,
                            contentDescription = entry.contentDescription,
                            selectedIcon = entry.selectedIcon,
                            unselectedIcon = entry.unselectedIcon,
                            isSelected = entry.isSelected,
                            orientation = orientation,
                            onClick = entry.onClick,
                            modifier = Modifier.testTag(entry.testTag),
                        )
                    }
                }
            }

            KptNavigationOrientation.Vertical -> {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .selectableGroup()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = 4.dp,
                            vertical = 8.dp,
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        space = 12.dp,
                        alignment = Alignment.CenterVertically,
                    ),
                ) {
                    entries.forEach { entry ->
                        KptNavigationBarItem(
                            label = entry.label,
                            contentDescription = entry.contentDescription,
                            selectedIcon = entry.selectedIcon,
                            unselectedIcon = entry.unselectedIcon,
                            isSelected = entry.isSelected,
                            orientation = orientation,
                            onClick = entry.onClick,
                            modifier = Modifier.testTag(entry.testTag),
                        )
                    }
                }
            }
        }
    }
}



private val previewEntries = listOf(
    KptNavigationBarEntry(
        label = "Home",
        contentDescription = "Home",
        selectedIcon = AppIcons.Home,
        unselectedIcon = AppIcons.Home,
        isSelected = true,
        testTag = "preview_home",
        onClick = {},
    ),
    KptNavigationBarEntry(
        label = "Flashcards",
        contentDescription = "Flashcards",
        selectedIcon = AppIcons.Book,
        unselectedIcon = AppIcons.Book,
        isSelected = false,
        testTag = "preview_flashcards",
        onClick = {},
    ),
    KptNavigationBarEntry(
        label = "Settings",
        contentDescription = "Settings",
        selectedIcon = AppIcons.Settings,
        unselectedIcon = AppIcons.Settings,
        isSelected = false,
        testTag = "preview_settings",
        onClick = {},
    ),
)

@Preview(
    name = "Navigation Bar - Horizontal",
    showBackground = true,
    backgroundColor = 0xFFF4F5F8,
)
@Composable
private fun KptNavigationBarHorizontalPreview() {
    KptTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            KptNavigationBarContent(
                entries = previewEntries,
                orientation = KptNavigationOrientation.Horizontal,
            )
        }
    }
}

@Preview(
    name = "Navigation Bar - Vertical",
    showBackground = true,
    backgroundColor = 0xFFF4F5F8,
    widthDp = 180,
    heightDp = 500,
)
@Composable
private fun KptNavigationBarVerticalPreview() {
    KptTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            KptNavigationBarContent(
                entries = previewEntries,
                orientation = KptNavigationOrientation.Vertical,
                modifier = Modifier.height(460.dp),
            )
        }
    }
}