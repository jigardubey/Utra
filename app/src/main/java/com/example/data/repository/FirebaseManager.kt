package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.data.model.BannerImage
import com.example.data.model.Coupon
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentApprovalStatus
import com.example.data.model.PaymentSettings
import com.example.data.model.Product
import com.example.data.model.UserAddress
import com.example.data.model.UserProfile
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

object FirebaseManager {
    const val ADMIN_EMAIL = "jigardubey811@gmail.com"
    private const val TAG = "FirebaseManager"

    fun init(context: Context) {
        val appContext = context.applicationContext
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            try {
                val options = FirebaseOptions.fromResource(appContext)
                if (options != null) {
                    FirebaseApp.initializeApp(appContext, options)
                } else {
                    initializeFallback(appContext)
                }
            } catch (e: Exception) {
                initializeFallback(appContext)
            }
        }
    }

    private fun initializeFallback(context: Context) {
        try {
            val fallbackOptions = FirebaseOptions.Builder()
                .setApplicationId("1:1234567890:android:abcdef123456")
                .setApiKey("AIzaSyFakeKeyForFallbackInitialization")
                .setProjectId("nexus-store-app")
                .setStorageBucket("nexus-store-app.appspot.com")
                .build()
            FirebaseApp.initializeApp(context, fallbackOptions)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize fallback FirebaseApp", e)
        }
    }

    private val auth: FirebaseAuth?
        get() = try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.e(TAG, "Auth init failed: ${e.message}")
            null
        }

    private val firestore: FirebaseFirestore?
        get() = try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.e(TAG, "Firestore init failed: ${e.message}")
            null
        }

    private val storage: FirebaseStorage?
        get() = try {
            FirebaseStorage.getInstance()
        } catch (e: Exception) {
            Log.e(TAG, "Storage init failed: ${e.message}")
            null
        }

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    val isCurrentAdmin: Boolean
        get() = currentUser?.email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true

    val currentUserFlow: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { a ->
            trySend(a.currentUser)
        }
        auth?.addAuthStateListener(listener)
        trySend(auth?.currentUser)
        awaitClose { auth?.removeAuthStateListener(listener) }
    }

    val isAdminFlow: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { a ->
            val user = a.currentUser
            val isAdmin = user?.email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true
            trySend(isAdmin)
        }
        auth?.addAuthStateListener(listener)
        val user = auth?.currentUser
        trySend(user?.email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true)
        awaitClose { auth?.removeAuthStateListener(listener) }
    }

    // --- AUTH OPERATIONS ---
    suspend fun loginWithEmail(email: String, pass: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val authResult = auth?.signInWithEmailAndPassword(email, pass)?.await()
            val user = authResult?.user
            if (user != null) {
                val profile = fetchOrInitUserProfile(user)
                Result.success(profile)
            } else {
                Result.failure(Exception("Failed to log in with provided credentials."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerWithEmail(email: String, pass: String, name: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        try {
            val authResult = auth?.createUserWithEmailAndPassword(email, pass)?.await()
            val user = authResult?.user
            if (user != null) {
                val isAdmin = email.trim().equals(ADMIN_EMAIL, ignoreCase = true)
                val profile = UserProfile(
                    uid = user.uid,
                    email = user.email ?: email,
                    displayName = name,
                    isAdmin = isAdmin
                )
                saveUserProfile(profile)
                Result.success(profile)
            } else {
                Result.failure(Exception("User registration failed."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            auth?.sendPasswordResetEmail(email)?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth?.signOut()
    }

    suspend fun fetchOrInitUserProfile(user: FirebaseUser): UserProfile = withContext(Dispatchers.IO) {
        val uid = user.uid
        val isAdmin = user.email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true
        val docRef = firestore?.collection("users")?.document(uid)
        
        try {
            val snapshot = docRef?.get()?.await()
            if (snapshot != null && snapshot.exists()) {
                val email = snapshot.getString("email") ?: user.email ?: ""
                val displayName = snapshot.getString("displayName") ?: user.displayName ?: ""
                val phone = snapshot.getString("phone") ?: ""
                val photoUrl = snapshot.getString("photoUrl") ?: ""
                
                return@withContext UserProfile(
                    uid = uid,
                    email = email,
                    displayName = displayName.ifBlank { email.substringBefore("@") },
                    phone = phone,
                    photoUrl = photoUrl,
                    isAdmin = isAdmin
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching user profile", e)
        }

        val newProfile = UserProfile(
            uid = uid,
            email = user.email ?: "",
            displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Customer",
            isAdmin = isAdmin
        )
        saveUserProfile(newProfile)
        newProfile
    }

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        try {
            val data = mapOf(
                "uid" to profile.uid,
                "email" to profile.email,
                "displayName" to profile.displayName,
                "phone" to profile.phone,
                "photoUrl" to profile.photoUrl,
                "isAdmin" to profile.isAdmin
            )
            firestore?.collection("users")?.document(profile.uid)?.set(data, SetOptions.merge())?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving profile to Firestore", e)
        }
    }

    // --- REALTIME FIRESTORE PRODUCTS ---
    val productsFlow: Flow<List<Product>> = callbackFlow {
        val listenerRegistration = firestore?.collection("products")
            ?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Products snapshot error", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val products = snapshot.documents.mapNotNull { doc ->
                        try {
                            Product(
                                id = doc.id,
                                name = doc.getString("name") ?: "",
                                description = doc.getString("description") ?: "",
                                price = doc.getDouble("price") ?: 0.0,
                                originalPrice = doc.getDouble("originalPrice") ?: 0.0,
                                discountPercent = (doc.getLong("discountPercent") ?: 0L).toInt(),
                                category = doc.getString("category") ?: "General",
                                imageUrl = doc.getString("imageUrl") ?: "",
                                stockCount = (doc.getLong("stockCount") ?: 10L).toInt(),
                                isFeatured = doc.getBoolean("isFeatured") ?: false,
                                isBestSeller = doc.getBoolean("isBestSeller") ?: false,
                                rating = (doc.getDouble("rating") ?: 4.8).toFloat(),
                                reviewCount = (doc.getLong("reviewCount") ?: 12L).toInt(),
                                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) { null }
                    }
                    trySend(products)
                }
            }
        awaitClose { listenerRegistration?.remove() }
    }

    suspend fun saveProduct(product: Product) = withContext(Dispatchers.IO) {
        try {
            val docId = product.id.ifBlank { UUID.randomUUID().toString() }
            val data = mapOf(
                "id" to docId,
                "name" to product.name,
                "description" to product.description,
                "price" to product.price,
                "originalPrice" to product.originalPrice,
                "discountPercent" to product.discountPercent,
                "category" to product.category,
                "imageUrl" to product.imageUrl,
                "stockCount" to product.stockCount,
                "isFeatured" to product.isFeatured,
                "isBestSeller" to product.isBestSeller,
                "rating" to product.rating,
                "reviewCount" to product.reviewCount,
                "createdAt" to product.createdAt
            )
            firestore?.collection("products")?.document(docId)?.set(data, SetOptions.merge())?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving product to Firestore", e)
        }
    }

    suspend fun deleteProduct(productId: String) = withContext(Dispatchers.IO) {
        try {
            firestore?.collection("products")?.document(productId)?.delete()?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting product from Firestore", e)
        }
    }

    // --- REALTIME FIRESTORE ORDERS ---
    val ordersFlow: Flow<List<Order>> = callbackFlow {
        val listenerRegistration = firestore?.collection("orders")
            ?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Orders snapshot error", error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val orders = snapshot.documents.mapNotNull { doc ->
                        try {
                            val itemsRaw = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                            val items = itemsRaw.map { m ->
                                OrderItem(
                                    productId = m["productId"] as? String ?: "",
                                    productName = m["productName"] as? String ?: "",
                                    price = (m["price"] as? Number)?.toDouble() ?: 0.0,
                                    quantity = (m["quantity"] as? Number)?.toInt() ?: 1,
                                    imageUrl = m["imageUrl"] as? String ?: ""
                                )
                            }
                            val statusStr = doc.getString("status") ?: "Pending"
                            val status = OrderStatus.entries.find { it.label.equals(statusStr, ignoreCase = true) } ?: OrderStatus.PENDING

                            val approvalStr = doc.getString("paymentApprovalStatus") ?: "Pending Approval"
                            val approvalStatus = PaymentApprovalStatus.entries.find { it.label.equals(approvalStr, ignoreCase = true) } ?: PaymentApprovalStatus.PENDING_APPROVAL

                            Order(
                                id = doc.id,
                                customerUid = doc.getString("customerUid") ?: "",
                                customerName = doc.getString("customerName") ?: "",
                                customerEmail = doc.getString("customerEmail") ?: "",
                                customerPhone = doc.getString("customerPhone") ?: "",
                                customerAddress = doc.getString("customerAddress") ?: "",
                                totalAmount = doc.getDouble("totalAmount") ?: 0.0,
                                discountAmount = doc.getDouble("discountAmount") ?: 0.0,
                                couponCode = doc.getString("couponCode"),
                                status = status,
                                paymentMethod = doc.getString("paymentMethod") ?: "COD",
                                paymentScreenshotUrl = doc.getString("paymentScreenshotUrl"),
                                paymentApprovalStatus = approvalStatus,
                                paymentNotes = doc.getString("paymentNotes"),
                                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                                items = items
                            )
                        } catch (e: Exception) { null }
                    }
                    trySend(orders)
                }
            }
        awaitClose { listenerRegistration?.remove() }
    }

    suspend fun saveOrder(order: Order) = withContext(Dispatchers.IO) {
        try {
            val docId = order.id.ifBlank { "ORD-" + (1000..9999).random() }
            val itemsData = order.items.map { item ->
                mapOf(
                    "productId" to item.productId,
                    "productName" to item.productName,
                    "price" to item.price,
                    "quantity" to item.quantity,
                    "imageUrl" to item.imageUrl
                )
            }
            val data = mapOf(
                "id" to docId,
                "customerUid" to order.customerUid,
                "customerName" to order.customerName,
                "customerEmail" to order.customerEmail,
                "customerPhone" to order.customerPhone,
                "customerAddress" to order.customerAddress,
                "totalAmount" to order.totalAmount,
                "discountAmount" to order.discountAmount,
                "couponCode" to order.couponCode,
                "status" to order.status.label,
                "paymentMethod" to order.paymentMethod,
                "paymentScreenshotUrl" to order.paymentScreenshotUrl,
                "paymentApprovalStatus" to order.paymentApprovalStatus.label,
                "paymentNotes" to order.paymentNotes,
                "createdAt" to order.createdAt,
                "items" to itemsData
            )
            firestore?.collection("orders")?.document(docId)?.set(data, SetOptions.merge())?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving order to Firestore", e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus) = withContext(Dispatchers.IO) {
        try {
            firestore?.collection("orders")?.document(orderId)?.update("status", status.label)?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating order status in Firestore", e)
        }
    }

    suspend fun updatePaymentApproval(orderId: String, approvalStatus: PaymentApprovalStatus, notes: String?) = withContext(Dispatchers.IO) {
        try {
            val updates = mutableMapOf<String, Any>("paymentApprovalStatus" to approvalStatus.label)
            if (notes != null) updates["paymentNotes"] = notes
            firestore?.collection("orders")?.document(orderId)?.update(updates)?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error updating payment approval in Firestore", e)
        }
    }

    // --- PAYMENT SETTINGS ---
    val paymentSettingsFlow: Flow<PaymentSettings> = callbackFlow {
        val listenerRegistration = firestore?.collection("settings")?.document("payment")
            ?.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Payment settings snapshot error", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists()) {
                    val settings = PaymentSettings(
                        upiId = snapshot.getString("upiId") ?: "utra@upi",
                        accountHolderName = snapshot.getString("accountHolderName") ?: "UTRA Official",
                        bankName = snapshot.getString("bankName") ?: "State Bank of India",
                        accountNumber = snapshot.getString("accountNumber") ?: "123456789012",
                        ifscCode = snapshot.getString("ifscCode") ?: "SBIN0001234",
                        qrCodeUrl = snapshot.getString("qrCodeUrl") ?: "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=upi://pay?pa=utra@upi&pn=UTRA",
                        isCodEnabled = snapshot.getBoolean("isCodEnabled") ?: true,
                        isUpiEnabled = snapshot.getBoolean("isUpiEnabled") ?: true,
                        isQrEnabled = snapshot.getBoolean("isQrEnabled") ?: true
                    )
                    trySend(settings)
                } else {
                    trySend(PaymentSettings())
                }
            }
        awaitClose { listenerRegistration?.remove() }
    }

    suspend fun savePaymentSettings(settings: PaymentSettings) = withContext(Dispatchers.IO) {
        try {
            val data = mapOf(
                "upiId" to settings.upiId,
                "accountHolderName" to settings.accountHolderName,
                "bankName" to settings.bankName,
                "accountNumber" to settings.accountNumber,
                "ifscCode" to settings.ifscCode,
                "qrCodeUrl" to settings.qrCodeUrl,
                "isCodEnabled" to settings.isCodEnabled,
                "isUpiEnabled" to settings.isUpiEnabled,
                "isQrEnabled" to settings.isQrEnabled
            )
            firestore?.collection("settings")?.document("payment")?.set(data, SetOptions.merge())?.await()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving payment settings to Firestore", e)
        }
    }

    // --- FIREBASE STORAGE FILE UPLOADS ---
    suspend fun uploadImageToStorage(imageUri: Uri, folder: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileName = "$folder/${UUID.randomUUID()}.jpg"
            val ref = storage?.reference?.child(fileName)
            if (ref != null) {
                ref.putFile(imageUri).await()
                val downloadUrl = ref.downloadUrl.await().toString()
                Result.success(downloadUrl)
            } else {
                // Return URI string as fallback if storage ref is uninitialized
                Result.success(imageUri.toString())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading image to Firebase Storage, fallback to local URI", e)
            Result.success(imageUri.toString())
        }
    }
}
