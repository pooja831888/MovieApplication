package com.example.movieapplication.uiscreen.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.movieapplication.uiscreen.viewmodel.SortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortOptions(
    currentSort: SortOption,
    onSortSelected: (SortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    IconButton(
        onClick = { expanded = true },
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Default.Sort,
            contentDescription = "Sort by ${currentSort.name}",
            modifier = Modifier.size(24.dp)
        )
    }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false }
    ) {
        SortOption.values().forEach { option ->
            DropdownMenuItem(
                leadingIcon = {
                    if (currentSort == option) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                text = { Text(option.name) },
                onClick = {
                    onSortSelected(option)
                    expanded = false
                }
            )
        }
    }
}