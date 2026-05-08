package com.rayes.ray.ui.theme.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.AuthViewModel
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel()
) {
    val user by authViewModel.userData.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ACCOUNT", style = Typography.labelMedium, letterSpacing = 2.sp, color = LuxePrimaryText) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = LuxeBackground)
            )
        },
        bottomBar = {
            LuxeBottomNavBar(currentRoute = Routes_Profile, onNavigate = { route ->
                if (route in tabRoutes) {
                    navController.navigate(route) {
                        popUpTo(Routes_Home) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                } else {
                    navController.navigate(route)
                }
            })
        },
        containerColor = LuxeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp, horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(LuxeCardBackground)
                            .padding(2.dp)
                            .background(LuxeBackground, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user?.fullName?.take(1)?.uppercase() ?: "G",
                            style = Typography.displaySmall,
                            color = LuxePrimaryCTA
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = user?.fullName?.uppercase() ?: "GUEST USER",
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = LuxePrimaryText
                    )
                    Text(
                        text = user?.email ?: "Sign in to access your aura",
                        style = Typography.bodyMedium,
                        color = LuxeSecondaryText
                    )
                }
            }

            
            ProfileSectionHeader("MY STYLE")
            ProfileOptionItem(icon = Icons.Default.AutoAwesome, title = "Style Quiz Results", onClick = { navController.navigate(Routes_StyleQuiz) })
            ProfileOptionItem(icon = Icons.Default.FavoriteBorder, title = "Wishlist", onClick = { navController.navigate(Routes_Wishlist) })

            Spacer(modifier = Modifier.height(24.dp))
            ProfileSectionHeader("ORDERS & PAYMENTS")
            ProfileOptionItem(icon = Icons.Default.History, title = "Order History", onClick = { navController.navigate(Routes_Orders) })
            ProfileOptionItem(icon = Icons.Default.LocationOn, title = "Shipping Addresses", onClick = { navController.navigate(Routes_ShippingAddress) })
            ProfileOptionItem(icon = Icons.Default.Payment, title = "Payment Methods", onClick = { navController.navigate(Routes_PaymentMethods) })

            Spacer(modifier = Modifier.height(24.dp))
            ProfileSectionHeader("SETTINGS")
            ProfileOptionItem(icon = Icons.Default.Settings, title = "Account Settings", onClick = { navController.navigate(Routes_Settings) })
            ProfileOptionItem(icon = Icons.Default.SupportAgent, title = "Support & Help", onClick = { navController.navigate(Routes_Support) })
            ProfileOptionItem(icon = Icons.Default.Info, title = "About Luxe Aura", onClick = { navController.navigate(Routes_About) })

            Spacer(modifier = Modifier.height(48.dp))

            
            Box(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { authViewModel.logout(navController) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.Red.copy(alpha = 0.8f)
                    )
                ) {
                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "LOGOUT",
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun ProfileSectionHeader(title: String) {
    Text(
        text = title,
        style = Typography.labelSmall,
        color = LuxeSecondaryText,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
    )
}

@Composable
fun ProfileOptionItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = LuxeSurface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = LuxeSavingsBadge, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title.uppercase(), 
                style = Typography.bodyMedium, 
                letterSpacing = 1.sp,
                color = LuxePrimaryText,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LuxeDivider, modifier = Modifier.size(16.dp))
        }
    }
    LuxeDivider(modifier = Modifier.padding(horizontal = 24.dp))
}
