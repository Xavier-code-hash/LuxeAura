package com.rayes.ray.ui.theme.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.rayes.ray.data.SearchViewModel
import com.rayes.ray.navigation.*
import com.rayes.ray.ui.theme.*
import com.rayes.ray.ui.theme.screens.home.BentoProductItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavHostController, viewModel: SearchViewModel = viewModel()) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            Surface(color = LuxeBackground) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = LuxeText)
                        }
                        
                        TextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onQueryChange(it) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 16.dp),
                            placeholder = { Text("SEARCH LUXE AURA", style = Typography.labelSmall, color = LuxePlaceholderText) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = LuxePrimaryCTA,
                                unfocusedIndicatorColor = LuxeInputBorder,
                                cursorColor = LuxePrimaryCTA
                            ),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                viewModel.onSearchExplicit(searchQuery)
                                focusManager.clearFocus()
                            })
                        )
                    }
                }
            }
        },
        bottomBar = {
            LuxeBottomNavBar(currentRoute = Routes_Search, onNavigate = { route ->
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
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (searchQuery.isEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    if (recentSearches.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("RECENT SEARCHES", style = Typography.labelSmall, color = LuxeSecondaryText, letterSpacing = 1.sp)
                                Text(
                                    "CLEAR", 
                                    style = Typography.labelSmall, 
                                    color = LuxePrimaryCTA,
                                    modifier = Modifier.clickable { viewModel.clearHistory() }
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        items(recentSearches.take(5)) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.onQueryChange(item.query) }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = LuxeInputBorder, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(item.query.uppercase(), style = Typography.bodyMedium, color = LuxePrimaryText)
                            }
                            LuxeDivider()
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                        Text("TRENDING COLLECTIONS", style = Typography.labelSmall, color = LuxeSecondaryText, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    val trending = listOf("GOLD JEWELRY", "SILK GOWNS", "MINIMALIST BAGS", "STATEMENT WATCHES")
                    items(trending) { term ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.onQueryChange(term) }
                                .padding(vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(term, style = Typography.bodyLarge, color = LuxePrimaryText, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ChevronRight, null, tint = LuxePrimaryCTA, modifier = Modifier.size(16.dp))
                        }
                        LuxeDivider()
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (isSearching && searchResults.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LuxePrimaryCTA)
                        }
                    } else if (searchResults.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("NO RESULTS FOUND", style = Typography.labelSmall, color = LuxeSecondaryText)
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(searchResults, key = { it.id }) { product ->
                                BentoProductItem(product) {
                                    navController.navigate("$Routes_ProductDetails/${product.id}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
