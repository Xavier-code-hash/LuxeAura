package com.rayes.ray.ui.theme.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.rayes.ray.data.AuthViewModel
import com.rayes.ray.navigation.Routes_Home
import com.rayes.ray.navigation.Routes_Introduction
import com.rayes.ray.ui.theme.*
import kotlinx.coroutines.delay
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.FilterQuality

@Composable
fun Splash(navController: NavHostController, authViewModel: AuthViewModel = viewModel()) {
    var startAnimation by remember { mutableStateOf(false) }
    var storyIndex by remember { mutableStateOf(0) }
    
    val stories = listOf(
        "Elegance Redefined",
        "Timeless Craftsmanship",
        "Your Aura, Perfected"
    )

    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "alpha"
    )
    
    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.9f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "scale"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        for (i in stories.indices) {
            storyIndex = i
            delay(1000)
        }
        delay(500)
        if (authViewModel.isLoggedin()) {
            navController.navigate(Routes_Home) {
                popUpTo(0) { inclusive = true }
            }
        } else {
            navController.navigate(Routes_Introduction) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .alpha(alphaAnim)
                    .scale(scaleAnim)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?q=80&w=500&auto=format&fit=crop",
                    contentDescription = "Luxe Aura Jewelry Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "LUXE AURA",
                color = LuxePrimaryCTA,
                style = Typography.displayLarge,
                fontSize = 36.sp,
                letterSpacing = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(alphaAnim).scale(scaleAnim)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = stories[storyIndex].uppercase(),
                color = Color.White.copy(alpha = 0.7f),
                style = Typography.labelMedium,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(alphaAnim)
            )
        }
        
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "EST. 2026",
                color = Color.White.copy(alpha = 0.4f),
                style = Typography.labelSmall,
                letterSpacing = 3.sp,
                modifier = Modifier.alpha(alphaAnim)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LinearProgressIndicator(
                modifier = Modifier.width(120.dp).height(1.dp).alpha(alphaAnim * 0.5f),
                color = LuxePrimaryCTA,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashPreview() {
    Splash(rememberNavController())
}
