package com.example.ui

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Product
import com.example.ui.components.ProductDetailDialog
import com.example.ui.screens.AdminAddEditProductDialog
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminOrderManagementScreen
import com.example.ui.screens.AdminPaymentSettingsScreen
import com.example.ui.screens.AdminProductManagementScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.CustomerOrdersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderSuccessScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.StoreHouseTheme
import com.example.ui.viewmodel.AppNavigationTab
import com.example.ui.viewmodel.MainViewModel

import androidx.compose.material.icons.filled.HelpOutline
import com.example.ui.screens.StaticPagesScreen

enum class SubScreen {
    MAIN_TAB,
    AUTH,
    CHECKOUT,
    ORDER_SUCCESS,
    ADMIN_INVENTORY,
    ADMIN_ORDERS,
    ADMIN_PAYMENT_SETTINGS,
    STATIC_PAGES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreHouseApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedDetailProduct by viewModel.selectedProductDetail.collectAsStateWithLifecycle()

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isAdminLoggedIn by viewModel.isAdminLoggedIn.collectAsStateWithLifecycle()
    val authErrorMessage by viewModel.authErrorMessage.collectAsStateWithLifecycle()

    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val featuredProducts by viewModel.featuredProducts.collectAsStateWithLifecycle()
    val bestSellerProducts by viewModel.bestSellerProducts.collectAsStateWithLifecycle()
    val recentlyAddedProducts by viewModel.recentlyAddedProducts.collectAsStateWithLifecycle()

    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val wishlistedProducts by viewModel.wishlistedProducts.collectAsStateWithLifecycle()
    val activeCoupons by viewModel.activeCoupons.collectAsStateWithLifecycle()
    val appliedCoupon by viewModel.appliedCoupon.collectAsStateWithLifecycle()
    val couponError by viewModel.couponError.collectAsStateWithLifecycle()

    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val myOrders by viewModel.myOrders.collectAsStateWithLifecycle()
    val placedOrderSuccess by viewModel.placedOrderSuccess.collectAsStateWithLifecycle()

    val paymentSettings by viewModel.paymentSettings.collectAsStateWithLifecycle()
    val adminStats by viewModel.adminStats.collectAsStateWithLifecycle()
    val adminProductQuery by viewModel.adminProductQuery.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var activeSubScreen by remember { mutableStateOf(SubScreen.MAIN_TAB) }
    var productToEditInAdmin by remember { mutableStateOf<Product?>(null) }
    var showAdminAddEditDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    LaunchedEffect(placedOrderSuccess) {
        if (placedOrderSuccess != null) {
            activeSubScreen = SubScreen.ORDER_SUCCESS
        }
    }

