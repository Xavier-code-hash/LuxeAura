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
                title = { Text("PAYMENT METHODS", fontWeight = FontWeight.Bold, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AuraBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = AuraTeal,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Method")
            }
        },
        containerColor = AuraBackground
    ) { padding ->
        if (methods.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No payment methods saved", color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (method.type == PaymentType.MPESA) Icons.Default.PhoneAndroid else Icons.Default.Payment,
                contentDescription = null,
                tint = AuraTeal,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(method.label, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AuraDark)
                Text(method.detail, color = TextSecondary, fontSize = 14.sp)
                if (method.isDefault) {
                    Text("Default", color = AuraTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (!method.isDefault) {
                IconButton(onClick = onSetDefault) {
                    Icon(Icons.Default.CheckCircle, contentDescription = "Set Default", tint = TextHint)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f))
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
        title = { Text("Add Payment Method") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = type == PaymentType.MPESA, onClick = { type = PaymentType.MPESA })
                    Text("M-Pesa")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(selected = type == PaymentType.CARD, onClick = { type = PaymentType.CARD })
                    Text("Card")
                }
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (e.g. My Phone)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text(if (type == PaymentType.MPESA) "Phone Number" else "Card Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (label.isNotBlank() && detail.isNotBlank()) onConfirm(type, label, detail) },
                enabled = label.isNotBlank() && detail.isNotBlank()
            ) {
                Text("SAVE", color = AuraTeal)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL") }
        }
    )
}
