package com.rayes.ray.ui.theme.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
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

@Composable
fun Splash(navController: NavHostController, authViewModel: AuthViewModel = viewModel()) {
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1500),
        label = "alpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(3000)
        if (authViewModel.isLoggedin()) {
            navController.navigate(Routes_Home) {
                popUpTo(0)
            }
        } else {
            navController.navigate(Routes_Introduction) {
                popUpTo(0)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SplashGradientStart, SplashGradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "LUXE AURA",
                color = Color(0xFFFAF9F6), // Ivory
                style = Typography.displayLarge,
                fontSize = 48.sp,
                letterSpacing = 12.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.alpha(alphaAnim)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "THE ART OF ADORNMENT",
                color = Color(0xFFFAF9F6).copy(alpha = 0.8f), // Soft Ivory
                style = Typography.labelSmall,
                letterSpacing = 4.sp,
                modifier = Modifier.alpha(alphaAnim)
            )
        }
        
        Text(
            text = "EST. 2025",
            color = Color(0xFFFAF9F6).copy(alpha = 0.5f),
            style = Typography.labelSmall,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .alpha(alphaAnim)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashPreview() {
    Splash(rememberNavController())
}
