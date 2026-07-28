package com.example.data.model

import java.util.UUID

data class Product(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val discountPercent: Int = 0,
    val category: String = "General",
    val imageUrl: String = "",
    val stockCount: Int = 10,
    val isFeatured: Boolean = false,
    val isBestSeller: Boolean = false,
    val rating: Float = 4.8f,
    val reviewCount: Int = 12,
    val createdAt: Long = System.currentTimeMillis()
)

data class CartItem(
    val id: Int = 0,
    val productId: String = "",
    val productName: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val category: String = "",
    val imageUrl: String = "",
    val stockCount: Int = 0,
    val quantity: Int = 1
)

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    val imageUrl: String = ""
)

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    PROCESSING("Processing"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled")
}

enum class PaymentApprovalStatus(val label: String) {
    PENDING_APPROVAL("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

data class Order(
    val id: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = "",
    val customerAddress: String = "",
    val totalAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val couponCode: String? = null,
    val status: OrderStatus = OrderStatus.PENDING,
    val paymentMethod: String = "COD",
    val paymentScreenshotUrl: String? = null,
    val paymentApprovalStatus: PaymentApprovalStatus = PaymentApprovalStatus.PENDING_APPROVAL,
    val paymentNotes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val items: List<OrderItem> = emptyList()
)

data class Coupon(
    val code: String = "",
    val discountPercent: Int = 0,
    val minSpend: Double = 0.0,
    val isActive: Boolean = true,
    val description: String = ""
)

data class AdminStats(
    val totalProducts: Int = 0,
    val totalOrders: Int = 0,
    val totalSalesCount: Int = 0,
    val totalRevenue: Double = 0.0,
    val lowStockCount: Int = 0
)

data class UserAddress(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Home",
    val fullName: String = "",
    val phone: String = "",
    val addressLine: String = "",
    val city: String = "",
    val state: String = "",
    val zipCode: String = "",
    val isDefault: Boolean = false
)

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val addresses: List<UserAddress> = emptyList(),
    val isAdmin: Boolean = false,
    val joinedAt: Long = System.currentTimeMillis()
)

data class PaymentSettings(
    val upiId: String = "utra@upi",
    val accountHolderName: String = "UTRA Official",
    val bankName: String = "State Bank of India",
    val accountNumber: String = "123456789012",
    val ifscCode: String = "SBIN0001234",
    val qrCodeUrl: String = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=upi://pay?pa=utra@upi&pn=UTRA",
    val isCodEnabled: Boolean = true,
    val isUpiEnabled: Boolean = true,
    val isQrEnabled: Boolean = true
)

data class BannerImage(
    val id: String = UUID.randomUUID().toString(),
    val imageUrl: String = "",
    val title: String = "",
    val linkCategory: String = "All",
    val isActive: Boolean = true
)
