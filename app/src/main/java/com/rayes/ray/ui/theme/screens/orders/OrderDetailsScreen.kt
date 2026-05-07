package com.rayes.ray.ui.theme.screens.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsScreen(
    navController: NavHostController,
    orderId: String
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ORDER DETAILS", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = LuxeText) },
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
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "ORDER #$orderId",
                style = Typography.labelMedium,
                color = LuxeAccent,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Placed on DD/MM/YYYY",
                style = Typography.bodyMedium,
                color = LuxeSecondaryText
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "ORDER STATUS",
                style = Typography.labelSmall,
                letterSpacing = 2.sp,
                color = LuxeText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LuxeSurface),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Processing", style = Typography.bodyLarge, color = LuxeAccent, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Estimated delivery: 5-7 business days", style = Typography.bodyMedium, color = LuxeSecondaryText)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "SHIPPING ADDRESS",
                style = Typography.labelSmall,
                letterSpacing = 2.sp,
                color = LuxeText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Nairobi, Kenya", style = Typography.bodyLarge, color = LuxeText)
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "PAYMENT",
                style = Typography.labelSmall,
                letterSpacing = 2.sp,
                color = LuxeText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("M-Pesa - KES X,XXX.00", style = Typography.bodyLarge, color = LuxeText)

            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "ITEMS",
                style = Typography.labelSmall,
                letterSpacing = 2.sp,
                color = LuxeText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Order details will load here.", style = Typography.bodyMedium, color = LuxeSecondaryText)
        }
    }
}
