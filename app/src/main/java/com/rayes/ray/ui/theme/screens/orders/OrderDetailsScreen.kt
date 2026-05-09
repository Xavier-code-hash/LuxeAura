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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.OrderViewModel
import com.rayes.ray.models.Order
import com.rayes.ray.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsScreen(
    navController: NavHostController,
    orderId: String,
    viewModel: OrderViewModel = viewModel()
) {
    var order by remember { mutableStateOf<Order?>(null) }
    
    LaunchedEffect(orderId) {
        order = viewModel.getOrderById(orderId)
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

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
        if (order == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator(color = LuxePrimaryCTA)
            }
        } else {
            val currentOrder = order!!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    "ORDER #${currentOrder.orderId}",
                    style = Typography.labelMedium,
                    color = LuxeAccent,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Placed on ${dateFormat.format(Date(currentOrder.timestamp))}",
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
                        Text(currentOrder.status, style = Typography.bodyLarge, color = LuxeAccent, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Estimated delivery: 5-7 business days", style = Typography.bodyMedium, color = LuxeSecondaryText)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "SHIPPING DETAILS",
                    style = Typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = LuxeText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(currentOrder.phoneNumber, style = Typography.bodyLarge, color = LuxeText)
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "PAYMENT",
                    style = Typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = LuxeText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Total Amount: KES ${String.format("%.2f", currentOrder.totalAmount)}", style = Typography.bodyLarge, color = LuxeText)

                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    "ITEMS",
                    style = Typography.labelSmall,
                    letterSpacing = 2.sp,
                    color = LuxeText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                currentOrder.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.name, modifier = Modifier.weight(1f), style = Typography.bodyMedium, color = LuxeText)
                        Text("x${item.quantity}", style = Typography.bodyMedium, color = LuxeSecondaryText)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("KES ${String.format("%.2f", item.price * item.quantity)}", style = Typography.bodyMedium, color = LuxeText)
                    }
                }
            }
        }
    }
}
