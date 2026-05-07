package com.rayes.ray.ui.theme.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.rayes.ray.R
import com.rayes.ray.data.ProductViewModel
import com.rayes.ray.models.Product
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*
import com.rayes.ray.ui.theme.components.VideoHeader
import com.rayes.ray.utils.toKsh
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.staggeredgrid.items as staggeredItems

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(navController: NavHostController, viewModel: ProductViewModel = viewModel()) {
    val products by viewModel.products.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = LuxeBackground,
                drawerShape = RectangleShape,
                modifier = Modifier.width(300.dp)
            ) {
                LuxeFilterContent(
                    filterState = filterState,
                    availableMaterials = viewModel.availableMaterials.collectAsState().value,
                    availableOccasions = viewModel.availableOccasions.collectAsState().value,
                    onMaterialSelected = { viewModel.onMaterialSelected(it) },
                    onOccasionSelected = { viewModel.onOccasionSelected(it) },
                    onSustainabilityChanged = { viewModel.onSustainabilityChanged(it) },
                    onClearFilters = { viewModel.clearFilters() },
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "LUXE AURA",
                            style = Typography.titleLarge,
                            letterSpacing = 6.sp,
                            color = LuxeText
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Tune, contentDescription = "Filters", tint = LuxePrimaryCTA)
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate(Routes_Search) }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = LuxePrimaryText)
                        }
                        IconButton(onClick = { navController.navigate(Routes_Cart) }) {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = "Cart", tint = LuxePrimaryText)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = LuxeBackground)
                )
            },
            bottomBar = {
                LuxeBottomNavBar(currentRoute = Routes_Home, onNavigate = { route ->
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
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalItemSpacing = 16.dp
            ) {
                // 1. Editorial Hero Section
                item(span = StaggeredGridItemSpan.FullLine) {
                    LuxeVideoHero(onExplore = { navController.navigate(Routes_Collections) })
                }

                // 2. Discover Section (Categories)
                item(span = StaggeredGridItemSpan.FullLine) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "SHOP BY CATEGORY",
                            style = Typography.labelSmall,
                            letterSpacing = 2.sp,
                            color = LuxeSecondaryText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LuxeCategoryRow(onCategoryClick = { cat ->
                            navController.navigate("${Routes_ProductList}/$cat")
                        })
                    }
                }

                // 3. Style Quiz Banner
                item(span = StaggeredGridItemSpan.FullLine) {
                    LuxeStyleQuizPromo(onClick = { navController.navigate(Routes_StyleQuiz) })
                }

                // 4. Featured Collections Header
                item(span = StaggeredGridItemSpan.FullLine) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            "THE CURATED COLLECTION",
                            style = Typography.labelMedium,
                            letterSpacing = 2.sp,
                            color = LuxePrimaryText
                        )
                        Text(
                            "VIEW ALL",
                            style = Typography.labelSmall,
                            color = LuxeSavingsBadge,
                            modifier = Modifier.clickable { navController.navigate(Routes_Collections) }
                        )
                    }
                }

                // 5. Product Grid
                staggeredItems(products, key = { it.id }) { product ->
                    BentoProductItem(product) {
                        navController.navigate("$Routes_ProductDetails/${product.id}")
                    }
                }
            }
        }
    }
}

@Composable
fun LuxeCategoryRow(onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        Triple("Jewelry", "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?q=80&w=2070", "Jewelry"),
        Triple("Apparel", "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?q=80&w=2070", "Apparel"),
        Triple("Shoes", "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?q=80&w=2080", "Shoes"),
        Triple("Bags", "https://images.unsplash.com/photo-1584917865442-de89df76afd3?q=80&w=1935", "Bags")
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        items(categories) { (name, img, key) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onCategoryClick(key) }
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(LuxeCardBackground)
                ) {
                    AsyncImage(
                        model = img,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(name.uppercase(), style = Typography.labelSmall, fontSize = 10.sp, letterSpacing = 1.sp, color = LuxePrimaryText)
            }
        }
    }
}

@Composable
fun LuxeStyleQuizPromo(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = LuxeAccentBackground),
        border = androidx.compose.foundation.BorderStroke(1.dp, LuxeCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "FIND YOUR AURA",
                    style = Typography.labelSmall,
                    color = LuxePrimaryCTA,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "TAKE OUR STYLE QUIZ FOR PERSONALIZED RECOMMENDATIONS",
                    style = Typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 20.sp,
                    color = LuxePrimaryText
                )
            }
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = LuxePrimaryCTA)
        }
    }
}

@Composable
fun LuxeVideoHero(onExplore: () -> Unit) {
    LuxeCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp) // Slightly taller for more impact
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            VideoHeader(
                videoUrl = "https://assets.mixkit.co/videos/preview/mixkit-fashion-model-posing-in-a-golden-dress-40436-large.mp4",
                modifier = Modifier.fillMaxSize()
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(32.dp)
            ) {
                Text(
                    "COLLECTION 2025",
                    style = Typography.labelSmall.copy(letterSpacing = 4.sp),
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "THE GOLDEN ERA",
                    style = Typography.displayLarge.copy(
                        fontSize = 44.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.ExtraLight
                    ),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(28.dp))
                LuxeGoldButton(
                    onClick = onExplore,
                    text = "EXPLORE NOW",
                    modifier = Modifier.width(180.dp)
                )
            }
        }
    }
}

@Composable
fun BentoProductItem(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp), // More rounded for modern look
        colors = CardDefaults.cardColors(containerColor = LuxeSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, LuxeDivider.copy(alpha = 0.3f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.85f) // More vertical editorial look
            ) {
                AsyncImage(
                    model = product.mainImageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = (product.name ?: "Unknown").uppercase(),
                    style = Typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = LuxePrimaryText,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Text(
                    text = product.price.toKsh(),
                    style = Typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = LuxePrimaryCTA
                )
            }
        }
    }
}

@Composable
fun LuxeFilterContent(
    filterState: com.rayes.ray.data.FilterState,
    availableMaterials: List<String>,
    availableOccasions: List<String>,
    onMaterialSelected: (String?) -> Unit,
    onOccasionSelected: (String?) -> Unit,
    onSustainabilityChanged: (Int) -> Unit,
    onClearFilters: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("FILTERS", style = Typography.labelMedium, letterSpacing = 2.sp, color = LuxePrimaryText)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = LuxePrimaryText)
            }
        }

        LuxeDivider(modifier = Modifier.padding(vertical = 16.dp))

        // Material
        Text("MATERIAL", style = Typography.labelSmall, color = LuxeSecondaryText)
        Spacer(modifier = Modifier.height(16.dp))
        availableMaterials.forEach { material ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMaterialSelected(if (filterState.selectedMaterial == material) null else material) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = filterState.selectedMaterial == material,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = LuxePrimaryCTA)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(material, style = Typography.bodyLarge, color = LuxePrimaryText)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        LuxeButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
            text = "SHOW RESULTS"
        )
        Spacer(modifier = Modifier.height(12.dp))
        LuxeOutlinedButton(
            onClick = onClearFilters,
            modifier = Modifier.fillMaxWidth(),
            text = "RESET"
        )
    }
}

// Compatibility Aliases
@Composable fun ProductItem(product: Product, onClick: () -> Unit) = BentoProductItem(product, onClick)
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun FilterBottomSheet(state: com.rayes.ray.data.FilterState, materials: List<String>, onMaterial: (String?) -> Unit, onClear: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = LuxeBackground, shape = RectangleShape) {
        LuxeFilterContent(state, materials, emptyList(), onMaterial, {}, {}, onClear, onDismiss)
    }
}
