package com.example.data.repository

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.db.CartItemEntity
import com.example.data.db.CouponEntity
import com.example.data.db.OrderEntity
import com.example.data.db.ProductEntity
import com.example.data.db.WishlistItemEntity
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentApprovalStatus
import com.example.data.model.PaymentSettings
import com.example.data.model.Product
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class StoreRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val productDao = db.productDao()
    private val cartDao = db.cartDao()
    private val wishlistDao = db.wishlistDao()
    private val orderDao = db.orderDao()
    private val couponDao = db.couponDao()

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val orderItemListType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
    private val orderItemAdapter = moshi.adapter<List<OrderItem>>(orderItemListType)

    val firebaseManager = FirebaseManager

    init {
        FirebaseManager.init(context)
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        if (productDao.getProductCount() == 0) {
            val sampleProducts = listOf(
                ProductEntity(
                    id = "prod_1",
                    name = "AcousticPro Wireless ANC Headphones",
                    description = "High-fidelity active noise canceling over-ear headphones with 40-hour battery life and ultra-comfortable memory foam cushions.",
                    price = 149.99,
                    originalPrice = 199.99,
                    discountPercent = 25,
                    category = "Electronics",
                    imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&q=80",
                    stockCount = 35,
                    isFeatured = true,
                    isBestSeller = true,
                    rating = 4.8f,
                    reviewCount = 128,
                    createdAt = System.currentTimeMillis() - 86400000 * 10
                ),
                ProductEntity(
                    id = "prod_2",
                    name = "UltraView 4K Smart Watch Series 7",
                    description = "Sleek AMOLED smartwatch with ECG monitor, 50+ sport tracking modes, sleep analysis, and 7-day battery life.",
                    price = 129.50,
                    originalPrice = 169.99,
                    discountPercent = 24,
                    category = "Electronics",
                    imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&q=80",
                    stockCount = 18,
                    isFeatured = true,
                    isBestSeller = true,
                    rating = 4.7f,
                    reviewCount = 94,
                    createdAt = System.currentTimeMillis() - 86400000 * 8
                ),
                ProductEntity(
                    id = "prod_3",
                    name = "Nordic Minimalist Oak Desk Lamp",
                    description = "Dimmable touch-controlled LED desk light with warm color temperature spectrum and built-in wireless smartphone charging pad.",
                    price = 59.99,
                    originalPrice = 79.99,
                    discountPercent = 25,
                    category = "Home",
                    imageUrl = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=800&q=80",
                    stockCount = 42,
                    isFeatured = false,
                    isBestSeller = true,
                    rating = 4.6f,
                    reviewCount = 52,
                    createdAt = System.currentTimeMillis() - 86400000 * 6
                ),
                ProductEntity(
                    id = "prod_4",
                    name = "Urban Leather Heritage Backpack",
                    description = "Handcrafted genuine full-grain leather laptop backpack with padded 15.6-inch compartment and water-resistant lining.",
                    price = 89.90,
                    originalPrice = 119.90,
                    discountPercent = 25,
                    category = "Fashion",
                    imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=800&q=80",
                    stockCount = 12,
                    isFeatured = true,
                    isBestSeller = false,
                    rating = 4.9f,
                    reviewCount = 76,
                    createdAt = System.currentTimeMillis() - 86400000 * 4
                ),
                ProductEntity(
                    id = "prod_5",
                    name = "Botanical Glow Hydrating Facial Serum",
                    description = "Organic vitamin C & hyaluronic acid facial serum for deep moisture, radiant complexion, and anti-aging cell renewal.",
                    price = 34.00,
                    originalPrice = 45.00,
                    discountPercent = 24,
                    category = "Beauty",
                    imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=800&q=80",
                    stockCount = 65,
                    isFeatured = true,
                    isBestSeller = true,
                    rating = 4.8f,
                    reviewCount = 210,
                    createdAt = System.currentTimeMillis() - 86400000 * 2
                ),
                ProductEntity(
                    id = "prod_6",
                    name = "Elegance Gold Quartz Wristwatch",
                    description = "Luxury stainless steel analog watch with scratch-resistant sapphire crystal glass and water resistance up to 50m.",
                    price = 110.00,
                    originalPrice = 150.00,
                    discountPercent = 26,
                    category = "Accessories",
                    imageUrl = "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=800&q=80",
                    stockCount = 8,
                    isFeatured = false,
                    isBestSeller = false,
                    rating = 4.4f,
                    reviewCount = 38,
                    createdAt = System.currentTimeMillis() - 86400000 * 1
                ),
                ProductEntity(
                    id = "prod_7",
                    name = "Barista Express Espresso Machine",
                    description = "Compact automatic espresso maker with built-in conical burr grinder, steam wand for microfoam milk texturing, and 15-bar pump.",
                    price = 299.99,
                    originalPrice = 399.99,
                    discountPercent = 25,
                    category = "Home",
                    imageUrl = "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?w=800&q=80",
                    stockCount = 5,
                    isFeatured = true,
                    isBestSeller = true,
                    rating = 4.9f,
                    reviewCount = 145,
                    createdAt = System.currentTimeMillis()
                )
            )
            productDao.insertProducts(sampleProducts)

            val initialCoupons = listOf(
                CouponEntity("SAVE10", 10, 30.0, true, "10% OFF on orders over $30"),
                CouponEntity("WELCOME20", 20, 50.0, true, "20% OFF Welcome Bonus"),
                CouponEntity("STOREHOUSE30", 30, 100.0, true, "30% OFF Super Saver")
            )
            couponDao.insertCoupons(initialCoupons)

            // Seed to Firestore as well
            sampleProducts.forEach { p ->
                FirebaseManager.saveProduct(p.toModel())
            }
        }
    }

    // --- PRODUCTS ---
    val allProducts: Flow<List<Product>> = combine(productDao.getAllProducts(), FirebaseManager.productsFlow) { dbProducts, fsProducts ->
        if (fsProducts.isNotEmpty()) {
            fsProducts
        } else {
            dbProducts.map { it.toModel() }
        }
    }

    suspend fun getProductById(id: String): Product? = withContext(Dispatchers.IO) {
        productDao.getProductById(id)?.toModel()
    }

    suspend fun addProduct(product: Product) = withContext(Dispatchers.IO) {
        val prodToSave = if (product.id.isBlank()) product.copy(id = "prod_" + UUID.randomUUID().toString().take(8)) else product
        productDao.insertProduct(prodToSave.toEntity())
        FirebaseManager.saveProduct(prodToSave)
    }

    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.updateProduct(product.toEntity())
        FirebaseManager.saveProduct(product)
    }

    suspend fun deleteProduct(id: String) = withContext(Dispatchers.IO) {
        productDao.deleteProductById(id)
        FirebaseManager.deleteProduct(id)
    }

    // --- CART ---
    val cartItems: Flow<List<CartItem>> = combine(cartDao.getCartItems(), allProducts) { cartList, productList ->
        val productMap = productList.associateBy { it.id }
        cartList.mapNotNull { cartEntity ->
            val product = productMap[cartEntity.productId] ?: return@mapNotNull null
            CartItem(
                id = cartEntity.id,
                productId = product.id,
                productName = product.name,
                price = product.price,
                originalPrice = product.originalPrice,
                category = product.category,
                imageUrl = product.imageUrl,
                stockCount = product.stockCount,
                quantity = cartEntity.quantity
            )
        }
    }

    suspend fun addToCart(productId: String, quantity: Int = 1) = withContext(Dispatchers.IO) {
        val existing = cartDao.getCartItemByProductId(productId)
        if (existing != null) {
            cartDao.insertOrUpdateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            cartDao.insertOrUpdateCartItem(CartItemEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun updateCartQuantity(productId: String, quantity: Int) = withContext(Dispatchers.IO) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            val existing = cartDao.getCartItemByProductId(productId)
            if (existing != null) {
                cartDao.insertOrUpdateCartItem(existing.copy(quantity = quantity))
            }
        }
    }

    suspend fun removeFromCart(productId: String) = withContext(Dispatchers.IO) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun clearCart() = withContext(Dispatchers.IO) {
        cartDao.clearCart()
    }

    // --- WISHLIST ---
    val wishlistedProductIds: Flow<Set<String>> = wishlistDao.getWishlistItems().map { list ->
        list.map { it.productId }.toSet()
    }

    suspend fun setWishlist(productId: String, isWishlisted: Boolean) = withContext(Dispatchers.IO) {
        if (isWishlisted) {
            wishlistDao.addToWishlist(WishlistItemEntity(productId))
        } else {
            wishlistDao.removeFromWishlist(productId)
        }
    }

    // --- COUPONS ---
    val activeCoupons: Flow<List<Coupon>> = couponDao.getActiveCoupons().map { list ->
        list.map { Coupon(it.code, it.discountPercent, it.minSpend, it.isActive, it.description) }
    }

    suspend fun validateCoupon(code: String, subtotal: Double): Coupon? = withContext(Dispatchers.IO) {
        val couponEntity = couponDao.getCouponByCode(code.trim().uppercase()) ?: return@withContext null
        if (couponEntity.isActive && subtotal >= couponEntity.minSpend) {
            Coupon(couponEntity.code, couponEntity.discountPercent, couponEntity.minSpend, couponEntity.isActive, couponEntity.description)
        } else {
            null
        }
    }

    suspend fun addCoupon(coupon: Coupon) = withContext(Dispatchers.IO) {
        couponDao.insertCoupons(listOf(CouponEntity(coupon.code, coupon.discountPercent, coupon.minSpend, coupon.isActive, coupon.description)))
    }

    // --- PAYMENT SETTINGS ---
    val paymentSettings: Flow<PaymentSettings> = FirebaseManager.paymentSettingsFlow

    suspend fun savePaymentSettings(settings: PaymentSettings) = withContext(Dispatchers.IO) {
        FirebaseManager.savePaymentSettings(settings)
    }

    // --- ORDERS ---
    val allOrders: Flow<List<Order>> = combine(orderDao.getAllOrders(), FirebaseManager.ordersFlow) { dbOrders, fsOrders ->
        if (fsOrders.isNotEmpty()) {
            fsOrders
        } else {
            dbOrders.map { entity ->
                val items = orderItemAdapter.fromJson(entity.itemsJson) ?: emptyList()
                val status = OrderStatus.entries.find { it.label.equals(entity.status, ignoreCase = true) } ?: OrderStatus.PENDING
                Order(
                    id = entity.id,
                    customerName = entity.customerName,
                    customerEmail = entity.customerEmail,
                    customerPhone = entity.customerPhone,
                    customerAddress = entity.customerAddress,
                    totalAmount = entity.totalAmount,
                    discountAmount = entity.discountAmount,
                    couponCode = entity.couponCode,
                    status = status,
                    paymentMethod = entity.paymentMethod,
                    createdAt = entity.createdAt,
                    items = items
                )
            }
        }
    }

    suspend fun placeOrder(
        customerUid: String,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        customerAddress: String,
        paymentMethod: String,
        paymentScreenshotUrl: String?,
        couponCode: String?,
        discountAmount: Double,
        cartItems: List<CartItem>
    ): Order = withContext(Dispatchers.IO) {
        val orderId = "ORD-" + (1000..9999).random()
        val orderItems = cartItems.map {
            OrderItem(
                productId = it.productId,
                productName = it.productName,
                price = it.price,
                quantity = it.quantity,
                imageUrl = it.imageUrl
            )
        }
        val subtotal = cartItems.sumOf { it.price * it.quantity }
        val total = (subtotal - discountAmount).coerceAtLeast(0.0)

        val approvalStatus = if (paymentMethod.contains("COD", ignoreCase = true)) {
            PaymentApprovalStatus.APPROVED
        } else {
            PaymentApprovalStatus.PENDING_APPROVAL
        }

        val order = Order(
            id = orderId,
            customerUid = customerUid,
            customerName = customerName,
            customerEmail = customerEmail,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            totalAmount = total,
            discountAmount = discountAmount,
            couponCode = couponCode,
            status = OrderStatus.PENDING,
            paymentMethod = paymentMethod,
            paymentScreenshotUrl = paymentScreenshotUrl,
            paymentApprovalStatus = approvalStatus,
            createdAt = System.currentTimeMillis(),
            items = orderItems
        )

        val orderEntity = OrderEntity(
            id = orderId,
            customerName = customerName,
            customerEmail = customerEmail,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            totalAmount = total,
            discountAmount = discountAmount,
            couponCode = couponCode,
            status = OrderStatus.PENDING.label,
            paymentMethod = paymentMethod,
            createdAt = order.createdAt,
            itemsJson = orderItemAdapter.toJson(orderItems)
        )

        orderDao.insertOrder(orderEntity)
        FirebaseManager.saveOrder(order)

        cartItems.forEach { cartItem ->
            val product = productDao.getProductById(cartItem.productId)
            if (product != null) {
                val newStock = (product.stockCount - cartItem.quantity).coerceAtLeast(0)
                val updatedProduct = product.copy(stockCount = newStock)
                productDao.updateProduct(updatedProduct)
                FirebaseManager.saveProduct(updatedProduct.toModel())
            }
        }
        cartDao.clearCart()

        order
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus) = withContext(Dispatchers.IO) {
        orderDao.updateOrderStatus(orderId, newStatus.label)
        FirebaseManager.updateOrderStatus(orderId, newStatus)
    }

    suspend fun updatePaymentApproval(orderId: String, approvalStatus: PaymentApprovalStatus, notes: String?) = withContext(Dispatchers.IO) {
        FirebaseManager.updatePaymentApproval(orderId, approvalStatus, notes)
    }

    suspend fun generateOrdersCsv(orders: List<Order>): String = withContext(Dispatchers.Default) {
        val sb = java.lang.StringBuilder()
        sb.append("Order ID,Customer Name,Email,Phone,Address,Total ($),Discount ($),Coupon,Status,Payment Method,Payment Approval,Date,Items Count\n")
        val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
        orders.forEach { o ->
            val dateStr = dateFormat.format(java.util.Date(o.createdAt))
            val itemsCount = o.items.sumOf { it.quantity }
            sb.append("\"${o.id}\",\"${o.customerName}\",\"${o.customerEmail}\",\"${o.customerPhone}\",\"${o.customerAddress}\",${o.totalAmount},${o.discountAmount},\"${o.couponCode ?: ""}\",\"${o.status.label}\",\"${o.paymentMethod}\",\"${o.paymentApprovalStatus.label}\",\"$dateStr\",$itemsCount\n")
        }
        sb.toString()
    }

    // --- MAPPERS ---
    private fun ProductEntity.toModel(): Product = Product(
        id = id,
        name = name,
        description = description,
        price = price,
        originalPrice = originalPrice,
        discountPercent = discountPercent,
        category = category,
        imageUrl = imageUrl,
        stockCount = stockCount,
        isFeatured = isFeatured,
        isBestSeller = isBestSeller,
        rating = rating,
        reviewCount = reviewCount,
        createdAt = createdAt
    )

    private fun Product.toEntity(): ProductEntity = ProductEntity(
        id = id.ifBlank { "prod_" + UUID.randomUUID().toString().take(8) },
        name = name,
        description = description,
        price = price,
        originalPrice = originalPrice,
        discountPercent = discountPercent,
        category = category,
        imageUrl = imageUrl,
        stockCount = stockCount,
        isFeatured = isFeatured,
        isBestSeller = isBestSeller,
        rating = rating,
        reviewCount = reviewCount,
        createdAt = createdAt
    )
}
