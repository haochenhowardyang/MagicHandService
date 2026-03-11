package com.boneclaw.app.navigation

sealed class Screen(val route: String) {
    data object StoreSelection : Screen("store-selection")
    data object Home : Screen("home/{storeId}") {
        fun createRoute(storeId: Long) = "home/$storeId"
        const val ARG_STORE_ID = "storeId"
    }
    data object Pickup : Screen("pickup")
    data object ProductList : Screen("products/{storeId}") {
        fun createRoute(storeId: Long) = "products/$storeId"
        const val ARG_STORE_ID = "storeId"
    }
    data object ProductDetail : Screen("products/{productId}") {
        fun createRoute(productId: Long) = "products/$productId"
        const val ARG_PRODUCT_ID = "productId"
    }
    data object Cart : Screen("cart")
    data object Chatbot : Screen("chat")
    data object Checkout : Screen("checkout")
    data object PaymentProcessing : Screen("payment-processing")
    data object OrderSuccess : Screen("order-success/{orderId}") {
        fun createRoute(orderId: Long) = "order-success/$orderId"
        const val ARG_ORDER_ID = "orderId"
    }
}
