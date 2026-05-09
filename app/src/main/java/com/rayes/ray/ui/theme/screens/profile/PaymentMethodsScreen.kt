package com.rayes.ray.ui.theme.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.PaymentViewModel
import com.rayes.ray.models.PaymentMethod
import com.rayes.ray.models.PaymentType
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(navController: NavHostController, viewModel: PaymentViewModel = viewModel()) {
    val methods by viewModel.paymentMethods.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("PAYMENT METHODS", style = Typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = LuxeText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = LuxeText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxeBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = LuxeAccent,
                contentColor = Color.Black,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Method")
            }
        },
        containerColor = LuxeBackground
    ) { padding ->
        if (methods.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No payment methods saved", color = LuxeSecondaryText, style = Typography.bodyLarge)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxeAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ADD PAYMENT METHOD", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(methods) { method ->
                    PaymentMethodItem(
                        method = method,
                        onDelete = { viewModel.deletePaymentMethod(method) },
                        onSetDefault = { viewModel.setDefault(method.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddPaymentDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { type, label, detail ->
                viewModel.addPaymentMethod(PaymentMethod(type = type, label = label, detail = detail))
                showAddDialog = false
            }
        )
    }
}

@Composable
fun PaymentMethodItem(method: PaymentMethod, onDelete: () -> Unit, onSetDefault: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = LuxeSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (method.isDefault) LuxeAccent else LuxeDivider)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (method.type == PaymentType.MPESA) Icons.Default.PhoneAndroid else Icons.Default.Payment,
                contentDescription = null,
                tint = LuxeAccent,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(method.label.uppercase(), style = Typography.labelMedium, color = LuxeText)
                Text(method.detail, style = Typography.bodySmall, color = LuxeSecondaryText)
                if (method.isDefault) {
                    Text("DEFAULT", style = Typography.labelSmall, color = LuxeAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            if (!method.isDefault) {
                IconButton(onClick = onSetDefault) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Set Default", tint = LuxePlaceholderText, modifier = Modifier.size(20.dp))
                }
            }
            
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun AddPaymentDialog(onDismiss: () -> Unit, onConfirm: (PaymentType, String, String) -> Unit) {
    var type by remember { mutableStateOf(PaymentType.MPESA) }
    var label by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ADD PAYMENT METHOD", style = Typography.labelMedium, color = LuxeText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = type == PaymentType.MPESA, 
                        onClick = { type = PaymentType.MPESA },
                        colors = RadioButtonDefaults.colors(selectedColor = LuxeAccent, unselectedColor = LuxeSecondaryText)
                    )
                    Text("M-Pesa", color = LuxeText, style = Typography.bodyMedium)
                    Spacer(modifier = Modifier.width(24.dp))
                    RadioButton(
                        selected = type == PaymentType.CARD, 
                        onClick = { type = PaymentType.CARD },
                        colors = RadioButtonDefaults.colors(selectedColor = LuxeAccent, unselectedColor = LuxeSecondaryText)
                    )
                    Text("Card", color = LuxeText, style = Typography.bodyMedium)
                }
                
                SettingsTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = "Label (e.g. My Phone)"
                )
                
                SettingsTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = if (type == PaymentType.MPESA) "Phone Number" else "Card Number"
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (label.isNotBlank() && detail.isNotBlank()) onConfirm(type, label, detail) },
                enabled = label.isNotBlank() && detail.isNotBlank()
            ) {
                Text("SAVE", color = LuxeAccent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = LuxeSecondaryText)
            }
        },
        containerColor = LuxeSurface
    )
}