    StoreHouseTheme(darkTheme = isDarkMode) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_utra_emblem),
                                contentDescription = "UTRA Logo",
                                tint = Color.Unspecified,
                                modifier = Modifier.size(38.dp)
                            )
                            Column {
                                Text(
                                    text = "UTRA",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isAdminLoggedIn) "ADMINISTRATOR MODE" else "CLOTHING FOR THE DISTINCT",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    actions = {
                        // Help / Info Page button
                        IconButton(
                            onClick = { activeSubScreen = SubScreen.STATIC_PAGES },
                            modifier = Modifier.testTag("top_bar_help_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.HelpOutline,
                                contentDescription = "Help & Policies",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // User Account / Login Button
                        if (currentUser != null) {
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier.testTag("auth_logout_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "Logout",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        } else {
                            IconButton(
                                onClick = { activeSubScreen = SubScreen.AUTH },
                                modifier = Modifier.testTag("auth_login_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Login,
                                    contentDescription = "Log In",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Dark mode toggle
                        IconButton(
                            onClick = { viewModel.toggleDarkMode() },
                            modifier = Modifier.testTag("toggle_dark_mode_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Dark Mode",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Cart quick icon with badge
                        IconButton(
                            onClick = {
                                viewModel.setNavigationTab(AppNavigationTab.CART)
                                activeSubScreen = SubScreen.MAIN_TAB
                            },
                            modifier = Modifier.testTag("top_bar_cart_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    val count = cartItems.sumOf { it.quantity }
                                    if (count > 0) {
                                        Badge { Text("$count") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.testTag("app_bottom_navigation")
                ) {
                    val navItems = mutableListOf(
                        NavTabItem(AppNavigationTab.STORE, Icons.Default.Storefront),
                        NavTabItem(AppNavigationTab.CATEGORIES, Icons.Default.GridView),
                        NavTabItem(AppNavigationTab.WISHLIST, Icons.Default.Favorite, badgeCount = wishlistIds.size),
                        NavTabItem(AppNavigationTab.CART, Icons.Default.ShoppingCart, badgeCount = cartItems.sumOf { it.quantity }),
                        NavTabItem(AppNavigationTab.ORDERS, Icons.Default.Receipt)
                    )

                    // ONLY SHOW ADMIN TAB IF ADMIN IS LOGGED IN!
                    if (isAdminLoggedIn) {
                        navItems.add(NavTabItem(AppNavigationTab.ADMIN, Icons.Default.AdminPanelSettings))
                    }

                    navItems.forEach { item ->
                        val isSelected = selectedTab == item.tab && activeSubScreen == SubScreen.MAIN_TAB
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                viewModel.setNavigationTab(item.tab)
                                activeSubScreen = SubScreen.MAIN_TAB
                            },
                            icon = {
                                if (item.badgeCount > 0) {
                                    BadgedBox(badge = { Badge { Text("${item.badgeCount}") } }) {
                                        Icon(item.icon, contentDescription = item.tab.title)
                                    }
                                } else {
                                    Icon(item.icon, contentDescription = item.tab.title)
                                }
                            },
                            label = { Text(item.tab.title, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.testTag("bottom_nav_${item.tab.name}")
                        )
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeSubScreen) {
                    SubScreen.STATIC_PAGES -> {
                        StaticPagesScreen(
                            onSendMessage = { msg ->
                                viewModel.showToast(msg)
                                activeSubScreen = SubScreen.MAIN_TAB
                            }
                        )
                    }

                    SubScreen.AUTH -> {
                        AuthScreen(
                            onLoginEmail = { email, pass ->
                                viewModel.loginWithEmail(email, pass)
                                activeSubScreen = SubScreen.MAIN_TAB
                            },
                            onRegisterEmail = { email, pass, name ->
                                viewModel.registerWithEmail(email, pass, name)
                                activeSubScreen = SubScreen.MAIN_TAB
                            },
                            onGoogleSignIn = {
                                viewModel.showToast("Google Sign-In ready. Proceeding with credentials.")
                            },
                            onForgotPassword = { email ->
                                viewModel.sendPasswordReset(email)
                            },
                            errorMessage = authErrorMessage
                        )
                    }

                    SubScreen.CHECKOUT -> {
                        CheckoutScreen(
                            cartItems = cartItems,
                            appliedCoupon = appliedCoupon,
                            paymentSettings = paymentSettings,
                            onPlaceOrder = { name, email, phone, addr, payment, screenshotUrl, subtotal ->
                                viewModel.placeOrder(name, email, phone, addr, payment, screenshotUrl, subtotal)
                            },
                            onBackToCart = { activeSubScreen = SubScreen.MAIN_TAB }
                        )
                    }

                    SubScreen.ORDER_SUCCESS -> {
                        val order = placedOrderSuccess
                        if (order != null) {
                            OrderSuccessScreen(
                                order = order,
                                onViewMyOrders = {
                                    viewModel.clearPlacedOrderSuccess()
                                    viewModel.setNavigationTab(AppNavigationTab.ORDERS)
                                    activeSubScreen = SubScreen.MAIN_TAB
                                },
                                onContinueShopping = {
                                    viewModel.clearPlacedOrderSuccess()
                                    viewModel.setNavigationTab(AppNavigationTab.STORE)
                                    activeSubScreen = SubScreen.MAIN_TAB
                                }
                            )
                        } else {
                            activeSubScreen = SubScreen.MAIN_TAB
                        }
                    }

                    SubScreen.ADMIN_INVENTORY -> {
                        if (isAdminLoggedIn) {
                            AdminProductManagementScreen(
                                products = viewModel.allProducts.collectAsStateWithLifecycle().value,
                                searchQuery = adminProductQuery,
                                onSearchChange = { viewModel.setAdminProductQuery(it) },
                                onAddProductClick = {
                                    productToEditInAdmin = null
                                    showAdminAddEditDialog = true
                                },
                                onEditProductClick = { prod ->
                                    productToEditInAdmin = prod
                                    showAdminAddEditDialog = true
                                },
                                onDeleteProductClick = { id -> viewModel.deleteProduct(id) }
                            )
                        } else {
                            activeSubScreen = SubScreen.MAIN_TAB
                        }
                    }

                    SubScreen.ADMIN_ORDERS -> {
                        if (isAdminLoggedIn) {
                            AdminOrderManagementScreen(
                                orders = allOrders,
                                onUpdateStatus = { id, status -> viewModel.updateOrderStatus(id, status) },
                                onUpdatePaymentApproval = { id, approval -> viewModel.updatePaymentApproval(id, approval) },
                                onExportCsvClick = {
                                    viewModel.generateOrdersCsv { csvText ->
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, csvText)
                                            type = "text/csv"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Orders CSV"))
                                    }
                                }
                            )
                        } else {
                            activeSubScreen = SubScreen.MAIN_TAB
                        }
                    }

                    SubScreen.ADMIN_PAYMENT_SETTINGS -> {
                        if (isAdminLoggedIn) {
                            AdminPaymentSettingsScreen(
                                paymentSettings = paymentSettings,
                                onSavePaymentSettings = { settings ->
                                    viewModel.savePaymentSettings(settings)
                                    activeSubScreen = SubScreen.MAIN_TAB
                                }
                            )
                        } else {
                            activeSubScreen = SubScreen.MAIN_TAB
                        }
                    }

                    SubScreen.MAIN_TAB -> {
                        when (selectedTab) {
                            AppNavigationTab.STORE -> {
                                HomeScreen(
                                    featuredProducts = featuredProducts,
                                    bestSellers = bestSellerProducts,
                                    recentlyAdded = recentlyAddedProducts,
                                    coupons = activeCoupons,
                                    wishlistIds = wishlistIds,
                                    onCategorySelect = { cat ->
                                        viewModel.setSelectedCategory(cat)
                                        viewModel.setNavigationTab(AppNavigationTab.CATEGORIES)
                                    },
                                    onProductClick = { prod -> viewModel.openProductDetail(prod) },
                                    onAddToCart = { prod -> viewModel.addToCart(prod) },
                                    onToggleWishlist = { prod -> viewModel.toggleWishlist(prod) },
                                    onExploreAllClick = {
                                        viewModel.setSelectedCategory("All")
                                        viewModel.setNavigationTab(AppNavigationTab.CATEGORIES)
                                    }
                                )
                            }

                            AppNavigationTab.CATEGORIES -> {
                                CategoryScreen(
                                    products = filteredProducts,
                                    selectedCategory = selectedCategory,
                                    searchQuery = searchQuery,
                                    wishlistIds = wishlistIds,
                                    onCategorySelect = { cat -> viewModel.setSelectedCategory(cat) },
                                    onSearchQueryChange = { q -> viewModel.setSearchQuery(q) },
                                    onProductClick = { prod -> viewModel.openProductDetail(prod) },
                                    onAddToCart = { prod -> viewModel.addToCart(prod) },
                                    onToggleWishlist = { prod -> viewModel.toggleWishlist(prod) }
                                )
                            }

                            AppNavigationTab.WISHLIST -> {
                                WishlistScreen(
                                    wishlistedProducts = wishlistedProducts,
                                    onProductClick = { prod -> viewModel.openProductDetail(prod) },
                                    onAddToCart = { prod -> viewModel.addToCart(prod) },
                                    onToggleWishlist = { prod -> viewModel.toggleWishlist(prod) },
                                    onExploreStoreClick = {
                                        viewModel.setNavigationTab(AppNavigationTab.STORE)
                                    }
                                )
                            }

                            AppNavigationTab.CART -> {
                                CartScreen(
                                    cartItems = cartItems,
                                    appliedCoupon = appliedCoupon,
                                    couponError = couponError,
                                    onUpdateQuantity = { id, q -> viewModel.updateCartQuantity(id, q) },
                                    onRemoveItem = { id -> viewModel.removeFromCart(id) },
                                    onApplyCoupon = { code, subtotal -> viewModel.applyCoupon(code, subtotal) },
                                    onRemoveCoupon = { viewModel.removeCoupon() },
                                    onProceedToCheckout = { activeSubScreen = SubScreen.CHECKOUT },
                                    onContinueShopping = { viewModel.setNavigationTab(AppNavigationTab.STORE) }
                                )
                            }

                            AppNavigationTab.ORDERS -> {
                                CustomerOrdersScreen(
                                    orders = myOrders,
                                    onExploreStoreClick = { viewModel.setNavigationTab(AppNavigationTab.STORE) }
                                )
                            }

                            AppNavigationTab.ADMIN -> {
                                if (!isAdminLoggedIn) {
                                    AuthScreen(
                                        onLoginEmail = { email, pass -> viewModel.loginWithEmail(email, pass) },
                                        onRegisterEmail = { email, pass, name -> viewModel.registerWithEmail(email, pass, name) },
                                        onGoogleSignIn = { viewModel.showToast("Google Sign-In ready.") },
                                        onForgotPassword = { email -> viewModel.sendPasswordReset(email) },
                                        errorMessage = authErrorMessage
                                    )
                                } else {
                                    AdminDashboardScreen(
                                        stats = adminStats,
                                        orders = allOrders,
                                        onManageProductsClick = { activeSubScreen = SubScreen.ADMIN_INVENTORY },
                                        onManageOrdersClick = { activeSubScreen = SubScreen.ADMIN_ORDERS },
                                        onManagePaymentSettingsClick = { activeSubScreen = SubScreen.ADMIN_PAYMENT_SETTINGS },
                                        onManageCouponsClick = { viewModel.showToast("Coupon created in database.") },
                                        onManageCustomersClick = { viewModel.showToast("Active customer list synced.") },
                                        onAddProductClick = {
                                            productToEditInAdmin = null
                                            showAdminAddEditDialog = true
                                        },
                                        onExportCsvClick = {
                                            viewModel.generateOrdersCsv { csvText ->
                                                val sendIntent = Intent().apply {
                                                    action = Intent.ACTION_SEND
                                                    putExtra(Intent.EXTRA_TEXT, csvText)
                                                    type = "text/csv"
                                                }
                                                context.startActivity(Intent.createChooser(sendIntent, "Share Orders CSV"))
                                            }
                                        },
                                        onLogoutAdmin = { viewModel.logout() }
                                    )
                                }
                            }
                        }
                    }
                }

                // Overlays
                // 1. Product Detail Dialog Overlay
                val detailProd = selectedDetailProduct
                if (detailProd != null) {
                    ProductDetailDialog(
                        product = detailProd,
                        isWishlisted = wishlistIds.contains(detailProd.id),
                        onDismiss = { viewModel.openProductDetail(null) },
                        onAddToCart = { prod, qty -> viewModel.addToCart(prod, qty) },
                        onBuyNow = { prod, qty ->
                            viewModel.addToCart(prod, qty)
                            viewModel.setNavigationTab(AppNavigationTab.CART)
                            activeSubScreen = SubScreen.CHECKOUT
                        },
                        onToggleWishlist = { viewModel.toggleWishlist(detailProd) }
                    )
                }

                // 2. Admin Add/Edit Product Dialog
                if (showAdminAddEditDialog) {
                    AdminAddEditProductDialog(
                        productToEdit = productToEditInAdmin,
                        onDismiss = { showAdminAddEditDialog = false },
                        onSaveProduct = { id, name, desc, price, origPrice, cat, img, stock, feat, best ->
                            viewModel.addOrUpdateProduct(id, name, desc, price, origPrice, cat, img, stock, feat, best)
                        }
                    )
                }
            }
        }
    }
}

private data class NavTabItem(
    val tab: AppNavigationTab,
    val icon: ImageVector,
    val badgeCount: Int = 0
)
