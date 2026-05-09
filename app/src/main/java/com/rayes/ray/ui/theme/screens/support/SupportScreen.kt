package com.rayes.ray.ui.theme.screens.support

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(navController: NavHostController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }

    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("SEND FEEDBACK", style = Typography.labelMedium, color = LuxeText) },
            text = {
                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Tell us what you think...", color = LuxeSecondaryText) },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = LuxeDivider,
                        focusedBorderColor = LuxeAccent,
                        cursorColor = LuxeAccent
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    android.widget.Toast.makeText(context, "Feedback sent! Thank you.", android.widget.Toast.LENGTH_SHORT).show()
                    showFeedbackDialog = false
                    feedbackText = ""
                }) {
                    Text("SEND", color = LuxeAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) {
                    Text("CANCEL", color = LuxeSecondaryText)
                }
            },
            containerColor = LuxeSurface
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SUPPORT", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = LuxeText) },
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
                "HOW CAN WE HELP?",
                style = Typography.labelMedium,
                letterSpacing = 2.sp,
                color = LuxeAccent
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "FAQs",
                style = Typography.labelSmall,
                letterSpacing = 2.sp,
                color = LuxeText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            FAQItem("How do I track my order?") { 
                android.widget.Toast.makeText(context, "Go to Orders > Select Order > Track", android.widget.Toast.LENGTH_LONG).show()
            }
            FAQItem("What is the return policy?") { 
                android.widget.Toast.makeText(context, "14-day free returns on most items", android.widget.Toast.LENGTH_LONG).show()
            }
            FAQItem("How does M-Pesa payment work?") { 
                android.widget.Toast.makeText(context, "Enter number, confirm STK push on your phone", android.widget.Toast.LENGTH_LONG).show()
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                "CONTACT US",
                style = Typography.labelSmall,
                letterSpacing = 2.sp,
                color = LuxeText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            ContactItem(Icons.Default.Email, "Email Support") { 
                val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
                    data = android.net.Uri.parse("mailto:support@luxeaura.com")
                    putExtra(android.content.Intent.EXTRA_SUBJECT, "Luxe Aura Support Request")
                }
                try { context.startActivity(intent) } catch (e: Exception) {}
            }
            ContactItem(Icons.Default.Phone, "Call Us") { 
                val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                    data = android.net.Uri.parse("tel:+254700000000")
                }
                context.startActivity(intent)
            }
            ContactItem(Icons.Default.Chat, "Live Chat") { 
                android.widget.Toast.makeText(context, "Connecting to a style consultant...", android.widget.Toast.LENGTH_SHORT).show()
            }
            ContactItem(Icons.Default.Feedback, "Send Feedback") { 
                showFeedbackDialog = true
            }
        }
    }
}

@Composable
fun FAQItem(question: String, onClick: () -> Unit) {
    Text(
        text = "•  $question",
        style = Typography.bodyLarge,
        color = LuxeSecondaryText,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp)
    )
}

@Composable
fun ContactItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = LuxeSurface,
        shape = androidx.compose.ui.graphics.RectangleShape
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = LuxeAccent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(label, style = Typography.bodyLarge, color = LuxeText, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = LuxeSecondaryText)
        }
    }
}
