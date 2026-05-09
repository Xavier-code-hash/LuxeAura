package com.rayes.ray.ui.theme.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    var promoEmailsEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SETTINGS", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = LuxeText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = LuxeText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxeBackground)
            )
        },
        containerColor = LuxeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSectionHeader("NOTIFICATIONS")
            SettingsToggleOption(
                icon = Icons.Default.Notifications,
                title = "Push Notifications",
                subtitle = "Receive alerts about order status and arrivals",
                checked = notificationsEnabled,
                onCheckedChange = { notificationsEnabled = it }
            )
            SettingsToggleOption(
                icon = Icons.Default.Email,
                title = "Promotional Emails",
                subtitle = "Get notified about sales and new collections",
                checked = promoEmailsEnabled,
                onCheckedChange = { promoEmailsEnabled = it }
            )

            Spacer(modifier = Modifier.height(16.dp))
            SettingsSectionHeader("SUPPORT & LEGAL")
            SettingsOption(Icons.Default.HelpOutline, "Help Center", onClick = { navController.navigate(Routes_Help) })
            SettingsOption(Icons.Default.Feedback, "Send Feedback", onClick = { navController.navigate(Routes_Feedback) })
            SettingsOption(Icons.Default.Description, "Terms of Service", onClick = { navController.navigate(Routes_Terms) })
            SettingsOption(Icons.Default.Shield, "Privacy Policy", onClick = { navController.navigate(Routes_Privacy) })
            SettingsOption(Icons.Default.Info, "About Luxe Aura", onClick = { navController.navigate(Routes_About) })

            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "VERSION 1.0.0",
                modifier = Modifier.fillMaxWidth(),
                style = Typography.labelSmall,
                color = LuxeSecondaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = Typography.labelSmall,
        color = LuxeAccent,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
    )
}

@Composable
fun SettingsOption(icon: ImageVector, title: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = LuxeSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = LuxeAccent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = LuxeText, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LuxeSecondaryText, modifier = Modifier.size(18.dp))
        }
    }
    LuxeDivider()
}

@Composable
fun SettingsToggleOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = LuxeSurface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = LuxeAccent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = LuxeText)
                Text(text = subtitle, fontSize = 12.sp, color = LuxeSecondaryText)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = LuxeAccent,
                    checkedTrackColor = LuxeAccent.copy(alpha = 0.5f),
                    uncheckedThumbColor = LuxeSecondaryText,
                    uncheckedTrackColor = LuxeSurface
                )
            )
        }
    }
    LuxeDivider()
}
