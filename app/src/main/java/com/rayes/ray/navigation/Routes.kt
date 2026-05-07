package com.rayes.ray.navigation

// Auth Flow
const val Routes_Splash = "splash"
const val Routes_Introduction = "introduction"
const val Routes_LogIn = "login"
const val Routes_Register = "register"
const val Routes_ForgotPassword = "forgot_password"

// Core Experience (The "Aura" Discovery)
const val Routes_Home = "home"
const val Routes_Collections = "collections" // High-end curated collections
const val Routes_ProductList = "product_list"
const val Routes_ProductDetails = "product_details"
const val Routes_CategoryList = "category_list"
const val Routes_SubCategoryList = "sub_category_list"
const val Routes_Search = "search"
const val Routes_StyleQuiz = "style_quiz"

// Shopping & Engagement
const val Routes_Cart = "cart"
const val Routes_Wishlist = "wishlist"
const val Routes_Checkout = "checkout"

// Kenyan Payment & Order Flow
const val Routes_MpesaPush = "mpesa_push" // Specialized for STK Push feedback
const val Routes_OrderConfirmation = "order_confirmation"
const val Routes_OrderConfirmation_WithId = "order_confirmation/{orderId}"
const val Routes_OrderDetails = "order_details"
const val Routes_Orders = "orders"
const val Routes_Payment = "payment"
const val Routes_PaymentMethods = "payment_methods"

// Profile & Personalization
const val Routes_Profile = "profile"
const val Routes_ShippingAddress = "shipping_address"
const val Routes_Settings = "settings"
const val Routes_Notifications = "notifications"

// Support & Legal
const val Routes_Support = "support"
const val Routes_FAQ = "faq"
const val Routes_Terms = "terms"
const val Routes_Privacy = "privacy"
const val Routes_About = "about"
const val Routes_Contact = "contact"
const val Routes_Feedback = "feedback"
const val Routes_Help = "help"

// Refinement Tools
const val Routes_Filter = "filter"
const val Routes_Sort = "sort"
const val Routes_Compare = "compare"

// Tab routes that should use single-top navigation with state preservation
val tabRoutes = listOf(Routes_Home, Routes_Search, Routes_Wishlist, Routes_Cart, Routes_Profile)
