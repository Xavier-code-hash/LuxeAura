package com.rayes.ray.ui.theme.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.rayes.ray.navigation.Routes_Home
import com.rayes.ray.ui.theme.*

@Composable
fun OrderConfirmationScreen(
    navController: NavHostController,
    orderId: String = ""
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxeBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = LuxePrimaryCTA,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Order Confirmed!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = LuxePrimaryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Thank you for your purchase. Your order #$orderId has been placed successfully.",
                fontSize = 16.sp,
                color = LuxeSecondaryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = {
                    navController.navigate(Routes_Home) {
                        popUpTo(Routes_Home) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LuxePrimaryCTA),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("CONTINUE SHOPPING", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
