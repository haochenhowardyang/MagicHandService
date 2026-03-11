package com.boneclaw.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.boneclaw.feature.cart.presentation.CartScreen
import com.boneclaw.feature.cart.presentation.CartViewModel
import com.boneclaw.feature.chatbot.presentation.ChatScreen
import com.boneclaw.feature.orders.presentation.CheckoutScreen
import com.boneclaw.feature.orders.presentation.OrderSuccessScreen
import com.boneclaw.feature.orders.presentation.PaymentProcessingScreen
import com.boneclaw.feature.orders.presentation.PickupScreen
import com.boneclaw.feature.products.presentation.ProductDetailScreen
import com.boneclaw.feature.products.presentation.ProductListScreen
import com.boneclaw.feature.products.presentation.StoreSelectionScreen

@Composable
fun BoneClawNavHost(
    navController: NavHostController = rememberNavController(),
    cartViewModel: CartViewModel = hiltViewModel()
) {
    val cartItemCount by cartViewModel.cartItemCount.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Show floating buttons on product screens (not on store selection, cart, chatbot, checkout, or order success)
    val currentRoute = currentDestination?.route ?: ""
    val showFloatingButtons = currentRoute.startsWith("products/") ||
        currentRoute.startsWith("products/{")

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.StoreSelection.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.StoreSelection.route) {
                StoreSelectionScreen(
                    onStoreSelected = { storeId ->
                        navController.navigate(Screen.Home.createRoute(storeId)) {
                            popUpTo(Screen.StoreSelection.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.Home.route,
                arguments = listOf(
                    navArgument(Screen.Home.ARG_STORE_ID) {
                        type = NavType.LongType
                    }
                )
            ) { backStackEntry ->
                val storeId = backStackEntry.arguments?.getLong(Screen.Home.ARG_STORE_ID) ?: 1L
                HomeScreen(
                    onOrderNowClick = {
                        navController.navigate(Screen.ProductList.createRoute(storeId))
                    },
                    onPickupClick = {
                        navController.navigate(Screen.Pickup.route)
                    }
                )
            }

            composable(Screen.Pickup.route) {
                PickupScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ProductList.route,
                arguments = listOf(
                    navArgument(Screen.ProductList.ARG_STORE_ID) {
                        type = NavType.LongType
                    }
                )
            ) { backStackEntry ->
                val storeId = backStackEntry.arguments?.getLong(Screen.ProductList.ARG_STORE_ID) ?: 1L
                ProductListScreen(
                    storeId = storeId,
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.ProductDetail.route,
                arguments = listOf(
                    navArgument(Screen.ProductDetail.ARG_PRODUCT_ID) {
                        type = NavType.LongType
                    }
                )
            ) {
                ProductDetailScreen(
                    onBackClick = { navController.popBackStack() },
                    onAddToCartSuccess = {
                        // Optionally navigate to cart or show snackbar
                    }
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(
                    onBackClick = { navController.popBackStack() },
                    onCheckoutClick = {
                        navController.navigate(Screen.Checkout.route)
                    },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    }
                )
            }

            composable(Screen.Chatbot.route) {
                ChatScreen(
                    onBackClick = { navController.popBackStack() },
                    onProductClick = { productId ->
                        navController.navigate(Screen.ProductDetail.createRoute(productId))
                    }
                )
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    onBackClick = { navController.popBackStack() },
                    onProceedToPayment = {
                        navController.navigate(Screen.PaymentProcessing.route)
                    }
                )
            }

            composable(Screen.PaymentProcessing.route) {
                PaymentProcessingScreen(
                    onPaymentSuccess = { orderId ->
                        navController.navigate(Screen.OrderSuccess.createRoute(orderId)) {
                            popUpTo(Screen.Cart.route) { inclusive = true }
                        }
                    },
                    onPaymentFailed = { _ ->
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.OrderSuccess.route,
                arguments = listOf(
                    navArgument(Screen.OrderSuccess.ARG_ORDER_ID) {
                        type = NavType.LongType
                    }
                )
            ) {
                OrderSuccessScreen(
                    onContinueShopping = {
                        navController.popBackStack(Screen.Home.route, inclusive = false)
                    }
                )
            }
        }

        // Floating Cart Button - Bottom Left
        if (showFloatingButtons) {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.Cart.route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, bottom = 24.dp)
                    .size(56.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                if (cartItemCount > 0) {
                    BadgedBox(
                        badge = {
                            Badge { Text(cartItemCount.toString()) }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "Cart"
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart"
                    )
                }
            }
        }

        // Floating Chat Button - Bottom Right
        if (showFloatingButtons) {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.Chatbot.route) {
                        launchSingleTop = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 24.dp)
                    .size(56.dp),
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Chat Assistant"
                )
            }
        }
    }
}
