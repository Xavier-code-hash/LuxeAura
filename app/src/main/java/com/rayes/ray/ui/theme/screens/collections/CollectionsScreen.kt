package com.rayes.ray.ui.theme.screens.collections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*

data class CollectionItem(
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val categoryKey: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionsScreen(navController: NavHostController) {
    val collections = listOf(
        CollectionItem("Fine Jewelry", "Exquisite 18K Gold & Diamonds", "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?q=80&w=2070", "Jewelry"),
        CollectionItem("Luxury Apparel", "High-fashion tailored pieces", "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?q=80&w=2070", "Apparel"),
        CollectionItem("Premium Shoes", "Crafted for elegance", "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?q=80&w=2080", "Shoes"),
        CollectionItem("Statement Bags", "Timeless leather craftsmanship", "https://images.unsplash.com/photo-1584917865442-de89df76afd3?q=80&w=1935", "Bags"),
        CollectionItem("Timepieces", "Precision meets luxury", "https://images.unsplash.com/photo-1524592094714-0f0654e20314?q=80&w=1999", "Timepieces")
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("COLLECTIONS", style = Typography.labelMedium, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = LuxeBackground)
            )
        },
        bottomBar = {
            LuxeBottomNavBar(currentRoute = Routes_Collections, onNavigate = { route ->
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            items(collections) { item ->
                CollectionHeroCard(item) {
                    navController.navigate("${Routes_ProductList}/${item.categoryKey}")
                }
            }
        }
    }
}

@Composable
fun CollectionHeroCard(item: CollectionItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        LuxeCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = item.title.uppercase(),
                    style = Typography.labelMedium,
                    letterSpacing = 2.sp,
                    color = LuxeText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    style = Typography.bodyMedium,
                    color = LuxeSecondaryText
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = LuxeAccent)
        }
    }
}
