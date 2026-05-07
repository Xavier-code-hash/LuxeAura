package com.rayes.ray.ui.theme.screens.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.R
import com.rayes.ray.data.CartViewModel
import com.rayes.ray.navigation.Routes_MpesaPush
import com.rayes.ray.ui.theme.*
import com.rayes.ray.utils.toKsh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavHostController,
    cartViewModel: CartViewModel = viewModel()
) {
    val cartItems by cartViewModel.cartItems.collectAsState()
    val totalPrice = cartItems.sumOf { it.price * it.quantity }

    var phoneNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("CHECKOUT", style = Typography.labelMedium, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = LuxeBackground)
            )
        },
        containerColor = LuxeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Text(
                text = "SHIPPING DETAILS",
                style = Typography.labelSmall,
                color = LuxeSecondaryText,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            LuxeTextField(value = address, onValueChange = { address = it }, label = "STREET ADDRESS")
            Spacer(modifier = Modifier.height(12.dp))
            LuxeTextField(value = city, onValueChange = { city = it }, label = "CITY")

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "PAYMENT METHOD",
                style = Typography.labelSmall,
                color = LuxeSecondaryText,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            LuxeTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = "M-PESA PHONE NUMBER",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                placeholder = "07XX XXX XXX",
                leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = LuxeAccent, modifier = Modifier.size(18.dp)) }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Order Summary Card
            LuxeCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "ORDER SUMMARY",
                        style = Typography.labelSmall,
                        color = LuxePrimaryText,
                        letterSpacing = 1.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(item.name.uppercase(), style = Typography.bodySmall, color = LuxeSecondaryText, modifier = Modifier.weight(1f))
                            Text(item.price.toKsh(), style = Typography.bodySmall, color = LuxePrimaryText)
                        }
                    }

                    LuxeDivider(modifier = Modifier.padding(vertical = 16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL", style = Typography.labelMedium, letterSpacing = 1.sp, color = LuxePrimaryText)
                        Text(
                            totalPrice.toKsh(),
                            style = Typography.headlineLarge,
                            color = LuxePrimaryCTA
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            LuxeGoldButton(
                onClick = {
                    navController.navigate("$Routes_MpesaPush/$phoneNumber/${totalPrice.toLong()}")
                },
                enabled = phoneNumber.isNotEmpty() && address.isNotEmpty() && cartItems.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                text = "COMPLETE PURCHASE"
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun LuxeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = Typography.labelSmall) },
        placeholder = { if (placeholder.isNotEmpty()) Text(placeholder, style = Typography.labelSmall, color = LuxePlaceholderText) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        leadingIcon = leadingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LuxePrimaryCTA,
            unfocusedBorderColor = LuxeInputBorder,
            cursorColor = LuxePrimaryCTA,
            focusedLabelColor = LuxePrimaryCTA,
            unfocusedLabelColor = LuxeSecondaryText,
            focusedTextColor = LuxePrimaryText,
            unfocusedTextColor = LuxePrimaryText,
            focusedPlaceholderColor = LuxePlaceholderText,
            unfocusedPlaceholderColor = LuxePlaceholderText
        ),
        keyboardOptions = keyboardOptions,
        singleLine = true
    )
}
