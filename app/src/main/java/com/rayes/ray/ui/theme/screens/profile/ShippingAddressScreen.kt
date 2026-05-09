package com.rayes.ray.ui.theme.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import com.rayes.ray.data.ShippingViewModel
import com.rayes.ray.models.ShippingAddress
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShippingAddressScreen(navController: NavHostController, viewModel: ShippingViewModel = viewModel()) {
    val addresses by viewModel.allAddresses.collectAsState(initial = emptyList())
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SHIPPING ADDRESSES", style = Typography.labelMedium, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = LuxeText) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = LuxeText)
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Address", tint = LuxeAccent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxeBackground)
            )
        },
        containerColor = LuxeBackground
    ) { padding ->
        if (addresses.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No saved addresses", color = LuxeSecondaryText, style = Typography.bodyLarge)
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxeAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ADD NEW ADDRESS", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(addresses) { address ->
                    AddressItemCard(
                        address = address,
                        onDelete = { viewModel.deleteAddress(address) },
                        onSetDefault = { viewModel.setDefaultAddress(address.id) }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddAddressDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { name, phone, addr, city, isDef ->
                    viewModel.addAddress(name, phone, addr, city, isDef)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddressItemCard(address: ShippingAddress, onDelete: () -> Unit, onSetDefault: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = LuxeSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (address.isDefault) LuxeAccent else LuxeDivider)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = address.fullName.uppercase(), style = Typography.labelMedium, color = LuxeText)
                if (address.isDefault) {
                    Surface(
                        color = LuxeAccent.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "DEFAULT",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = Typography.labelSmall,
                            fontSize = 10.sp,
                            color = LuxeAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = address.phoneNumber, style = Typography.bodyMedium, color = LuxeSecondaryText)
            Text(text = "${address.addressLine}, ${address.city}", style = Typography.bodyMedium, color = LuxeSecondaryText)
            
            Spacer(modifier = Modifier.height(20.dp))
            LuxeDivider()
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.clickable { if (!address.isDefault) onSetDefault() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (address.isDefault) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (address.isDefault) LuxeAccent else LuxePlaceholderText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SET AS DEFAULT",
                        style = Typography.labelSmall,
                        color = if (address.isDefault) LuxeAccent else LuxeSecondaryText
                    )
                }
                
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun AddAddressDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String, Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var addr by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ADD NEW ADDRESS", style = Typography.labelMedium, color = LuxeText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsTextField(value = name, onValueChange = { name = it }, label = "Full Name")
                SettingsTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
                SettingsTextField(value = addr, onValueChange = { addr = it }, label = "Address Line")
                SettingsTextField(value = city, onValueChange = { city = it }, label = "City")
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isDefault, 
                        onCheckedChange = { isDefault = it },
                        colors = CheckboxDefaults.colors(checkedColor = LuxeAccent, uncheckedColor = LuxeSecondaryText)
                    )
                    Text("Set as default address", style = Typography.bodyMedium, color = LuxeText)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, phone, addr, city, isDefault) },
                enabled = name.isNotBlank() && phone.isNotBlank() && addr.isNotBlank() && city.isNotBlank()
            ) {
                Text("ADD", color = LuxeAccent, fontWeight = FontWeight.Bold)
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

@Composable
fun SettingsTextField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = Typography.bodySmall) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = Typography.bodyMedium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LuxeAccent,
            unfocusedBorderColor = LuxeDivider,
            focusedLabelColor = LuxeAccent,
            unfocusedLabelColor = LuxeSecondaryText,
            cursorColor = LuxeAccent,
            focusedTextColor = LuxeText,
            unfocusedTextColor = LuxeText
        ),
        singleLine = true,
        shape = RoundedCornerShape(8.dp)
    )
}
