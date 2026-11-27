package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.catalog.FitSphereStoreCatalog
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CartItem
import com.example.data.model.DeliveryAddress
import com.example.data.model.StoreFavorite
import com.example.data.model.StoreMeal
import com.example.data.model.StoreOrder
import com.example.data.model.StoreProduct
import com.example.data.model.StoreReview
import com.example.data.model.StoreSubscription
import com.example.data.model.StoreVendor
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FitSphereStoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing FitSphere Store.")
        if (expectedUserId != null && expectedUserId != uid) {
            throw IllegalStateException("Signed-in user mismatch.")
        }
        return uid
    }

    private fun <T> Flow<T>.unwrapFirestoreCatch(
        operationType: OperationType,
        path: String,
        expectedUid: String? = null
    ): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun isCurrentUserAdmin(): Boolean {
        val u = auth.currentUser ?: return false
        return u.email == "sathwikreddy2017@gmail.com" && u.isEmailVerified
    }

    // --- Real-Time Streams ---

    fun observeVendors(): Flow<List<StoreVendor>> = flow {
        requireUserId()
        val path = "store_vendors"
        emitAll(
            db.collection("store_vendors")
                .snapshots()
                .map { snap -> snap.toObjects(StoreVendor::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path)
        )
    }

    fun observeProducts(): Flow<List<StoreProduct>> = flow {
        requireUserId()
        val path = "store_products"
        emitAll(
            db.collection("store_products")
                .snapshots()
                .map { snap -> snap.toObjects(StoreProduct::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path)
        )
    }

    fun observeMeals(): Flow<List<StoreMeal>> = flow {
        requireUserId()
        val path = "store_meals"
        emitAll(
            db.collection("store_meals")
                .snapshots()
                .map { snap -> snap.toObjects(StoreMeal::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path)
        )
    }

    fun observeReviews(targetType: String, targetId: String): Flow<List<StoreReview>> = flow {
        requireUserId()
        val col = if (targetType == "meal") "store_meals" else "store_products"
        val path = "$col/$targetId/reviews"
        emitAll(
            db.collection(col).document(targetId).collection("reviews")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoreReview::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path)
        )
    }

    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/cart"
        emitAll(
            db.collection("users").document(uid).collection("cart")
                .snapshots()
                .map { snap -> snap.toObjects(CartItem::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeAddresses(userId: String): Flow<List<DeliveryAddress>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/addresses"
        emitAll(
            db.collection("users").document(uid).collection("addresses")
                .snapshots()
                .map { snap -> snap.toObjects(DeliveryAddress::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeFavorites(userId: String): Flow<List<StoreFavorite>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/storeFavorites"
        emitAll(
            db.collection("users").document(uid).collection("storeFavorites")
                .snapshots()
                .map { snap -> snap.toObjects(StoreFavorite::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeSubscriptions(userId: String): Flow<List<StoreSubscription>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/subscriptions"
        emitAll(
            db.collection("users").document(uid).collection("subscriptions")
                .snapshots()
                .map { snap -> snap.toObjects(StoreSubscription::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeMyOrders(userId: String): Flow<List<StoreOrder>> = flow {
        val uid = requireUserId(userId)
        val path = "store_orders"
        emitAll(
            db.collection("store_orders")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoreOrder::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeVendorOrders(userId: String): Flow<List<StoreOrder>> = flow {
        val uid = requireUserId(userId)
        val path = "store_orders"
        emitAll(
            db.collection("store_orders")
                .whereEqualTo("vendorOwnerUid", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoreOrder::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeAllOrdersForAdmin(): Flow<List<StoreOrder>> = flow {
        val uid = requireUserId()
        if (!isCurrentUserAdmin()) {
            emit(emptyList())
            return@flow
        }
        val path = "store_orders"
        emitAll(
            db.collection("store_orders")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StoreOrder::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    // --- Seeding (Admin Only) ---

    suspend fun seedInitialStoreIfAdmin(): Result<Unit> {
        if (!isCurrentUserAdmin()) return Result.success(Unit)
        val path = "store_products"
        return try {
            val uid = requireUserId()
            val existingProds = db.collection("store_products").limit(1).get().await()
            if (existingProds.isEmpty) {
                FitSphereStoreCatalog.defaultVendors(uid).forEach { v ->
                    db.collection("store_vendors").document(v.id).set(vendorCreatePayload(v)).await()
                }
                FitSphereStoreCatalog.defaultProducts(uid).forEach { p ->
                    db.collection("store_products").document(p.id).set(productCreatePayload(p)).await()
                }
            }
            val existingMeals = db.collection("store_meals").limit(1).get().await()
            if (existingMeals.isEmpty) {
                FitSphereStoreCatalog.defaultMeals(uid).forEach { m ->
                    db.collection("store_meals").document(m.id).set(mealCreatePayload(m)).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Cart Mutations ---

    suspend fun addOrIncrementCartItem(item: CartItem): Result<Unit> {
        val uid = requireUserId(item.userId)
        val safeDocId = "${item.itemType}_${item.itemId}_${item.variantLabel}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(110)
        val path = "users/$uid/cart/$safeDocId"
        return try {
            val docRef = db.collection("users").document(uid).collection("cart").document(safeDocId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "itemId" to item.itemId.take(128),
                        "itemType" to item.itemType,
                        "title" to item.title.take(120),
                        "variantLabel" to item.variantLabel.take(60),
                        "vendorId" to item.vendorId.ifBlank { "v_puremacro" }.take(128),
                        "vendorOwnerUid" to item.vendorOwnerUid.ifBlank { uid }.take(128),
                        "vendorName" to item.vendorName.ifBlank { "FitSphere Store" }.take(80),
                        "unitPriceInr" to item.unitPriceInr.coerceIn(1L, 100000L),
                        "proteinG" to item.proteinG.coerceIn(0.0, 500.0),
                        "calories" to item.calories.coerceIn(0L, 5000L),
                        "quantity" to item.quantity.coerceIn(1L, 20L),
                        "imageKey" to item.imageKey.take(60),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val curQty = snap.getLong("quantity") ?: 1L
                val nextQty = (curQty + item.quantity).coerceIn(1L, 20L)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty,
                        "variantLabel" to item.variantLabel.take(60),
                        "unitPriceInr" to item.unitPriceInr.coerceIn(1L, 100000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(userId: String, cartDocId: String, newQty: Long): Result<Unit> {
        val uid = requireUserId(userId)
        val path = "users/$uid/cart/$cartDocId"
        return try {
            val docRef = db.collection("users").document(uid).collection("cart").document(cartDocId)
            if (newQty <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to newQty.coerceIn(1L, 20L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearCart(userId: String): Result<Unit> {
        val uid = requireUserId(userId)
        val path = "users/$uid/cart"
        return try {
            val snap = db.collection("users").document(uid).collection("cart").get().await()
            snap.documents.forEach { it.reference.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Delivery Address CRUD ---

    suspend fun saveAddress(address: DeliveryAddress): Result<Unit> {
        val uid = requireUserId(address.userId)
        var path = "users/$uid/addresses"
        return try {
            val col = db.collection("users").document(uid).collection("addresses")
            val docRef = if (address.id.isNotBlank()) col.document(address.id) else col.document()
            path = docRef.path
            val exists = docRef.get().await().exists()
            if (!exists) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "label" to address.label.trim().ifBlank { "Home" }.take(30),
                        "fullName" to address.fullName.trim().ifBlank { "Customer" }.take(60),
                        "phone" to address.phone.trim().take(20),
                        "streetLine" to address.streetLine.trim().take(200),
                        "city" to address.city.trim().take(60),
                        "pincode" to address.pincode.trim().take(12),
                        "defaultAddress" to address.defaultAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "label" to address.label.trim().ifBlank { "Home" }.take(30),
                        "fullName" to address.fullName.trim().ifBlank { "Customer" }.take(60),
                        "phone" to address.phone.trim().take(20),
                        "streetLine" to address.streetLine.trim().take(200),
                        "city" to address.city.trim().take(60),
                        "pincode" to address.pincode.trim().take(12),
                        "defaultAddress" to address.defaultAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(userId: String, addressId: String): Result<Unit> {
        val uid = requireUserId(userId)
        val path = "users/$uid/addresses/$addressId"
        return try {
            db.collection("users").document(uid).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Favorites & Subscriptions ---

    suspend fun toggleFavorite(fav: StoreFavorite, currentlySaved: Boolean): Result<Unit> {
        val uid = requireUserId(fav.userId)
        val docId = "${fav.itemType}_${fav.itemId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(110)
        val path = "users/$uid/storeFavorites/$docId"
        return try {
            val ref = db.collection("users").document(uid).collection("storeFavorites").document(docId)
            if (currentlySaved) {
                ref.delete().await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "itemId" to fav.itemId.take(128),
                        "itemType" to fav.itemType,
                        "title" to fav.title.take(120),
                        "subtitle" to fav.subtitle.take(120),
                        "priceInr" to fav.priceInr.coerceIn(1L, 100000L),
                        "proteinG" to fav.proteinG.coerceIn(0.0, 500.0),
                        "imageKey" to fav.imageKey.take(60),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createSubscription(sub: StoreSubscription): Result<Unit> {
        val uid = requireUserId(sub.userId)
        var path = "users/$uid/subscriptions"
        return try {
            require(sub.confirmedConsent) { "Subscription consent must be confirmed." }
            val ref = db.collection("users").document(uid).collection("subscriptions").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to sub.title.take(120),
                    "itemId" to sub.itemId.take(128),
                    "itemType" to sub.itemType,
                    "variantLabel" to sub.variantLabel.take(60),
                    "vendorId" to sub.vendorId.ifBlank { "v_puremacro" }.take(128),
                    "vendorName" to sub.vendorName.ifBlank { "FitSphere Store" }.take(80),
                    "frequency" to sub.frequency,
                    "quantity" to sub.quantity.coerceIn(1L, 10L),
                    "pricePerDeliveryInr" to sub.pricePerDeliveryInr.coerceIn(1L, 100000L),
                    "status" to "active",
                    "nextDeliveryDateKey" to sub.nextDeliveryDateKey.ifBlank { todayDateKey() },
                    "confirmedConsent" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSubscriptionStatus(userId: String, subId: String, newStatus: String, newFreq: String, nextDateKey: String, quantity: Long): Result<Unit> {
        val uid = requireUserId(userId)
        val path = "users/$uid/subscriptions/$subId"
        return try {
            db.collection("users").document(uid).collection("subscriptions").document(subId).update(
                mapOf(
                    "frequency" to newFreq,
                    "quantity" to quantity.coerceIn(1L, 10L),
                    "status" to newStatus,
                    "nextDeliveryDateKey" to nextDateKey,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Reviews ---

    suspend fun addReview(review: StoreReview): Result<Unit> {
        val uid = requireUserId(review.userId)
        val colName = if (review.targetType == "meal") "store_meals" else "store_products"
        var path = "$colName/${review.targetId}/reviews"
        return try {
            val ref = db.collection(colName).document(review.targetId).collection("reviews").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "userName" to review.userName.trim().ifBlank { "FitSphere Member" }.take(60),
                    "targetId" to review.targetId.take(128),
                    "targetType" to review.targetType,
                    "rating" to review.rating.coerceIn(1L, 5L),
                    "comment" to review.comment.trim().take(500),
                    "verifiedBuyer" to review.verifiedBuyer,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Checkout & Orders ---

    suspend fun placeOrder(order: StoreOrder, cartItems: List<CartItem>): Result<String> {
        val uid = requireUserId(order.userId)
        var path = "store_orders"
        return try {
            val docRef = db.collection("store_orders").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "customerName" to order.customerName.trim().ifBlank { "Customer" }.take(60),
                "vendorId" to order.vendorId.ifBlank { "v_puremacro" }.take(128),
                "vendorOwnerUid" to order.vendorOwnerUid.ifBlank { uid }.take(128),
                "vendorName" to order.vendorName.ifBlank { "FitSphere Store" }.take(80),
                "items" to order.items.take(30),
                "subtotalInr" to order.subtotalInr.coerceAtLeast(1L),
                "discountInr" to order.discountInr.coerceAtLeast(0L),
                "deliveryFeeInr" to order.deliveryFeeInr.coerceIn(0L, 2000L),
                "totalInr" to order.totalInr.coerceAtLeast(1L),
                "addressSummary" to order.addressSummary.trim().take(300),
                "city" to order.city.trim().take(60),
                "pincode" to order.pincode.trim().take(12),
                "paymentMethod" to order.paymentMethod,
                "paymentStatus" to order.paymentStatus,
                "status" to "placed",
                "dateKey" to order.dateKey.ifBlank { todayDateKey() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            order.couponCode?.takeIf { it.isNotBlank() }?.let { payload["couponCode"] = it.take(30) }
            order.paymentReference?.takeIf { it.isNotBlank() }?.let { payload["paymentReference"] = it.take(120) }
            order.estimatedDelivery?.takeIf { it.isNotBlank() }?.let { payload["estimatedDelivery"] = it.take(80) }

            docRef.set(payload).await()

            // Decrement live Firestore inventory when document exists
            cartItems.forEach { ci ->
                val col = when (ci.itemType) {
                    "meal" -> "store_meals"
                    "product" -> "store_products"
                    else -> null
                }
                if (col != null) {
                    val itemRef = db.collection(col).document(ci.itemId)
                    val snap = runCatching { itemRef.get().await() }.getOrNull()
                    if (snap != null && snap.exists()) {
                        val currentStock = snap.getLong("stockCount") ?: 0L
                        val nextStock = (currentStock - ci.quantity).coerceAtLeast(0L)
                        if (nextStock < currentStock) {
                            runCatching {
                                itemRef.update(
                                    mapOf(
                                        "stockCount" to nextStock,
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                ).await()
                            }
                        }
                    }
                }
            }

            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyerUpdateOrderStatus(orderId: String, newStatus: String, reasonNote: String): Result<Unit> {
        requireUserId()
        val path = "store_orders/$orderId"
        return try {
            db.collection("store_orders").document(orderId).update(
                mapOf(
                    "status" to newStatus,
                    "trackingNote" to reasonNote.take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun vendorUpdateOrderTracking(
        orderId: String,
        newStatus: String,
        carrierName: String?,
        trackingCode: String?,
        trackingNote: String?,
        estimatedDelivery: String?
    ): Result<Unit> {
        requireUserId()
        val path = "store_orders/$orderId"
        return try {
            val payload = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            carrierName?.takeIf { it.isNotBlank() }?.let { payload["carrierName"] = it.take(80) }
            trackingCode?.takeIf { it.isNotBlank() }?.let { payload["trackingCode"] = it.take(80) }
            trackingNote?.takeIf { it.isNotBlank() }?.let { payload["trackingNote"] = it.take(240) }
            estimatedDelivery?.takeIf { it.isNotBlank() }?.let { payload["estimatedDelivery"] = it.take(80) }
            db.collection("store_orders").document(orderId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Vendor / Admin Portal ---

    suspend fun registerVendor(name: String, description: String, specialty: String, deliveryEstimate: String): Result<Unit> {
        val uid = requireUserId()
        var path = "store_vendors"
        return try {
            val ref = db.collection("store_vendors").document()
            path = ref.path
            val vendor = StoreVendor(
                id = ref.id,
                ownerUid = uid,
                name = name.trim().ifBlank { "My FitSphere Store" }.take(80),
                description = description.trim().ifBlank { "Healthy fitness food and nutrition." }.take(400),
                specialty = specialty.trim().ifBlank { "Nutrition" }.take(60),
                deliveryEstimate = deliveryEstimate.trim().ifBlank { "1-2 days" }.take(60),
                verified = isCurrentUserAdmin(),
                ratingAvg = 4.6
            )
            ref.set(vendorCreatePayload(vendor)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProduct(product: StoreProduct): Result<Unit> {
        val uid = requireUserId()
        val col = db.collection("store_products")
        val ref = if (product.id.isNotBlank()) col.document(product.id) else col.document()
        val path = ref.path
        return try {
            val existing = ref.get().await()
            if (!existing.exists()) {
                val toSave = product.copy(
                    id = ref.id,
                    vendorOwnerUid = if (isCurrentUserAdmin()) product.vendorOwnerUid.ifBlank { uid } else uid
                )
                ref.set(productCreatePayload(toSave)).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to product.name.trim().take(120),
                        "brand" to product.brand.trim().take(60),
                        "category" to product.category,
                        "description" to product.description.trim().take(800),
                        "priceInr" to product.priceInr.coerceIn(1L, 50000L),
                        "mrpInr" to product.mrpInr.coerceIn(1L, 60000L),
                        "servingSize" to product.servingSize.trim().take(60),
                        "proteinPerServingG" to product.proteinPerServingG.coerceIn(0.0, 200.0),
                        "caloriesPerServing" to product.caloriesPerServing.coerceIn(0L, 2000L),
                        "ingredients" to product.ingredients.take(30),
                        "allergens" to product.allergens.take(15),
                        "availableSizes" to product.availableSizes.ifEmpty { listOf("Standard") }.take(10),
                        "vegetarian" to product.vegetarian,
                        "vegan" to product.vegan,
                        "safetyNotice" to product.safetyNotice.take(500),
                        "foodAlternativeTip" to product.foodAlternativeTip.take(300),
                        "imageKey" to product.imageKey.take(60),
                        "stockCount" to product.stockCount.coerceIn(0L, 100000L),
                        "available" to product.available,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertMeal(meal: StoreMeal): Result<Unit> {
        val uid = requireUserId()
        val col = db.collection("store_meals")
        val ref = if (meal.id.isNotBlank()) col.document(meal.id) else col.document()
        val path = ref.path
        return try {
            val existing = ref.get().await()
            if (!existing.exists()) {
                val toSave = meal.copy(
                    id = ref.id,
                    vendorOwnerUid = if (isCurrentUserAdmin()) meal.vendorOwnerUid.ifBlank { uid } else uid
                )
                ref.set(mealCreatePayload(toSave)).await()
            } else {
                ref.update(
                    mapOf(
                        "name" to meal.name.trim().take(120),
                        "category" to meal.category,
                        "description" to meal.description.trim().take(600),
                        "ingredients" to meal.ingredients.take(30),
                        "allergens" to meal.allergens.take(15),
                        "proteinG" to meal.proteinG.coerceIn(0.0, 300.0),
                        "calories" to meal.calories.coerceIn(0L, 4000L),
                        "carbsG" to meal.carbsG.coerceIn(0.0, 500.0),
                        "fatG" to meal.fatG.coerceIn(0.0, 250.0),
                        "priceInr" to meal.priceInr.coerceIn(1L, 20000L),
                        "portionSize" to meal.portionSize.trim().take(80),
                        "prepDetails" to meal.prepDetails.trim().take(400),
                        "deliveryEstimate" to meal.deliveryEstimate.trim().take(80),
                        "vegetarian" to meal.vegetarian,
                        "vegan" to meal.vegan,
                        "cuisine" to meal.cuisine.trim().take(40),
                        "imageKey" to meal.imageKey.take(60),
                        "stockCount" to meal.stockCount.coerceIn(0L, 10000L),
                        "available" to meal.available,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun vendorCreatePayload(v: StoreVendor): Map<String, Any> = mapOf(
        "ownerUid" to v.ownerUid,
        "name" to v.name.take(80),
        "description" to v.description.take(400),
        "specialty" to v.specialty.take(60),
        "deliveryEstimate" to v.deliveryEstimate.take(60),
        "verified" to v.verified,
        "ratingAvg" to v.ratingAvg.coerceIn(0.0, 5.0),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun productCreatePayload(p: StoreProduct): Map<String, Any> = mapOf(
        "vendorId" to p.vendorId,
        "vendorOwnerUid" to p.vendorOwnerUid,
        "vendorName" to p.vendorName.take(80),
        "vendorVerified" to p.vendorVerified,
        "name" to p.name.take(120),
        "brand" to p.brand.take(60),
        "category" to p.category,
        "description" to p.description.take(800),
        "priceInr" to p.priceInr.coerceIn(1L, 50000L),
        "mrpInr" to p.mrpInr.coerceIn(1L, 60000L),
        "servingSize" to p.servingSize.take(60),
        "proteinPerServingG" to p.proteinPerServingG.coerceIn(0.0, 200.0),
        "caloriesPerServing" to p.caloriesPerServing.coerceIn(0L, 2000L),
        "ingredients" to p.ingredients.take(30),
        "allergens" to p.allergens.take(15),
        "availableSizes" to p.availableSizes.ifEmpty { listOf("1 kg") }.take(10),
        "vegetarian" to p.vegetarian,
        "vegan" to p.vegan,
        "safetyNotice" to p.safetyNotice.take(500),
        "foodAlternativeTip" to p.foodAlternativeTip.take(300),
        "imageKey" to p.imageKey.take(60),
        "stockCount" to p.stockCount.coerceIn(0L, 100000L),
        "available" to p.available,
        "ratingAvg" to p.ratingAvg.coerceIn(0.0, 5.0),
        "reviewCount" to p.reviewCount.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun mealCreatePayload(m: StoreMeal): Map<String, Any> = mapOf(
        "vendorId" to m.vendorId,
        "vendorOwnerUid" to m.vendorOwnerUid,
        "vendorName" to m.vendorName.take(80),
        "vendorVerified" to m.vendorVerified,
        "name" to m.name.take(120),
        "category" to m.category,
        "description" to m.description.take(600),
        "ingredients" to m.ingredients.take(30),
        "allergens" to m.allergens.take(15),
        "proteinG" to m.proteinG.coerceIn(0.0, 300.0),
        "calories" to m.calories.coerceIn(0L, 4000L),
        "carbsG" to m.carbsG.coerceIn(0.0, 500.0),
        "fatG" to m.fatG.coerceIn(0.0, 250.0),
        "priceInr" to m.priceInr.coerceIn(1L, 20000L),
        "portionSize" to m.portionSize.take(80),
        "prepDetails" to m.prepDetails.take(400),
        "deliveryEstimate" to m.deliveryEstimate.take(80),
        "vegetarian" to m.vegetarian,
        "vegan" to m.vegan,
        "cuisine" to m.cuisine.take(40),
        "imageKey" to m.imageKey.take(60),
        "stockCount" to m.stockCount.coerceIn(0L, 10000L),
        "available" to m.available,
        "ratingAvg" to m.ratingAvg.coerceIn(0.0, 5.0),
        "reviewCount" to m.reviewCount.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
