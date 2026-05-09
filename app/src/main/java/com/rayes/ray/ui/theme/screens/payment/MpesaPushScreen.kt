package com.rayes.ray.ui.theme.screens.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.CartViewModel
import com.rayes.ray.data.PaymentViewModel
import com.rayes.ray.navigation.Routes_Home
import com.rayes.ray.navigation.Routes_OrderConfirmation
import com.rayes.ray.ui.theme.*

@Composable
fun MpesaPushScreen(
    navController: NavHostController,
    phoneNumber: String = "",
    amount: Double = 0.0,
    viewModel: PaymentViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel()
) {
    val status by viewModel.paymentStatus.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()

    LaunchedEffect(cartItems) {
        if (cartItems.isNotEmpty() && phoneNumber.isNotEmpty() && amount > 0 && status is PaymentViewModel.PaymentStatus.Idle) {
            viewModel.triggerMpesaPush(phoneNumber, amount, cartItems)
        }
    }

    Scaffold(
        containerColor = LuxeBackground
    ) { innerPadding ->
        MpesaPushContent(
            status = status,
            amount = amount,
            onBackToHome = {
                viewModel.resetStatus()
                navController.navigate(Routes_Home) {
                    popUpTo(Routes_Home) { inclusive = true }
                }
            },
            onViewOrder = {
                viewModel.resetStatus()
                navController.navigate(Routes_OrderConfirmation) {
                    popUpTo(Routes_Home)
                }
            },
            onTryAgain = {
                viewModel.resetStatus()
                navController.popBackStack()
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun MpesaPushContent(
    status: PaymentViewModel.PaymentStatus,
    modifier: Modifier = Modifier,
    amount: Double = 0.0,
    onBackToHome: () -> Unit,
    onViewOrder: () -> Unit,
    onTryAgain: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LuxeBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            when (status) {
                is PaymentViewModel.PaymentStatus.Idle,
                is PaymentViewModel.PaymentStatus.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(64.dp),
                        color = LuxeAccent,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = "AWAITING AUTHENTICATION",
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = LuxeText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Please check your phone for the M-Pesa prompt and enter your PIN to complete the purchase.",
                        style = Typography.bodyMedium,
                        color = LuxeSecondaryText,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                    if (amount > 0) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "KSH ${amount.toLong()}",
                            style = Typography.headlineLarge,
                            color = LuxeAccent
                        )
                    }
                }
                is PaymentViewModel.PaymentStatus.PushSent -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Push Sent",
                        tint = LuxeAccent,
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "STK PUSH SENT",
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = LuxeText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "The payment prompt has been sent to your phone. Once you enter your PIN, your order will be processed automatically.",
                        style = Typography.bodyMedium,
                        color = LuxeSecondaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                    LuxeGoldButton(
                        onClick = onViewOrder,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        text = "VIEW ORDER STATUS"
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = onBackToHome) {
                        Text("RETURN TO HOME", style = Typography.labelSmall, color = LuxeSecondaryText, letterSpacing = 1.sp)
                    }
                }
                is PaymentViewModel.PaymentStatus.Error -> {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error",
                        tint = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "PAYMENT FAILED",
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = LuxeText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = status.message,
                        style = Typography.bodyMedium,
                        color = LuxeSecondaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                    LuxeButton(
                        onClick = onTryAgain,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        text = "TRY AGAIN"
                    )
                }
            }
        }
    }
}
