package com.rayes.ray.ui.theme.screens.introduction

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.rayes.ray.R
import com.rayes.ray.navigation.Routes_LogIn
import com.rayes.ray.ui.theme.*
import kotlinx.coroutines.launch
import coil.compose.AsyncImage

data class OnboardingPage(
    val title: String,
    val description: String,
    val imageUrl: String
)

@Composable
fun Introduction(navController: NavHostController) {
    val pages = listOf(
        OnboardingPage(
            title = "Exquisite Collections",
            description = "Discover a curated world of fine jewelry and high-fashion pieces designed for those who appreciate the finer things.",
            imageUrl = "https://images.unsplash.com/photo-1515562141207-7a88fb7ce338?q=80&w=1000&auto=format&fit=crop"
        ),
        OnboardingPage(
            title = "Timeless Sophistication",
            description = "Experience the perfect harmony of modern innovation and classic elegance in every meticulously crafted detail.",
            imageUrl = "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?q=80&w=1000&auto=format&fit=crop"
        ),
        OnboardingPage(
            title = "Refined Personal Style",
            description = "Elevate your presence with exclusive pieces that mirror your unique grace and unparalleled standards.",
            imageUrl = "https://images.unsplash.com/photo-1523293182086-7651a899d37f?q=80&w=1000&auto=format&fit=crop"
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(IntroGradientStart, IntroGradientEnd)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(0.75f)
                    .fillMaxWidth()
            ) { position ->
                OnboardingScreen(page = pages[position])
            }

            Column(
                modifier = Modifier
                    .weight(0.25f)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                
                Row(
                    Modifier
                        .padding(bottom = 32.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { iteration ->
                        val color = if (pagerState.currentPage == iteration) LuxePrimaryCTA else LuxeDivider
                        val width = if (pagerState.currentPage == iteration) 24.dp else 8.dp
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }

                if (pagerState.currentPage < pages.size - 1) {
                    LuxeGoldButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        text = "NEXT",
                        shape = RoundedCornerShape(32.dp),
                    )
                    
                    TextButton(
                        onClick = {
                            navController.navigate(Routes_LogIn) {
                                popUpTo(0)
                            }
                        },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text("SKIP", style = Typography.labelSmall, color = LuxeSecondaryText, letterSpacing = 2.sp)
                    }
                } else {
                    LuxeGoldButton(
                        onClick = {
                            navController.navigate(Routes_LogIn) {
                                popUpTo(0)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        text = "GET STARTED",
                        shape = RoundedCornerShape(32.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .weight(1f), 
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            AsyncImage(
                model = page.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = page.title.uppercase(),
            style = Typography.displayLarge,
            color = LuxePrimaryText,
            fontSize = 32.sp,
            textAlign = TextAlign.Center,
            letterSpacing = 6.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = page.description,
            style = Typography.bodyLarge,
            color = LuxeSecondaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 40.dp),
            lineHeight = 26.sp
        )
    }
}


@Preview
@Composable
fun IntroductionPreview() {
    Introduction(navController = rememberNavController())
}