package com.rayes.ray.ui.theme.screens.wishlist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.rayes.ray.data.WishlistViewModel
import com.rayes.ray.models.WishlistItem
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*
import com.rayes.ray.utils.toKsh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
    navController: NavHostController,
    wishlistViewModel: WishlistViewModel = viewModel()
) {
    val wishlistItems by wishlistViewModel.wishlistItems.collectAsState(initial = emptyList())

    Scaffold(
        bottomBar = {
            LuxeBottomNavBar(currentRoute = Routes_Wishlist, onNavigate = { route ->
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
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "MY WISHLIST", 
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = LuxeText
                    ) 
                },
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
        if (wishlistItems.isEmpty()) {
            EmptyWishlistState()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(wishlistItems, key = { it.id }) { item ->
                    LuxeWishlistItemCard(
                        item = item,
                        onRemove = { wishlistViewModel.removeFromWishlist(item) },
                        onClick = {
                            navController.navigate("${Routes_ProductDetails}/${item.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyWishlistState() {
    Box(
        modifier = Modifier.fillMaxSize().background(LuxeBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(
                "YOUR WISHLIST IS EMPTY",
                style = Typography.labelMedium,
                letterSpacing = 2.sp,
                color = LuxeSecondaryText
            )
        }
    }
}

@Composable
fun LuxeWishlistItemCard(
    item: WishlistItem,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LuxeCard(
            modifier = Modifier.size(100.dp)
        ) {
            AsyncImage(
                model = item.mainImageUrl,
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = (item.name ?: "Unknown Product").uppercase(),
                style = Typography.labelSmall,
                color = LuxePrimaryText,
                maxLines = 1
            )
            Text(
                text = item.price.toKsh(),
                style = Typography.bodyMedium,
                color = LuxePrimaryCTA,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LuxeGoldButton(
                onClick = onClick,
                modifier = Modifier.height(32.dp),
                text = "VIEW",
                shape = RoundedCornerShape(14.dp)
            )
        }
        
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, contentDescription = "Remove", tint = LuxeSecondaryText, modifier = Modifier.size(18.dp))
        }
    }
}
