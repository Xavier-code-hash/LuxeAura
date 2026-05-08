package com.rayes.ray.ui.theme.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.rayes.ray.R
import com.rayes.ray.data.AuthViewModel
import com.rayes.ray.navigation.Routes_ForgotPassword
import com.rayes.ray.navigation.Routes_Register
import com.rayes.ray.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogIn(navController: NavHostController, authViewModel: AuthViewModel = viewModel()) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxeBackground)
    ) {
        
        Image(
            painter = painterResource(id = R.drawable.background1),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.5f
        )

        // Dark gradient overlay for better text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.3f),
                            Color.Black.copy(alpha = 0.7f)
                        )
                    )
                )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(100.dp))
            
            
            Text(
                text = "LUXE AURA",
                style = Typography.displayLarge.copy(
                    fontSize = 48.sp,
                    letterSpacing = 12.sp,
                    fontWeight = FontWeight.ExtraLight
                ),
                color = LuxePrimaryText
            )
            
            Text(
                text = "EST. 2025",
                style = Typography.labelSmall.copy(
                    letterSpacing = 6.sp,
                    color = LuxeSecondaryText,
                    fontWeight = FontWeight.Light
                ),
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(80.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Welcome Back",
                    style = Typography.headlineLarge,
                    color = LuxePrimaryText
                )
                Text(
                    text = "Sign in to continue your journey of elegance.",
                    style = Typography.bodyMedium,
                    color = LuxeSecondaryText,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            
            LuxeInputField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                icon = Icons.Default.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )

            Spacer(modifier = Modifier.height(20.dp))

            LuxeInputField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                icon = Icons.Default.Lock,
                isPassword = true,
                passwordVisible = passwordVisible,
                onPasswordToggle = { passwordVisible = !passwordVisible },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
            )

            
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = "Forgot Password?",
                    style = Typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = LuxePrimaryCTA,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .clickable { navController.navigate(Routes_ForgotPassword) }
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            
            LuxeGoldButton(
                onClick = { authViewModel.login(context, navController, email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                text = "SIGN IN",
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = LuxeDivider.copy(alpha = 0.5f))
                Text(
                    text = "OR",
                    style = Typography.labelSmall,
                    color = LuxeSecondaryText,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = LuxeDivider.copy(alpha = 0.5f))
            }

            Spacer(modifier = Modifier.height(32.dp))

            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New to Aura?",
                    style = Typography.bodyMedium,
                    color = LuxeSecondaryText
                )
                Text(
                    text = " Create an account",
                    style = Typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = LuxePrimaryCTA,
                    modifier = Modifier.clickable { navController.navigate(Routes_Register) }
                )
            }
            
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LogInPreview() {
    LuxeAuraTheme {
        LogIn(rememberNavController())
    }
}
