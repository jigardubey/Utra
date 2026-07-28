package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val originalPrice: Double,
    val discountPercent: Int,
    val category: String,
    val imageUrl: String,
    val stockCount: Int,
    val isFeatured: Boolean,
    val isBestSeller: Boolean,
    val rating: Float,
    val reviewCount: Int,
    val createdAt: Long
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val customerAddress: String,
    val totalAmount: Double,
    val discountAmount: Double,
    val couponCode: String?,
    val status: String,
    val paymentMethod: String,
    val createdAt: Long,
    val itemsJson: String // Serialized List<OrderItem>
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val discountPercent: Int,
    val minSpend: Double,
    val isActive: Boolean,
    val description: String
)
