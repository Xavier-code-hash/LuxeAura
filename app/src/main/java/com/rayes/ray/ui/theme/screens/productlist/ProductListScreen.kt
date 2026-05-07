package com.rayes.ray.ui.theme.screens.productlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterList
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
import com.rayes.ray.data.ProductViewModel
import com.rayes.ray.data.WishlistViewModel
import com.rayes.ray.models.Product
import com.rayes.ray.navigation.Routes_ProductDetails
import com.rayes.ray.ui.theme.*
import com.rayes.ray.ui.theme.screens.home.FilterBottomSheet
import com.rayes.ray.ui.theme.screens.home.ProductItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    navController: NavHostController,
    category: String?,
    viewModel: ProductViewModel = viewModel(),
    wishlistViewModel: WishlistViewModel = viewModel()
) {
    // Set category in ViewModel when screen opens
    viewModel.onCategorySelected(category)

    val products by viewModel.products.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val isSearchingOnline by viewModel.isSearchingOnline.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val availableCategories by viewModel.availableCategories.collectAsState()
    val availableMaterials by viewModel.availableMaterials.collectAsState()
    var showFilterSheet by remember { mutableStateOf(false) }

    val wishlistItems by wishlistViewModel.wishlistItems.collectAsState()
    val wishlistedIds = remember(wishlistItems) { wishlistItems.map { it.id }.toSet() }

    ProductListContent(
        products = products,
        isRefreshing = isRefreshing && products.isEmpty(),
        isSearchingOnline = isSearchingOnline,
        category = category,
        wishlistedIds = wishlistedIds,
        onBack = {
            viewModel.clearFilters()
            navController.popBackStack()
        },
        onProductClick = { product ->
            navController.navigate("$Routes_ProductDetails/${product.id}")
        },
        onFilterClick = { showFilterSheet = true },
        onWishlistToggle = { wishlistViewModel.toggleWishlist(it) }
    )

    if (showFilterSheet) {
        FilterBottomSheet(
            state = filterState,
            materials = availableMaterials,
            onMaterial = { viewModel.onMaterialSelected(it) },
            onClear = { viewModel.clearFilters() },
            onDismiss = { showFilterSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListContent(
    products: List<Product>,
    isRefreshing: Boolean,
    isSearchingOnline: Boolean = false,
    category: String?,
    wishlistedIds: Set<String> = emptySet(),
    onBack: () -> Unit,
    onProductClick: (Product) -> Unit,
    onFilterClick: () -> Unit,
    onWishlistToggle: (Product) -> Unit = {}
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = (category ?: "ALL ITEMS").uppercase(),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = LuxePrimaryText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back", tint = LuxePrimaryText)
                    }
                },
                actions = {
                    IconButton(onClick = onFilterClick) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = LuxePrimaryText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxeBackground)
            )
        },
        containerColor = LuxeBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (products.isEmpty() && !isRefreshing) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No items found in this collection.", color = LuxeSecondaryText)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(products) { product ->
                        Box {
                            ProductItem(product) {
                                onProductClick(product)
                            }
                            
                            val isWishlisted = wishlistedIds.contains(product.id)
                            IconButton(
                                onClick = { onWishlistToggle(product) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(32.dp)
                                    .background(Color.White.copy(alpha = 0.7f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Wishlist",
                                    tint = if (isWishlisted) LuxeInteractive else LuxePrimaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Show a full-screen spinner only while loading with NO cached data
            if (isRefreshing && products.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = LuxePrimaryCTA
                )
            }
            
            // Subtle background refresh indicator when cached data is visible
            if (isSearchingOnline && products.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = LuxePrimaryCTA,
                    trackColor = LuxePrimaryCTA.copy(alpha = 0.1f)
                )
            }
        }
    }
}
