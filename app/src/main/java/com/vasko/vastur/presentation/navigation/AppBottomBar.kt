package com.vasko.vastur.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.Dimens

enum class AppTab(
    val route: String?,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int
) {
    HOME(AppRoutes.HOME, R.drawable.ic_home, R.string.tab_home),
    ROUTES(AppRoutes.ROUTES, R.drawable.ic_map, R.string.tab_routes),
    CREATE(null, R.drawable.ic_add_circle, R.string.tab_create),
    SAVED(null, R.drawable.ic_bookmark, R.string.tab_saved),
    PROFILE(null, R.drawable.ic_person, R.string.tab_profile)
}

@Composable
fun AppBottomBar(
    currentRoute: String?,
    onTabClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.navigationBars
                    .union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
            .padding(horizontal = Dimens.SpacingMedium, vertical = Dimens.SpacingVerySmall)
            .fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.CornerRadiusLarge),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .selectableGroup()
                .padding(vertical = Dimens.SpacingSmall),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = tab.route != null && tab.route == currentRoute
                Box(
                    modifier = Modifier
                        .size(Dimens.TabSize)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent
                        )
                        .selectable(
                            selected = isSelected,
                            enabled = tab.route != null,
                            role = Role.Tab,
                            onClick = { tab.route?.let(onTabClick) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(tab.icon),
                        contentDescription = stringResource(tab.label),
                        modifier = Modifier.size(Dimens.IconSizeMedium),
                        tint = when {
                            isSelected -> MaterialTheme.colorScheme.onSecondary
                            tab.route == null -> MaterialTheme.colorScheme.outline
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}
