package com.vasko.vastur.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.vasko.vastur.R
import com.vasko.vastur.presentation.ui.theme.Dimens

enum class BottomNavItem(
    val icon: Int,
    val label: Int
) {
    HOME(R.drawable.nav_ic_home, R.string.nav_home),

    CATALOG(R.drawable.nav_ic_catalog, R.string.nav_catalog),

    CREATE(R.drawable.nav_ic_create, R.string.nav_create),

    FAVORITES(R.drawable.nav_ic_favorites, R.string.nav_favorites),

    PROFILE(R.drawable.nav_ic_profile, R.string.nav_profile)
}

@Composable
fun BottomNavBar(
    selectedItem: BottomNavItem,
    onItemSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
    enabledItems: Set<BottomNavItem> = BottomNavItem.entries.toSet()
) {
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(
                width = Dimens.BorderWidth,
                color = MaterialTheme.colorScheme.outline,
                shape = shape
            )
            .padding(
                horizontal = Dimens.SpacingMedium,
                vertical = Dimens.SpacingSmall
            )
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem.entries.forEach { item ->
            val isSelected = item == selectedItem

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            Color.Transparent
                        }
                    )
                    .selectable(
                        selected = isSelected,
                        enabled = item in enabledItems,
                        role = Role.Tab,
                        onClick = {
                            onItemSelected(item)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(item.icon),
                    contentDescription = stringResource(item.label),
                    modifier = Modifier.size(Dimens.IconSizeMedium),
                    colorFilter = ColorFilter.tint(
                        if (isSelected) {
                            Color.White
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                )
            }
        }
    }
}