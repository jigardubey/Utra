package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminStats
import com.example.data.model.CartItem
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentApprovalStatus
import com.example.data.model.PaymentSettings
import com.example.data.model.Product
import com.example.data.repository.FirebaseManager
import com.example.data.repository.StoreRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppNavigationTab(val title: String) {
    STORE("Store"),
    CATEGORIES("Categories"),
    WISHLIST("Wishlist"),
    CART("Cart"),
    ORDERS("My Orders"),
    ADMIN("Admin Panel")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StoreRepository(application)

    // Auth State
    val currentUser: StateFlow<FirebaseUser?> = FirebaseManager.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FirebaseManager.currentUser)

    val isAdminLoggedIn: StateFlow<Boolean> = FirebaseManager.isAdminFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FirebaseManager.isCurrentAdmin)

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    // UI State
    private val _selectedTab = MutableStateFlow(AppNavigationTab.STORE)
    val selectedTab: StateFlow<AppNavigationTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _selectedProductDetail = MutableStateFlow<Product?>(null)
    val selectedProductDetail: StateFlow<Product?> = _selectedProductDetail.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    private val _couponError = MutableStateFlow<String?>(null)
    val couponError: StateFlow<String?> = _couponError.asStateFlow()

    private val _placedOrderSuccess = MutableStateFlow<Order?>(null)
    val placedOrderSuccess: StateFlow<Order?> = _placedOrderSuccess.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Admin Search & Filter
    private val _adminProductQuery = MutableStateFlow("")
    val adminProductQuery: StateFlow<String> = _adminProductQuery.asStateFlow()

    // Payment Settings
    val paymentSettings: StateFlow<PaymentSettings> = repository.paymentSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaymentSettings())

    // Base Products
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered Products for Customer Store
    val filteredProducts: StateFlow<List<Product>> = combine(
        allProducts,
        _searchQuery,
        _selectedCategory
    ) { products, query, category ->
        products.filter { p ->
            val matchesCategory = (category == "All" || p.category.equals(category, ignoreCase = true))
            val matchesSearch = query.isBlank() || p.name.contains(query, ignoreCase = true) || p.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredProducts: StateFlow<List<Product>> = allProducts.combine(MutableStateFlow(Unit)) { products, _ ->
        products.filter { it.isFeatured }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bestSellerProducts: StateFlow<List<Product>> = allProducts.combine(MutableStateFlow(Unit)) { products, _ ->
        products.filter { it.isBestSeller }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyAddedProducts: StateFlow<List<Product>> = allProducts.combine(MutableStateFlow(Unit)) { products, _ ->
        products.sortedByDescending { it.createdAt }.take(6)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Wishlist
    val wishlistIds: StateFlow<Set<String>> = repository.wishlistedProductIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val wishlistedProducts: StateFlow<List<Product>> = combine(allProducts, wishlistIds) { products, ids ->
        products.filter { ids.contains(it.id) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Coupons
    val activeCoupons: StateFlow<List<Coupon>> = repository.activeCoupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Orders
    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Customer Specific Orders
    val myOrders: StateFlow<List<Order>> = combine(allOrders, currentUser) { orders, user ->
        val userEmail = user?.email ?: ""
        val userUid = user?.uid ?: ""
        if (userEmail.isNotBlank()) {
            orders.filter { it.customerEmail.equals(userEmail, ignoreCase = true) || it.customerUid == userUid }
        } else {
            orders
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Stats
    val adminStats: StateFlow<AdminStats> = combine(allProducts, allOrders) { products, orders ->
        val totalProds = products.size
        val totalOrds = orders.size
        val totalRevenue = orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { it.totalAmount }
        val totalSalesCount = orders.filter { it.status != OrderStatus.CANCELLED }.sumOf { order -> order.items.sumOf { it.quantity } }
        val lowStock = products.count { it.stockCount < 10 }
        AdminStats(
            totalProducts = totalProds,
            totalOrders = totalOrds,
            totalSalesCount = totalSalesCount,
            totalRevenue = totalRevenue,
            lowStockCount = lowStock
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminStats(0, 0, 0, 0.0, 0))

    // --- AUTH ACTIONS ---
    fun loginWithEmail(email: String, pass: String) {
        viewModelScope.launch {
            val result = FirebaseManager.loginWithEmail(email, pass)
            result.onSuccess {
                _authErrorMessage.value = null
                if (email.trim().equals("jigardubey811@gmail.com", ignoreCase = true)) {
                    _selectedTab.value = AppNavigationTab.ADMIN
                    showToast("Welcome Admin! Dashboard open.")
                } else {
                    _selectedTab.value = AppNavigationTab.STORE
                    showToast("Logged in successfully!")
                }
            }.onFailure { ex ->
                _authErrorMessage.value = ex.localizedMessage ?: "Login failed"
            }
        }
    }

    fun registerWithEmail(email: String, pass: String, name: String) {
        viewModelScope.launch {
            val result = FirebaseManager.registerWithEmail(email, pass, name)
            result.onSuccess {
                _authErrorMessage.value = null
                if (email.trim().equals("jigardubey811@gmail.com", ignoreCase = true)) {
                    _selectedTab.value = AppNavigationTab.ADMIN
                    showToast("Admin account created and logged in!")
                } else {
                    _selectedTab.value = AppNavigationTab.STORE
                    showToast("Account created successfully!")
                }
            }.onFailure { ex ->
                _authErrorMessage.value = ex.localizedMessage ?: "Registration failed"
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            val result = FirebaseManager.sendPasswordReset(email)
            result.onSuccess {
                showToast("Password reset email sent to $email")
            }.onFailure { ex ->
                showToast("Failed to send reset link: ${ex.localizedMessage}")
            }
        }
    }

    fun logout() {
        FirebaseManager.logout()
        _selectedTab.value = AppNavigationTab.STORE
        showToast("Logged out")
    }

    // --- NAVIGATION ACTIONS ---
    fun setNavigationTab(tab: AppNavigationTab) {
        if (tab == AppNavigationTab.ADMIN && !isAdminLoggedIn.value) {
            showToast("Admin Panel is restricted to authorized admin only.")
            return
        }
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun openProductDetail(product: Product?) {
        _selectedProductDetail.value = product
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, quantity)
            showToast("Added '${product.name}' to Cart")
        }
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, newQuantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            showToast("Removed from cart")
        }
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            val isWish = wishlistIds.value.contains(product.id)
            repository.setWishlist(product.id, !isWish)
            val msg = if (!isWish) "Added to Wishlist ❤️" else "Removed from Wishlist"
            showToast(msg)
        }
    }

    fun applyCoupon(code: String, subtotal: Double) {
        viewModelScope.launch {
            val coupon = repository.validateCoupon(code, subtotal)
            if (coupon != null) {
                _appliedCoupon.value = coupon
                _couponError.value = null
                showToast("Coupon '${coupon.code}' applied! (${coupon.discountPercent}% OFF)")
            } else {
                _couponError.value = "Invalid coupon code or minimum spend requirement not met"
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        _couponError.value = null
    }

    fun addCoupon(coupon: Coupon) {
        viewModelScope.launch {
            repository.addCoupon(coupon)
            showToast("New Coupon '${coupon.code}' created!")
        }
    }

    fun savePaymentSettings(settings: PaymentSettings) {
        viewModelScope.launch {
            repository.savePaymentSettings(settings)
            showToast("Payment Settings Saved Successfully!")
        }
    }

    fun placeOrder(
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        customerAddress: String,
        paymentMethod: String,
        paymentScreenshotUrl: String?,
        subtotal: Double
    ) {
        val cartList = cartItems.value
        if (cartList.isEmpty()) {
            showToast("Your cart is empty")
            return
        }

        viewModelScope.launch {
            val coupon = _appliedCoupon.value
            val discountAmount = if (coupon != null) subtotal * (coupon.discountPercent / 100.0) else 0.0
            val userUid = currentUser.value?.uid ?: ""

            val newOrder = repository.placeOrder(
                customerUid = userUid,
                customerName = customerName,
                customerEmail = customerEmail,
                customerPhone = customerPhone,
                customerAddress = customerAddress,
                paymentMethod = paymentMethod,
                paymentScreenshotUrl = paymentScreenshotUrl,
                couponCode = coupon?.code,
                discountAmount = discountAmount,
                cartItems = cartList
            )
            _appliedCoupon.value = null
            _placedOrderSuccess.value = newOrder
            showToast("Order #${newOrder.id} placed successfully! 🎉")
        }
    }

    fun clearPlacedOrderSuccess() {
        _placedOrderSuccess.value = null
    }

    // --- ADMIN ACTIONS ---
    fun setAdminProductQuery(query: String) {
        _adminProductQuery.value = query
    }

    fun addOrUpdateProduct(
        id: String?,
        name: String,
        description: String,
        price: Double,
        originalPrice: Double,
        category: String,
        imageUrl: String,
        stockCount: Int,
        isFeatured: Boolean,
        isBestSeller: Boolean
    ) {
        viewModelScope.launch {
            val discountPercent = if (originalPrice > price) {
                (((originalPrice - price) / originalPrice) * 100).toInt()
            } else 0

            val product = Product(
                id = id ?: "",
                name = name,
                description = description,
                price = price,
                originalPrice = originalPrice,
                discountPercent = discountPercent,
                category = category,
                imageUrl = imageUrl.ifBlank { "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&q=80" },
                stockCount = stockCount,
                isFeatured = isFeatured,
                isBestSeller = isBestSeller,
                rating = 4.8f,
                reviewCount = 10,
                createdAt = System.currentTimeMillis()
            )

            if (id.isNullOrBlank()) {
                repository.addProduct(product)
                showToast("Product added to inventory!")
            } else {
                repository.updateProduct(product)
                showToast("Product updated successfully!")
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
            showToast("Product deleted")
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            showToast("Order #${orderId} status changed to ${newStatus.label}")
        }
    }

    fun updatePaymentApproval(orderId: String, approvalStatus: PaymentApprovalStatus) {
        viewModelScope.launch {
            repository.updatePaymentApproval(orderId, approvalStatus, null)
            showToast("Order #${orderId} payment status updated to ${approvalStatus.label}")
        }
    }

    fun generateOrdersCsv(onCsvReady: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.generateOrdersCsv(allOrders.value)
            onCsvReady(csv)
            showToast("Orders CSV generated successfully")
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
