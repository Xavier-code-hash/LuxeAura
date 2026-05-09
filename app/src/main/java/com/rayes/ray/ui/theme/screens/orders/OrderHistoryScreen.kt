package com.rayes.ray.ui.theme.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.OrderViewModel
import com.rayes.ray.models.Order
import com.rayes.ray.navigation.Routes_OrderDetails
import com.rayes.ray.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(
    navController: NavHostController,
    viewModel: OrderViewModel = viewModel()
) {
    val orders by viewModel.orders.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ORDER HISTORY", style = Typography.labelMedium, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxeBackground)
            )
        },
        containerColor = LuxeBackground
    ) { padding ->
        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().background(LuxeBackground), contentAlignment = Alignment.Center) {
                Text("NO ORDERS YET", style = Typography.labelSmall, color = LuxeSecondaryText)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(orders) { order ->
                    LuxeOrderCard(order) {
                        navController.navigate("${Routes_OrderDetails}/${order.orderId}")
                    }
                }
            }
        }
    }
}

@Composable
fun LuxeOrderCard(order: Order, onClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val dateString = dateFormat.format(Date(order.timestamp))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = LuxeSurface,
        shape = RectangleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, LuxeDivider.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(order.orderId, style = Typography.labelMedium, color = LuxeText, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("PLACED ON $dateString", style = Typography.labelSmall, color = LuxeSecondaryText)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Status: ${order.status}", style = Typography.bodySmall, color = LuxeAccent)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Total: KES ${String.format("%.2f", order.totalAmount)}", style = Typography.bodyMedium, color = LuxePrimaryCTA)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = LuxeDivider)
        }
    }
}
