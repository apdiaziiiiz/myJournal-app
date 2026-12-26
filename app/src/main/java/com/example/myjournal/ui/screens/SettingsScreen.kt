package com.example.myjournal.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myjournal.domain.model.AppThemeMode
import com.example.myjournal.ui.components.SettingsCategoryRow
import com.example.myjournal.ui.screens.settings.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onNavigateToProfile: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToThemes: () -> Unit,
    onNavigateToDataManagement: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val currentThemeName = when (uiState.userProfile.themeMode) {
        AppThemeMode.LIGHT -> "Light"
        AppThemeMode.BLACK -> "Black"
        AppThemeMode.FOREST -> "Forest"
        AppThemeMode.OCEAN -> "Ocean"
        AppThemeMode.LAVENDER -> "Lavender"
        AppThemeMode.ROSE -> "Rose"
        AppThemeMode.SAND -> "Sand"
        AppThemeMode.SYSTEM -> "System"
        AppThemeMode.DARK -> "Dark"
    }

    val profileSubtitle = uiState.userProfile.username.ifBlank { "Name, photo & delete data" }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingVals ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displayLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            item {
                SettingsCategoryRow(
                    title = "Profile",
                    subtitle = profileSubtitle,
                    icon = Icons.Default.Person,
                    iconTint = Color(0xFF2E9E6B),
                    onClick = onNavigateToProfile
                )
            }

            item {
                SettingsCategoryRow(
                    title = "Security",
                    subtitle = "Lock & biometric unlock",
                    icon = Icons.Default.Shield,
                    iconTint = Color(0xFF4A78B8),
                    onClick = onNavigateToSecurity
                )
            }

            item {
                SettingsCategoryRow(
                    title = "Themes",
                    subtitle = currentThemeName,
                    icon = Icons.Default.Palette,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToThemes
                )
            }

            item {
                SettingsCategoryRow(
                    title = "Data Management",
                    subtitle = "Import & export backups",
                    icon = Icons.Default.Storage,
                    iconTint = Color(0xFFD9822B),
                    onClick = onNavigateToDataManagement
                )
            }

            item {
                SettingsCategoryRow(
                    title = "About",
                    subtitle = "Version ${uiState.appVersion}, privacy & developer",
                    icon = Icons.Default.Info,
                    iconTint = Color(0xFF7B6BA8),
                    onClick = onNavigateToAbout
                )
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
