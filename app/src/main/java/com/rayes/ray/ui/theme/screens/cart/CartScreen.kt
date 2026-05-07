package com.rayes.ray.ui.theme.screens.cart

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.rayes.ray.R
import com.rayes.ray.data.CartViewModel
import com.rayes.ray.models.CartItem
import com.rayes.ray.navigation.*
import com.rayes.ray.navigation.Routes_Home
import com.rayes.ray.ui.theme.*
import com.rayes.ray.utils.toKsh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavHostController,
    viewModel: CartViewModel = viewModel()
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val totalPrice = cartItems.sumOf { it.price * it.quantity }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.cart_title).uppercase(), 
                        style = Typography.labelMedium,
                        letterSpacing = 2.sp,
                        color = LuxeText
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = stringResource(R.string.back), tint = LuxeText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxeBackground)
            )
        },
        bottomBar = {
            Column {
                if (cartItems.isNotEmpty()) {
                    LuxeCartBottomBar(totalPrice = totalPrice) {
                        navController.navigate(Routes_Checkout)
                    }
                }
                LuxeBottomNavBar(currentRoute = Routes_Cart, onNavigate = { route ->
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
            }
        },
        containerColor = LuxeBackground
    ) { padding ->
        if (cartItems.isEmpty()) {
            EmptyBagState(onExplore = { navController.navigate(Routes_Home) })
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(cartItems, key = { it.productId }) { item ->
                    LuxeBagItemCard(
                        item = item,
                        onIncrement = { viewModel.updateQuantity(item, 1) },
                        onDecrement = { if (item.quantity > 1) viewModel.updateQuantity(item, -1) },
                        onRemove = { viewModel.removeItem(item) }
                    )
                }
                item { LuxeDivider(modifier = Modifier.padding(vertical = 16.dp)) }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
fun EmptyBagState(onExplore: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxeBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text(
                "YOUR BAG IS EMPTY",
                style = Typography.labelMedium,
                letterSpacing = 2.sp,
                color = LuxeSecondaryText
            )
            Spacer(modifier = Modifier.height(32.dp))
            LuxeButton(
                onClick = onExplore,
                text = "EXPLORE COLLECTIONS"
            )
        }
    }
}

@Composable
fun LuxeBagItemCard(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LuxeCard(
            modifier = Modifier.size(100.dp)
        ) {
            AsyncImage(
                model = item.imageUrl,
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
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDecrement, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Remove, null, modifier = Modifier.size(14.dp), tint = LuxeText)
                }
                Text(
                    text = item.quantity.toString(),
                    style = Typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp),
                    color = LuxeText
                )
                IconButton(onClick = onIncrement, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp), tint = LuxeText)
                }
            }
        }
        
        IconButton(onClick = onRemove) {
            Icon(Icons.Default.Close, contentDescription = "Remove", tint = LuxeSecondaryText, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun LuxeCartBottomBar(totalPrice: Double, onCheckout: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = LuxeSurface,
        border = BorderStroke(1.dp, LuxeDivider.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier
            .padding(24.dp)
            .navigationBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOTAL", style = Typography.labelSmall, color = LuxeSecondaryText)
                Text(totalPrice.toKsh(), style = Typography.headlineLarge, color = LuxePrimaryText)
            }
            Spacer(modifier = Modifier.height(24.dp))
            LuxeGoldButton(
                onClick = onCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                text = "CONTINUE TO CHECKOUT",
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}



@Preview
@Composable
fun EmptyBagStatePreview() {
    EmptyBagState {  }

}


