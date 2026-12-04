package kpt.core.ui.bottombar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.KptTheme


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.theme.KptTheme
import kpt.core.designsystem.icon.AppIcons


@Composable
fun KptNavigationBarItem(
    label: String,
    contentDescription: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    orientation: KptNavigationOrientation,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val indicatorColor by animateColorAsState(
        targetValue = if (isSelected) {
            KptTheme.colorScheme.secondaryContainer
        } else {
            KptTheme.colorScheme.surface.copy(alpha = 0f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "NavigationIndicatorColor",
    )

    val iconColor by animateColorAsState(
        targetValue = if (isSelected) {
            KptTheme.colorScheme.primary
        } else {
            KptTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(durationMillis = 200),
        label = "NavigationIconColor",
    )

    val itemShape = when (orientation) {
        KptNavigationOrientation.Horizontal -> CircleShape
        KptNavigationOrientation.Vertical -> RoundedCornerShape(20.dp)
    }

    Row(
        modifier = modifier
            .defaultMinSize(
                minWidth = 48.dp,
                minHeight = 48.dp,
            )
            .animateContentSize()
            .clip(itemShape)
            .background(indicatorColor)
            .clickable(
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
                selected = isSelected
            }
            .padding(
                horizontal = if (
                    orientation == KptNavigationOrientation.Horizontal
                ) {
                    12.dp
                } else {
                    8.dp
                },
                vertical = 10.dp,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (orientation) {
            KptNavigationOrientation.Horizontal -> {
                HorizontalNavigationItemContent(
                    label = label,
                    selectedIcon = selectedIcon,
                    unselectedIcon = unselectedIcon,
                    isSelected = isSelected,
                    iconColor = iconColor,
                )
            }

            KptNavigationOrientation.Vertical -> {
                VerticalNavigationItemContent(
                    selectedIcon = selectedIcon,
                    unselectedIcon = unselectedIcon,
                    isSelected = isSelected,
                    iconColor = iconColor,
                )
            }
        }
    }
}

@Composable
private fun HorizontalNavigationItemContent(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    iconColor: androidx.compose.ui.graphics.Color,
) {
    Icon(
        imageVector = if (isSelected) selectedIcon else unselectedIcon,
        contentDescription = null,
        tint = iconColor,
        modifier = Modifier.size(24.dp),
    )

    AnimatedVisibility(
        visible = isSelected,
        enter = fadeIn(
            animationSpec = tween(150),
        ) + expandHorizontally(
            animationSpec = tween(200),
        ),
        exit = fadeOut(
            animationSpec = tween(100),
        ) + shrinkHorizontally(
            animationSpec = tween(150),
        ),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = KptTheme.colorScheme.primary,
            maxLines = 1,
        )
    }
}

@Composable
private fun VerticalNavigationItemContent(
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    iconColor: androidx.compose.ui.graphics.Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (isSelected) selectedIcon else unselectedIcon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp),
        )

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(
                animationSpec = tween(150),
            ) + expandVertically(
                animationSpec = tween(200),
            ),
            exit = fadeOut(
                animationSpec = tween(100),
            ) + shrinkVertically(
                animationSpec = tween(150),
            ),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(16.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(KptTheme.colorScheme.primary),
            )
        }
    }
}


@Preview(
    name = "Navigation Item - Horizontal",
    showBackground = true,
    backgroundColor = 0xFFF4F5F8,
)
@Composable
private fun KptNavigationBarHorizontalSample() {
    KptTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KptNavigationBarItem(
                label = "Home",
                contentDescription = "Home",
                selectedIcon = AppIcons.Home,
                unselectedIcon = AppIcons.Home,
                isSelected = true,
                orientation = KptNavigationOrientation.Horizontal,
                onClick = {},
            )

            KptNavigationBarItem(
                label = "Flashcards",
                contentDescription = "Flashcards",
                selectedIcon = AppIcons.Book,
                unselectedIcon = AppIcons.Book,
                isSelected = false,
                orientation = KptNavigationOrientation.Horizontal,
                onClick = {},
            )

            KptNavigationBarItem(
                label = "Settings",
                contentDescription = "Settings",
                selectedIcon = AppIcons.Settings,
                unselectedIcon = AppIcons.Settings,
                isSelected = false,
                orientation = KptNavigationOrientation.Horizontal,
                onClick = {},
            )
        }
    }
}

@Preview(
    name = "Navigation Item - Vertical",
    showBackground = true,
    backgroundColor = 0xFFF4F5F8,
)
@Composable
private fun KptNavigationBarVerticalSample() {
    KptTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KptNavigationBarItem(
                label = "Home",
                contentDescription = "Home",
                selectedIcon = AppIcons.Home,
                unselectedIcon = AppIcons.Home,
                isSelected = true,
                orientation = KptNavigationOrientation.Vertical,
                onClick = {},
            )

            KptNavigationBarItem(
                label = "Flashcards",
                contentDescription = "Flashcards",
                selectedIcon = AppIcons.Book,
                unselectedIcon = AppIcons.Book,
                isSelected = false,
                orientation = KptNavigationOrientation.Vertical,
                onClick = {},
            )

            KptNavigationBarItem(
                label = "Settings",
                contentDescription = "Settings",
                selectedIcon = AppIcons.Settings,
                unselectedIcon = AppIcons.Settings,
                isSelected = false,
                orientation = KptNavigationOrientation.Vertical,
                onClick = {},
            )
        }
    }
}