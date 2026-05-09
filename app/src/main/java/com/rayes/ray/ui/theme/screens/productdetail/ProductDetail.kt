package com.rayes.ray.ui.theme.screens.productdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.rayes.ray.data.CartViewModel
import com.rayes.ray.data.ProductViewModel
import com.rayes.ray.data.WishlistViewModel
import com.rayes.ray.models.Product
import com.rayes.ray.navigation.Routes_Cart
import com.rayes.ray.ui.theme.*
import com.rayes.ray.utils.AnalyticsHelper
import com.rayes.ray.utils.toKsh

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetail(
    navController: NavHostController,
    productId: String?,
    cartViewModel: CartViewModel = viewModel(),
    wishlistViewModel: WishlistViewModel = viewModel(),
    productViewModel: ProductViewModel = viewModel()
) {
    var product by remember { mutableStateOf<Product?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(productId) {
        productId?.let {
            product = productViewModel.getProductById(it)
            isLoading = false
            product?.let { p ->
                AnalyticsHelper.logProductView(p)
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(LuxeBackground), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = LuxePrimaryCTA)
        }
    } else {
        val currentProduct = product
        if (currentProduct == null) {
            Box(modifier = Modifier.fillMaxSize().background(LuxeBackground), contentAlignment = Alignment.Center) {
                Text("Item not found", style = Typography.bodyLarge, color = LuxePrimaryText)
            }
        } else {
            val isWishlisted by wishlistViewModel.isWishlisted(currentProduct.id).collectAsState(initial = false)
            
            Box(modifier = Modifier.fillMaxSize().background(LuxeBackground)) {
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    
                    Box(modifier = Modifier.fillMaxWidth().height(650.dp).background(LuxeSurface)) {
                        AsyncImage(
                            model = currentProduct.mainImageUrl,
                            contentDescription = currentProduct.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "AURA",
                                style = Typography.displayLarge,
                                fontSize = 80.sp,
                                letterSpacing = 20.sp,
                                color = LuxePrimaryCTA.copy(alpha = 0.05f)
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(Color.Black.copy(alpha = 0.3f), Color.Transparent)
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LuxeBackground)
                            .padding(horizontal = 28.dp, vertical = 32.dp)
                    ) {
                        Text(
                            text = currentProduct.name.uppercase(),
                            style = Typography.displayLarge.copy(
                                fontSize = 30.sp,
                                letterSpacing = 2.sp,
                                lineHeight = 38.sp
                            ),
                            color = LuxePrimaryText
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = currentProduct.price.toKsh(),
                            style = Typography.headlineLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = LuxePrimaryCTA
                            )
                        )

                        LuxeDivider(modifier = Modifier.padding(vertical = 32.dp))

                        Text(
                            text = "PRODUCT ESSENCE",
                            style = Typography.labelSmall,
                            color = LuxeSecondaryText,
                            letterSpacing = 3.sp
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = currentProduct.description ?: "No description available.",
                            style = Typography.bodyLarge.copy(
                                lineHeight = 28.sp,
                                color = LuxePrimaryText.copy(alpha = 0.8f)
                            )
                        )

                        Spacer(modifier = Modifier.height(40.dp))

                        DetailRow("MATERIAL", (currentProduct.material ?: "Other").uppercase())
                        DetailRow("OCCASION", (currentProduct.occasion ?: "Daily Luxury").uppercase())
                        DetailRow("SUSTAINABILITY", "${currentProduct.sustainabilityRating ?: 0}% CERTIFIED")

                        Spacer(modifier = Modifier.height(140.dp)) 
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Back", tint = LuxePrimaryText)
                    }
                    IconButton(
                        onClick = { wishlistViewModel.toggleWishlist(currentProduct) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.9f))
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) LuxeInteractive else LuxeSecondaryText
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, LuxeDivider.copy(alpha = 0.3f))
                ) {
                    Box(modifier = Modifier.padding(24.dp).navigationBarsPadding()) {
                        LuxeGoldButton(
                            onClick = {
                                cartViewModel.addItem(currentProduct, 1)
                                AnalyticsHelper.logAddToCart(currentProduct)
                                navController.navigate(Routes_Cart)
                            },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            text = "ADD TO BAG",
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = Typography.labelSmall, color = LuxeSecondaryText)
        Text(value, style = Typography.labelSmall, color = LuxePrimaryText, fontWeight = FontWeight.Medium)
    }
}
