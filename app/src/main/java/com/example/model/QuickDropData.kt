package com.example.model

import androidx.compose.ui.graphics.vector.ImageVector

enum class UserRole {
    CUSTOMER, RIDER, MERCHANT, ADMIN
}

data class FoodItem(
    val id: String,
    val name: String,
    val desc: String,
    val price: Double,
    val category: String,
    val rating: Double,
    val prepTimeMin: Int,
    val imageUrl: String,
    val isCustomizable: Boolean = true,
    val isAvailable: Boolean = true
)

data class GroceryItem(
    val id: String,
    val name: String,
    val desc: String,
    val price: Double,
    val category: String,
    val stockCount: Int,
    val isUltraFast: Boolean = true // 5-minute delivery eligibility
)

data class Restaurant(
    val id: String,
    val name: String,
    val cuisine: String,
    val rating: Double,
    val deliveryTimeMin: Int,
    val surgeMultiplier: Double,
    val menu: List<FoodItem>,
    val imageUrl: String,
    val promoLabel: String? = null
)

data class CartItem(
    val id: String, // Matches FoodItem.id or GroceryItem.id
    val name: String,
    val price: Double,
    val quantity: Int,
    val isGrocery: Boolean,
    val customizations: List<String> = emptyList()
)

enum class OrderStatus {
    PENDING, ACCEPTED_BY_STORE, PREPARING, EN_ROUTE, DELIVERED, CANCELLED
}

data class Order(
    val id: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val status: OrderStatus,
    val isGrocery: Boolean,
    val deliveryAddress: String,
    val timestamp: Long = System.currentTimeMillis(),
    val riderId: String? = null,
    val storeId: String? = null,
    val progressPercent: Float = 0.0f
)

data class GridCoordinate(val x: Float, val y: Float)

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val isGlitchText: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class HeatZone(
    val name: String,
    val demandIndex: Float, // 0.0 to 1.0
    val coordX: Float,
    val coordY: Float
)
