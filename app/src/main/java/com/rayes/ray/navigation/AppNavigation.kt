package com.rayes.ray.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rayes.ray.ui.theme.screens.login.LogIn
import com.rayes.ray.ui.theme.screens.register.Register
import com.rayes.ray.ui.theme.screens.home.Home
import com.rayes.ray.ui.theme.screens.splash.Splash
import com.rayes.ray.ui.theme.screens.productdetail.ProductDetail
import com.rayes.ray.ui.theme.screens.introduction.Introduction
import com.rayes.ray.ui.theme.screens.cart.CartScreen
import com.rayes.ray.ui.theme.screens.checkout.CheckoutScreen
import com.rayes.ray.ui.theme.screens.payment.MpesaPushScreen
import com.rayes.ray.ui.theme.screens.collections.CollectionsScreen
import com.rayes.ray.ui.theme.screens.orders.OrderHistoryScreen
import com.rayes.ray.ui.theme.screens.orders.OrderConfirmationScreen
import com.rayes.ray.ui.theme.screens.wishlist.WishlistScreen
import com.rayes.ray.ui.theme.screens.profile.ProfileScreen
import com.rayes.ray.ui.theme.screens.profile.ShippingAddressScreen
import com.rayes.ray.ui.theme.screens.profile.PaymentMethodsScreen
import com.rayes.ray.ui.theme.screens.productlist.ProductListScreen
import com.rayes.ray.ui.theme.screens.login.ForgotPasswordScreen
import com.rayes.ray.ui.theme.screens.search.SearchScreen
import com.rayes.ray.ui.theme.screens.onboarding.StyleQuizScreen
import com.rayes.ray.ui.theme.screens.settings.SettingsScreen
import com.rayes.ray.ui.theme.screens.support.SupportScreen
import com.rayes.ray.ui.theme.screens.orders.OrderDetailsScreen
import com.rayes.ray.ui.theme.screens.about.AboutScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes_Splash
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = startDestination
    ) {
        
        composable(Routes_Splash) { Splash(navController) }
        composable(Routes_LogIn) { LogIn(navController) }
        composable(Routes_Register) { Register(navController) }
        composable(Routes_Introduction) { Introduction(navController) }
        composable(Routes_ForgotPassword) { ForgotPasswordScreen(navController) }
        composable(Routes_StyleQuiz) { StyleQuizScreen(navController) }

        
        composable(Routes_Home) { Home(navController) }
        composable(Routes_Search) { SearchScreen(navController) }
        composable(Routes_Wishlist) { WishlistScreen(navController) }
        composable(Routes_Cart) { CartScreen(navController) }
        composable(Routes_Profile) { ProfileScreen(navController) }

        
        composable(
            route = "$Routes_ProductDetails/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            ProductDetail(navController, productId)
        }
        composable(Routes_Collections) { CollectionsScreen(navController) }
        composable(
            route = "$Routes_ProductList/{category}",
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category")
            ProductListScreen(navController, category)
        }

        
        composable(Routes_Checkout) { CheckoutScreen(navController) }
        composable(Routes_MpesaPush) { MpesaPushScreen(navController) }
        composable(
            route = "$Routes_MpesaPush/{phoneNumber}/{amount}",
            arguments = listOf(
                navArgument("phoneNumber") { type = NavType.StringType },
                navArgument("amount") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val phoneNumber = backStackEntry.arguments?.getString("phoneNumber") ?: ""
            val amount = backStackEntry.arguments?.getString("amount")?.toDoubleOrNull() ?: 0.0
            MpesaPushScreen(navController, phoneNumber, amount)
        }
        composable(Routes_OrderConfirmation) { OrderConfirmationScreen(navController) }
        composable(
            route = Routes_OrderConfirmation_WithId,
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderConfirmationScreen(navController, orderId)
        }

        
        composable(Routes_Orders) { OrderHistoryScreen(navController) }
        composable(
            route = "$Routes_OrderDetails/{orderId}",
            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
        ) { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
            OrderDetailsScreen(navController, orderId)
        }

        
        composable(Routes_ShippingAddress) { ShippingAddressScreen(navController) }
        composable(Routes_PaymentMethods) { PaymentMethodsScreen(navController) }

        
        composable(Routes_Settings) { SettingsScreen(navController) }
        composable(Routes_Support) { SupportScreen(navController) }
        composable(Routes_About) { AboutScreen(navController) }
        
        
        composable(Routes_FAQ) { SupportScreen(navController) }
        composable(Routes_Terms) { 
            AboutScreen(
                navController = navController, 
                title = "TERMS OF SERVICE",
                content = "By using Luxe Aura, you agree to our terms. We provide a platform for fashion discovery and purchase. All transactions are final once confirmed. We respect your intellectual property and expect the same. Users are responsible for maintaining account security."
            ) 
        }
        composable(Routes_Privacy) { 
            AboutScreen(
                navController = navController, 
                title = "PRIVACY POLICY",
                content = "Your privacy is important to us. Luxe Aura collects data to improve your shopping experience, including style preferences and contact information. We use Firebase for secure authentication and do not sell your personal data to third parties."
            ) 
        }
        composable(Routes_Help) { SupportScreen(navController) }
        composable(Routes_Feedback) { SupportScreen(navController) }
        composable(Routes_Notifications) { SettingsScreen(navController) }
    }
}
