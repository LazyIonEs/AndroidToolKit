package org.tool.kit.feature.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DriveFolderUpload
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FileButton(value: String, expanded: Boolean, loading: Boolean = false, onClick: () -> Unit) {
    PickerLoadingContent(
        loading = loading,
        modifier = Modifier.padding(end = 16.dp, bottom = 16.dp),
        contentAlignment = Alignment.CenterEnd,
        indicatorSize = 56.dp,
    ) {
        ExtendedFloatingActionButton(
            onClick = onClick,
            icon = { Icon(Icons.Rounded.DriveFolderUpload, value) },
            text = { Text(value) },
            expanded = expanded
        )
    }
}
