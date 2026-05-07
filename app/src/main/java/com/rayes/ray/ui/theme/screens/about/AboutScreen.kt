package com.rayes.ray.ui.theme.screens.about

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ABOUT", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = LuxeText) },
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                "LUXE AURA",
                style = Typography.headlineLarge,
                color = LuxeAccent,
                letterSpacing = 6.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Version 1.0.0",
                style = Typography.bodyMedium,
                color = LuxeSecondaryText
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "Luxe Aura is a premium fashion discovery platform that brings curated high-end collections to your fingertips. Experience the perfect blend of luxury and convenience with our personalized style recommendations and seamless M-Pesa integrated checkout.",
                style = Typography.bodyLarge,
                color = LuxeSecondaryText,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                "© 2025 Luxe Aura. All rights reserved.",
                style = Typography.labelSmall,
                color = LuxeSecondaryText
            )
        }
    }
}


@Preview
@Composable
fun aboutPreview() {
    AboutScreen(navController = rememberNavController())

}