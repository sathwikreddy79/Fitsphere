package com.example.ui.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.ai.FitSphereAiRepository
import com.example.data.catalog.FitSphereStoreCatalog
import com.example.data.model.CartItem
import com.example.data.model.ChatMessage
import com.example.data.model.DeliveryAddress
import com.example.data.model.MealBundle
import com.example.data.model.MealLog
import com.example.data.model.StoreFavorite
import com.example.data.model.StoreMeal
import com.example.data.model.StoreOrder
import com.example.data.model.StoreProduct
import com.example.data.model.StoreReview
import com.example.data.model.StoreSubscription
import com.example.data.model.StoreVendor
import com.example.data.model.UserProfile
import com.example.data.repository.FitSphereStoreRepository
import com.razorpay.Checkout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class PendingRazorpayCheckout(
    val customerName: String,
    val addressSummary: String,
    val city: String,
    val pincode: String,
    val couponCode: String?,
    val cartSnapshot: List<CartItem>,
    val subtotalInr: Long,
    val discountInr: Long,
    val deliveryFeeInr: Long,
    val totalInr: Long
)

data class CartPricingSummary(
    val subtotalInr: Long = 0L,
    val discountInr: Long = 0L,
    val deliveryFeeInr: Long = 0L,
    val totalInr: Long = 0L,
    val appliedCoupon: String? = null,
    val couponMessage: String? = null,
    val totalProteinG: Double = 0.0
)

class FitSphereStoreViewModel(
    private val storeRepository: FitSphereStoreRepository,
    private val aiRepository: FitSphereAiRepository,
    val currentUserId: String,
    val userEmail: String?,
    val isEmailVerified: Boolean
) : ViewModel() {

    val isAdmin: Boolean = userEmail == "sathwikreddy2017@gmail.com" && isEmailVerified

    val isRazorpayConfigured: Boolean
        get() = BuildConfig.RAZORPAY_KEY_ID.isNotBlank() &&
            BuildConfig.RAZORPAY_KEY_ID != "MY_RAZORPAY_KEY_ID"

    private val _storeFeedback = MutableStateFlow<String?>(null)
    val storeFeedback: StateFlow<String?> = _storeFeedback.asStateFlow()

    fun clearStoreFeedback() {
        _storeFeedback.value = null
    }

    private fun postMessage(msg: String) {
        _storeFeedback.value = msg
    }

    private fun <T> Flow<T>.safeState(initial: T, tag: String): StateFlow<T> =
        this.catch { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "Store stream error ($tag)", err)
            emit(initial)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    private val firestoreVendors: StateFlow<List<StoreVendor>> =
        storeRepository.observeVendors().safeState(emptyList(), "vendors")

    private val firestoreProducts: StateFlow<List<StoreProduct>> =
        storeRepository.observeProducts().safeState(emptyList(), "products")

    private val firestoreMeals: StateFlow<List<StoreMeal>> =
        storeRepository.observeMeals().safeState(emptyList(), "meals")

    val vendorsState: StateFlow<List<StoreVendor>> = firestoreVendors.combine(
        MutableStateFlow(FitSphereStoreCatalog.defaultVendors(currentUserId))
    ) { remote, defaults ->
        val byId = defaults.associateBy { it.id }.toMutableMap()
        remote.forEach { byId[it.id] = it }
        byId.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), FitSphereStoreCatalog.defaultVendors(currentUserId))

    val productsState: StateFlow<List<StoreProduct>> = firestoreProducts.combine(
        MutableStateFlow(FitSphereStoreCatalog.defaultProducts(currentUserId))
    ) { remote, defaults ->
        val byId = defaults.associateBy { it.id }.toMutableMap()
        remote.forEach { byId[it.id] = it }
        byId.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), FitSphereStoreCatalog.defaultProducts(currentUserId))

    val mealsState: StateFlow<List<StoreMeal>> = firestoreMeals.combine(
        MutableStateFlow(FitSphereStoreCatalog.defaultMeals(currentUserId))
    ) { remote, defaults ->
        val byId = defaults.associateBy { it.id }.toMutableMap()
        remote.forEach { byId[it.id] = it }
        byId.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), FitSphereStoreCatalog.defaultMeals(currentUserId))

    val cartItemsState: StateFlow<List<CartItem>> =
        storeRepository.observeCart(currentUserId).safeState(emptyList(), "cart")

    val addressesState: StateFlow<List<DeliveryAddress>> =
        storeRepository.observeAddresses(currentUserId).safeState(emptyList(), "addresses")

    val favoritesState: StateFlow<List<StoreFavorite>> =
        storeRepository.observeFavorites(currentUserId).safeState(emptyList(), "favorites")

    val subscriptionsState: StateFlow<List<StoreSubscription>> =
        storeRepository.observeSubscriptions(currentUserId).safeState(emptyList(), "subscriptions")

    val myOrdersState: StateFlow<List<StoreOrder>> =
        storeRepository.observeMyOrders(currentUserId).safeState(emptyList(), "myOrders")

    val vendorOrdersState: StateFlow<List<StoreOrder>> =
        storeRepository.observeVendorOrders(currentUserId).safeState(emptyList(), "vendorOrders")

    val allAdminOrdersState: StateFlow<List<StoreOrder>> =
        storeRepository.observeAllOrdersForAdmin().safeState(emptyList(), "adminOrders")

    private val _couponInput = MutableStateFlow("")
    val couponInput: StateFlow<String> = _couponInput.asStateFlow()

    val cartPricingState: StateFlow<CartPricingSummary> = combine(cartItemsState, _couponInput) { items, codeRaw ->
        val subtotal = items.sumOf { it.unitPriceInr * it.quantity }
        val totalProtein = items.sumOf { it.proteinG * it.quantity }
        val deliveryFee = if (subtotal == 0L || subtotal >= 999L) 0L else 49L
        val cleanCode = codeRaw.trim().uppercase()
        val promo = FitSphereStoreCatalog.promoCodes[cleanCode]
        var discount = 0L
        var applied: String? = null
        var message: String? = null
        if (cleanCode.isNotEmpty()) {
            if (promo == null) {
                message = "Unknown promo code. Try FIT10 or BUNDLE15."
            } else if (subtotal < promo.minOrderInr) {
                message = "Add ₹${promo.minOrderInr - subtotal} more to apply ${promo.code}."
            } else {
                discount = ((subtotal * promo.percent) / 100L).coerceAtMost(promo.maxDiscountInr)
                applied = promo.code
                message = "${promo.code} applied (-₹$discount)"
            }
        }
        val total = (subtotal - discount + deliveryFee).coerceAtLeast(if (subtotal > 0L) 1L else 0L)
        CartPricingSummary(
            subtotalInr = subtotal,
            discountInr = discount,
            deliveryFeeInr = deliveryFee,
            totalInr = total,
            appliedCoupon = applied,
            couponMessage = message,
            totalProteinG = totalProtein
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CartPricingSummary())

    // --- Selected Detail Reviews Stream ---
    private val _selectedReviewTarget = MutableStateFlow<Pair<String, String>?>(null)
    private val _reviewsList = MutableStateFlow<List<StoreReview>>(emptyList())
    val selectedReviewsState: StateFlow<List<StoreReview>> = _reviewsList.asStateFlow()
    private var reviewsJob: Job? = null

    fun loadReviews(targetType: String, targetId: String) {
        if (_selectedReviewTarget.value == (targetType to targetId)) return
        _selectedReviewTarget.value = targetType to targetId
        reviewsJob?.cancel()
        reviewsJob = viewModelScope.launch {
            storeRepository.observeReviews(targetType, targetId)
                .catch { emit(emptyList()) }
                .collect { _reviewsList.value = it }
        }
    }

    // --- Comparison Selection (Up to 2 Products) ---
    private val _compareProductIds = MutableStateFlow<List<String>>(emptyList())
    val compareProductIds: StateFlow<List<String>> = _compareProductIds.asStateFlow()

    fun toggleCompareProduct(productId: String) {
        _compareProductIds.update { current ->
            when {
                productId in current -> current - productId
                current.size < 2 -> current + productId
                else -> listOf(current.last(), productId)
            }
        }
    }

    fun clearCompare() {
        _compareProductIds.value = emptyList()
    }

    // --- AI Shopping Assistant & Recommendations ---
    private val _shoppingChatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_shop_ai",
                fromUser = false,
                text = "Welcome to the FitSphere Smart Protein Shopping Assistant! Ask me to compare two products, find vegetarian/budget options under ₹200, plan a weekly protein budget, or suggest whole-food alternatives."
            )
        )
    )
    val shoppingChatMessages: StateFlow<List<ChatMessage>> = _shoppingChatMessages.asStateFlow()

    private val _shoppingChatBusy = MutableStateFlow(false)
    val shoppingChatBusy: StateFlow<Boolean> = _shoppingChatBusy.asStateFlow()

    private val _aiRecText = MutableStateFlow<String?>(null)
    val aiRecText: StateFlow<String?> = _aiRecText.asStateFlow()

    private val _aiRecBusy = MutableStateFlow(false)
    val aiRecBusy: StateFlow<Boolean> = _aiRecBusy.asStateFlow()

    private var assistantJob: Job? = null
    private var recJob: Job? = null
    private var pendingRazorpay: PendingRazorpayCheckout? = null
    private val _checkoutInProgress = MutableStateFlow(false)
    val checkoutInProgress: StateFlow<Boolean> = _checkoutInProgress.asStateFlow()

    init {
        viewModelScope.launch {
            storeRepository.seedInitialStoreIfAdmin()
        }
        viewModelScope.launch(Dispatchers.IO) {
            aiRepository.warmUp()
        }
    }

    fun applyCouponCode(code: String) {
        _couponInput.value = code.trim().uppercase()
    }

    // --- Catalog Actions ---

    fun addProductToCart(product: StoreProduct, variantSize: String) {
        viewModelScope.launch {
            if (!product.available || product.stockCount <= 0L) {
                postMessage("${product.name} is currently out of stock.")
                return@launch
            }
            val item = CartItem(
                userId = currentUserId,
                itemId = product.id,
                itemType = "product",
                title = product.name,
                variantLabel = variantSize.ifBlank { product.availableSizes.firstOrNull() ?: "Standard" },
                vendorId = product.vendorId,
                vendorOwnerUid = product.vendorOwnerUid,
                vendorName = product.vendorName,
                unitPriceInr = product.priceInr,
                proteinG = product.proteinPerServingG,
                calories = product.caloriesPerServing,
                quantity = 1L,
                imageKey = product.imageKey
            )
            storeRepository.addOrIncrementCartItem(item)
                .onSuccess { postMessage("Added ${product.name} to cart") }
                .onFailure { postMessage(it.message ?: "Failed to add to cart") }
        }
    }

    fun addMealToCart(meal: StoreMeal) {
        viewModelScope.launch {
            if (!meal.available || meal.stockCount <= 0L) {
                postMessage("${meal.name} is currently unavailable.")
                return@launch
            }
            val item = CartItem(
                userId = currentUserId,
                itemId = meal.id,
                itemType = "meal",
                title = meal.name,
                variantLabel = meal.portionSize,
                vendorId = meal.vendorId,
                vendorOwnerUid = meal.vendorOwnerUid,
                vendorName = meal.vendorName,
                unitPriceInr = meal.priceInr,
                proteinG = meal.proteinG,
                calories = meal.calories,
                quantity = 1L,
                imageKey = meal.imageKey
            )
            storeRepository.addOrIncrementCartItem(item)
                .onSuccess { postMessage("Added ${meal.name} to cart") }
                .onFailure { postMessage(it.message ?: "Failed to add meal") }
        }
    }

    fun addBundleToCart(bundle: MealBundle) {
        viewModelScope.launch {
            val vendorOwner = vendorsState.value.firstOrNull { it.id == bundle.vendorId }?.ownerUid ?: currentUserId
            val item = CartItem(
                userId = currentUserId,
                itemId = bundle.id,
                itemType = "bundle",
                title = bundle.title,
                variantLabel = bundle.servingsLabel.take(55),
                vendorId = bundle.vendorId,
                vendorOwnerUid = vendorOwner,
                vendorName = bundle.vendorName,
                unitPriceInr = bundle.priceInr,
                proteinG = bundle.dailyProteinEstG,
                calories = bundle.dailyCaloriesEst.toLong(),
                quantity = 1L,
                imageKey = bundle.imageKey
            )
            storeRepository.addOrIncrementCartItem(item)
                .onSuccess { postMessage("Added ${bundle.title} to cart") }
                .onFailure { postMessage(it.message ?: "Failed to add bundle") }
        }
    }

    fun updateCartItemQuantity(cartDocId: String, newQty: Long) {
        viewModelScope.launch {
            storeRepository.updateCartQuantity(currentUserId, cartDocId, newQty)
        }
    }

    fun toggleFavoriteProduct(product: StoreProduct) {
        val saved = favoritesState.value.any { it.itemType == "product" && it.itemId == product.id }
        viewModelScope.launch {
            storeRepository.toggleFavorite(
                StoreFavorite(
                    userId = currentUserId,
                    itemId = product.id,
                    itemType = "product",
                    title = product.name,
                    subtitle = "${product.brand} • ${product.proteinPerServingG.toInt()}g protein",
                    priceInr = product.priceInr,
                    proteinG = product.proteinPerServingG,
                    imageKey = product.imageKey
                ),
                currentlySaved = saved
            ).onSuccess { postMessage(if (saved) "Removed from saved" else "Saved to favorites") }
        }
    }

    fun toggleFavoriteMeal(meal: StoreMeal) {
        val saved = favoritesState.value.any { it.itemType == "meal" && it.itemId == meal.id }
        viewModelScope.launch {
            storeRepository.toggleFavorite(
                StoreFavorite(
                    userId = currentUserId,
                    itemId = meal.id,
                    itemType = "meal",
                    title = meal.name,
                    subtitle = "${meal.portionSize} • ${meal.proteinG.toInt()}g protein",
                    priceInr = meal.priceInr,
                    proteinG = meal.proteinG,
                    imageKey = meal.imageKey
                ),
                currentlySaved = saved
            ).onSuccess { postMessage(if (saved) "Removed from saved" else "Saved meal to favorites") }
        }
    }

    fun addProductOrMealReview(targetType: String, targetId: String, userName: String, rating: Int, comment: String) {
        if (comment.isBlank()) return
        viewModelScope.launch {
            val verifiedBuyer = myOrdersState.value.any { order ->
                order.items.any { it["itemId"] == targetId }
            }
            storeRepository.addReview(
                StoreReview(
                    userId = currentUserId,
                    userName = userName,
                    targetId = targetId,
                    targetType = targetType,
                    rating = rating.toLong().coerceIn(1L, 5L),
                    comment = comment.trim(),
                    verifiedBuyer = verifiedBuyer
                )
            ).onSuccess { postMessage("Review published!") }
                .onFailure { postMessage(it.message ?: "Unable to submit review") }
        }
    }

    // --- Addresses ---

    fun saveDeliveryAddress(label: String, fullName: String, phone: String, streetLine: String, city: String, pincode: String, makeDefault: Boolean) {
        if (fullName.isBlank() || phone.length < 6 || streetLine.length < 3 || city.length < 2 || pincode.length < 4) {
            postMessage("Please fill complete address, phone, city, and pincode.")
            return
        }
        viewModelScope.launch {
            storeRepository.saveAddress(
                DeliveryAddress(
                    userId = currentUserId,
                    label = label,
                    fullName = fullName,
                    phone = phone,
                    streetLine = streetLine,
                    city = city,
                    pincode = pincode,
                    defaultAddress = makeDefault || addressesState.value.isEmpty()
                )
            ).onSuccess { postMessage("Delivery address saved") }
                .onFailure { postMessage(it.message ?: "Could not save address") }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            storeRepository.deleteAddress(currentUserId, addressId)
                .onSuccess { postMessage("Address removed") }
        }
    }

    // --- Checkout (Pay on Delivery & Honest Razorpay Integration) ---

    fun placeCodOrder(address: DeliveryAddress) {
        val cart = cartItemsState.value
        val pricing = cartPricingState.value
        if (cart.isEmpty()) {
            postMessage("Cart is empty.")
            return
        }
        viewModelScope.launch {
            _checkoutInProgress.value = true
            val result = submitGroupedOrders(
                cart = cart,
                pricing = pricing,
                address = address,
                paymentMethod = "cod",
                paymentStatus = "pending_cod",
                paymentReference = null
            )
            _checkoutInProgress.value = false
            result.onSuccess { count ->
                storeRepository.clearCart(currentUserId)
                _couponInput.value = ""
                postMessage("Order${if (count > 1) "s ($count)" else ""} placed with Pay on Delivery!")
            }.onFailure {
                postMessage(it.message ?: "Failed to place order")
            }
        }
    }

    fun initiateRazorpayCheckout(activity: Activity, address: DeliveryAddress) {
        if (!isRazorpayConfigured) {
            postMessage("Online Razorpay checkout requires RAZORPAY_KEY_ID in Secrets. Please use Pay on Delivery.")
            return
        }
        val cart = cartItemsState.value
        val pricing = cartPricingState.value
        if (cart.isEmpty()) {
            postMessage("Cart is empty.")
            return
        }
        pendingRazorpay = PendingRazorpayCheckout(
            customerName = address.fullName,
            addressSummary = "${address.streetLine}, ${address.city} - ${address.pincode} (${address.phone})",
            city = address.city,
            pincode = address.pincode,
            couponCode = pricing.appliedCoupon,
            cartSnapshot = cart,
            subtotalInr = pricing.subtotalInr,
            discountInr = pricing.discountInr,
            deliveryFeeInr = pricing.deliveryFeeInr,
            totalInr = pricing.totalInr
        )
        try {
            Checkout.preload(activity.applicationContext)
            val checkout = Checkout()
            checkout.setKeyID(BuildConfig.RAZORPAY_KEY_ID)
            val options = JSONObject().apply {
                put("name", "FitSphere Store")
                put("description", "Protein & Healthy Meals (${cart.size} items)")
                put("currency", "INR")
                put("amount", pricing.totalInr * 100L)
                put("prefill", JSONObject().apply {
                    put("email", userEmail ?: "")
                    put("contact", address.phone)
                })
            }
            checkout.open(activity, options)
        } catch (e: Exception) {
            pendingRazorpay = null
            postMessage("Unable to open Razorpay Checkout: ${e.message}")
        }
    }

    fun onRazorpaySuccess(razorpayPaymentId: String?) {
        val pending = pendingRazorpay ?: return
        pendingRazorpay = null
        val refId = razorpayPaymentId?.takeIf { it.isNotBlank() } ?: run {
            postMessage("Payment reference missing; order not recorded.")
            return
        }
        viewModelScope.launch {
            _checkoutInProgress.value = true
            val syntheticAddress = DeliveryAddress(
                userId = currentUserId,
                fullName = pending.customerName,
                streetLine = pending.addressSummary,
                city = pending.city,
                pincode = pending.pincode
            )
            val pricing = CartPricingSummary(
                subtotalInr = pending.subtotalInr,
                discountInr = pending.discountInr,
                deliveryFeeInr = pending.deliveryFeeInr,
                totalInr = pending.totalInr,
                appliedCoupon = pending.couponCode
            )
            val result = submitGroupedOrders(
                cart = pending.cartSnapshot,
                pricing = pricing,
                address = syntheticAddress,
                paymentMethod = "razorpay",
                paymentStatus = "paid",
                paymentReference = refId
            )
            _checkoutInProgress.value = false
            result.onSuccess {
                storeRepository.clearCart(currentUserId)
                _couponInput.value = ""
                postMessage("Razorpay payment verified! Order placed ($refId).")
            }.onFailure {
                postMessage("Payment received ($refId) but order save failed: ${it.message}")
            }
        }
    }

    fun onRazorpayError(code: Int, description: String?) {
        pendingRazorpay = null
        postMessage("Payment cancelled or failed ($code): ${description ?: "Try again or choose Pay on Delivery"}")
    }

    private suspend fun submitGroupedOrders(
        cart: List<CartItem>,
        pricing: CartPricingSummary,
        address: DeliveryAddress,
        paymentMethod: String,
        paymentStatus: String,
        paymentReference: String?
    ): Result<Int> {
        val grouped = cart.groupBy { it.vendorId.ifBlank { "v_puremacro" } }
        var isFirstGroup = true
        var placedCount = 0
        for ((vendorId, items) in grouped) {
            val groupSubtotal = items.sumOf { it.unitPriceInr * it.quantity }.coerceAtLeast(1L)
            val groupDiscount = if (isFirstGroup) pricing.discountInr.coerceAtMost(groupSubtotal - 1L) else 0L
            val groupDelivery = if (isFirstGroup) pricing.deliveryFeeInr else 0L
            isFirstGroup = false
            val first = items.first()
            val mappedItems = items.map { ci ->
                mapOf(
                    "itemId" to ci.itemId,
                    "itemType" to ci.itemType,
                    "title" to ci.title,
                    "variantLabel" to ci.variantLabel,
                    "quantity" to ci.quantity,
                    "unitPriceInr" to ci.unitPriceInr,
                    "proteinG" to ci.proteinG,
                    "calories" to ci.calories
                )
            }
            val order = StoreOrder(
                userId = currentUserId,
                customerName = address.fullName.ifBlank { "FitSphere Member" },
                vendorId = vendorId,
                vendorOwnerUid = first.vendorOwnerUid.ifBlank { currentUserId },
                vendorName = first.vendorName.ifBlank { "FitSphere Store" },
                items = mappedItems,
                subtotalInr = groupSubtotal,
                discountInr = groupDiscount,
                deliveryFeeInr = groupDelivery,
                totalInr = (groupSubtotal - groupDiscount + groupDelivery).coerceAtLeast(1L),
                couponCode = if (groupDiscount > 0L) pricing.appliedCoupon else null,
                addressSummary = if (address.phone.isNotBlank()) "${address.streetLine}, ${address.city} (${address.phone})" else address.streetLine,
                city = address.city,
                pincode = address.pincode,
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                paymentReference = paymentReference,
                status = "placed",
                dateKey = storeRepository.todayDateKey()
            )
            val res = storeRepository.placeOrder(order, items)
            if (res.isFailure) return Result.failure(res.exceptionOrNull() ?: Exception("Order failed"))
            placedCount++
        }
        return Result.success(placedCount)
    }

    // --- Order Tracking, Cancel, Return & Reorder ---

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            storeRepository.buyerUpdateOrderStatus(orderId, "cancelled", "Cancelled by customer before dispatch")
                .onSuccess { postMessage("Order cancelled") }
                .onFailure { postMessage(it.message ?: "Unable to cancel order") }
        }
    }

    fun requestReturnOrder(orderId: String) {
        viewModelScope.launch {
            storeRepository.buyerUpdateOrderStatus(orderId, "returned", "Return requested via FitSphere Store policy")
                .onSuccess { postMessage("Return requested") }
                .onFailure { postMessage(it.message ?: "Unable to request return") }
        }
    }

    fun reorderFromOrder(order: StoreOrder) {
        viewModelScope.launch {
            order.items.forEach { map ->
                val itemId = map["itemId"] as? String ?: return@forEach
                val itemType = map["itemType"] as? String ?: "product"
                val title = map["title"] as? String ?: "FitSphere Item"
                val variant = map["variantLabel"] as? String ?: "Standard"
                val price = (map["unitPriceInr"] as? Number)?.toLong() ?: 199L
                val qty = (map["quantity"] as? Number)?.toLong() ?: 1L
                val protein = (map["proteinG"] as? Number)?.toDouble() ?: 20.0
                val cals = (map["calories"] as? Number)?.toLong() ?: 200L
                storeRepository.addOrIncrementCartItem(
                    CartItem(
                        userId = currentUserId,
                        itemId = itemId,
                        itemType = itemType,
                        title = title,
                        variantLabel = variant,
                        vendorId = order.vendorId,
                        vendorOwnerUid = order.vendorOwnerUid,
                        vendorName = order.vendorName,
                        unitPriceInr = price,
                        proteinG = protein,
                        calories = cals,
                        quantity = qty,
                        imageKey = if (itemType == "meal") "meal_bowl" else "whey"
                    )
                )
            }
            postMessage("Items added back to cart!")
        }
    }

    // --- Subscriptions ---

    fun createRepeatOrderSubscription(
        title: String,
        itemId: String,
        itemType: String,
        variantLabel: String,
        vendorId: String,
        vendorName: String,
        frequency: String,
        pricePerDeliveryInr: Long,
        confirmedConsent: Boolean
    ) {
        if (!confirmedConsent) {
            postMessage("Please confirm recurring delivery schedule & pricing consent first.")
            return
        }
        val cal = Calendar.getInstance().apply {
            val days = when (frequency) {
                "biweekly" -> 14
                "monthly" -> 30
                else -> 7
            }
            add(Calendar.DAY_OF_YEAR, days)
        }
        val nextKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        viewModelScope.launch {
            storeRepository.createSubscription(
                StoreSubscription(
                    userId = currentUserId,
                    title = title,
                    itemId = itemId,
                    itemType = itemType,
                    variantLabel = variantLabel,
                    vendorId = vendorId,
                    vendorName = vendorName,
                    frequency = frequency,
                    quantity = 1L,
                    pricePerDeliveryInr = pricePerDeliveryInr,
                    status = "active",
                    nextDeliveryDateKey = nextKey,
                    confirmedConsent = true
                )
            ).onSuccess { postMessage("Repeat order subscription activated ($frequency)!") }
                .onFailure { postMessage(it.message ?: "Failed to create subscription") }
        }
    }

    fun updateSubscription(sub: StoreSubscription, newStatus: String, newFrequency: String = sub.frequency) {
        viewModelScope.launch {
            storeRepository.updateSubscriptionStatus(
                userId = currentUserId,
                subId = sub.id,
                newStatus = newStatus,
                newFreq = newFrequency,
                nextDateKey = sub.nextDeliveryDateKey,
                quantity = sub.quantity
            ).onSuccess { postMessage("Subscription updated ($newStatus)") }
                .onFailure { postMessage(it.message ?: "Could not update subscription") }
        }
    }

    // --- Vendor & Admin Portal Mutations ---

    fun registerAsVendor(name: String, description: String, specialty: String, deliveryEstimate: String) {
        viewModelScope.launch {
            storeRepository.registerVendor(name, description, specialty, deliveryEstimate)
                .onSuccess { postMessage("Vendor storefront registered!") }
                .onFailure { postMessage(it.message ?: "Failed to register vendor") }
        }
    }

    fun upsertStoreProduct(product: StoreProduct) {
        viewModelScope.launch {
            storeRepository.upsertProduct(product)
                .onSuccess { postMessage("Product saved to FitSphere Store") }
                .onFailure { postMessage(it.message ?: "Failed to save product") }
        }
    }

    fun upsertStoreMeal(meal: StoreMeal) {
        viewModelScope.launch {
            storeRepository.upsertMeal(meal)
                .onSuccess { postMessage("Meal saved to FitSphere Store") }
                .onFailure { postMessage(it.message ?: "Failed to save meal") }
        }
    }

    fun updateVendorOrderTracking(
        orderId: String,
        newStatus: String,
        carrierName: String,
        trackingCode: String,
        trackingNote: String,
        estimatedDelivery: String
    ) {
        viewModelScope.launch {
            storeRepository.vendorUpdateOrderTracking(
                orderId = orderId,
                newStatus = newStatus,
                carrierName = carrierName.ifBlank { null },
                trackingCode = trackingCode.ifBlank { null },
                trackingNote = trackingNote.ifBlank { null },
                estimatedDelivery = estimatedDelivery.ifBlank { null }
            ).onSuccess { postMessage("Order status updated to ${newStatus.replace('_', ' ')}") }
                .onFailure { postMessage(it.message ?: "Failed to update order") }
        }
    }

    // --- AI Personalized Recommendations & Shopping Assistant ---

    fun generatePersonalizedRecommendation(profile: UserProfile, todayMeals: List<MealLog>) {
        recJob?.cancel()
        val consumedProtein = todayMeals.sumOf { it.proteinG }.toInt()
        val gap = (profile.dailyProteinTargetG - consumedProtein).coerceAtLeast(0L)
        val userContext = "Goal: ${profile.fitnessGoal}, Diet: ${profile.dietPreference}, Cuisine: ${profile.cuisinePreference}, " +
            "Daily protein target: ${profile.dailyProteinTargetG}g, Consumed today: ${consumedProtein}g (Remaining gap: ${gap}g), " +
            "Past orders: ${myOrdersState.value.take(3).flatMap { o -> o.items.mapNotNull { it["title"] as? String } }.joinToString()}"
        val summary = buildCatalogPromptSummary()
        recJob = viewModelScope.launch {
            _aiRecBusy.value = true
            try {
                aiRepository.streamStoreRecommendation(userContext, summary).collect { chunk ->
                    _aiRecText.value = chunk
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiRecText.value = "Unable to load AI Store match: ${e.localizedMessage ?: "Please retry"}"
            } finally {
                _aiRecBusy.value = false
            }
        }
    }

    fun sendShoppingAssistantQuestion(question: String, profile: UserProfile, todayMeals: List<MealLog>) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        assistantJob?.cancel()
        val historySnapshot = _shoppingChatMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), fromUser = true, text = trimmed)
        val aiMsgId = UUID.randomUUID().toString()
        val placeholder = ChatMessage(id = aiMsgId, fromUser = false, text = "", streaming = true)
        _shoppingChatMessages.value = historySnapshot + userMsg + placeholder

        val consumedProtein = todayMeals.sumOf { it.proteinG }.toInt()
        val userContext = "Goal=${profile.fitnessGoal}, Diet=${profile.dietPreference}, Target=${profile.dailyProteinTargetG}g, Consumed=${consumedProtein}g"
        val summary = buildCatalogPromptSummary()

        assistantJob = viewModelScope.launch {
            _shoppingChatBusy.value = true
            try {
                aiRepository.streamShoppingAssistant(historySnapshot, trimmed, summary, userContext).collect { text ->
                    _shoppingChatMessages.update { list ->
                        list.map { if (it.id == aiMsgId) it.copy(text = text, streaming = true) else it }
                    }
                }
                _shoppingChatMessages.update { list ->
                    list.map { if (it.id == aiMsgId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _shoppingChatMessages.update { list ->
                    list.filterNot { it.id == aiMsgId && it.text.isBlank() }
                        .map { if (it.id == aiMsgId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                _shoppingChatMessages.update { list ->
                    list.map {
                        if (it.id == aiMsgId) it.copy(text = "Unable to reach shopping assistant right now: ${e.message}", streaming = false)
                        else it
                    }
                }
            } finally {
                _shoppingChatBusy.value = false
            }
        }
    }

    fun answerAllShoppingQuestions(questions: List<String>, profile: UserProfile, todayMeals: List<MealLog>) {
        if (questions.isEmpty()) return
        assistantJob?.cancel()
        val historySnapshot = _shoppingChatMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }
        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), fromUser = true, text = "Answer all store protein & budget questions")
        val aiMsgId = UUID.randomUUID().toString()
        _shoppingChatMessages.value = historySnapshot + userMsg + ChatMessage(id = aiMsgId, fromUser = false, text = "", streaming = true)

        val consumedProtein = todayMeals.sumOf { it.proteinG }.toInt()
        val userContext = "Goal=${profile.fitnessGoal}, Diet=${profile.dietPreference}, Target=${profile.dailyProteinTargetG}g, Consumed=${consumedProtein}g.\nCatalog:\n${buildCatalogPromptSummary()}"

        assistantJob = viewModelScope.launch {
            _shoppingChatBusy.value = true
            try {
                aiRepository.streamBatchQa(
                    questions = questions,
                    modeLabel = "FitSphere Smart Protein Shopping Assistant (prefer whole foods alongside supplements; compare ₹ price & g protein; no medical claims)",
                    userContext = userContext
                ).collect { text ->
                    _shoppingChatMessages.update { list ->
                        list.map { if (it.id == aiMsgId) it.copy(text = text, streaming = true) else it }
                    }
                }
                _shoppingChatMessages.update { list ->
                    list.map { if (it.id == aiMsgId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _shoppingChatMessages.update { list ->
                    list.filterNot { it.id == aiMsgId && it.text.isBlank() }
                        .map { if (it.id == aiMsgId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                _shoppingChatMessages.update { list ->
                    list.map {
                        if (it.id == aiMsgId) it.copy(text = "Unable to answer store questions right now: ${e.message}", streaming = false)
                        else it
                    }
                }
            } finally {
                _shoppingChatBusy.value = false
            }
        }
    }

    private fun buildCatalogPromptSummary(): String {
        val prods = productsState.value.joinToString("\n") { p ->
            "P: ${p.name} (${p.category}) ₹${p.priceInr}, ${p.proteinPerServingG.toInt()}gP/${p.servingSize}, veg=${p.vegetarian}, vegan=${p.vegan}, allergens=${p.allergens.ifEmpty { listOf("None") }}"
        }
        val meals = mealsState.value.joinToString("\n") { m ->
            "M: ${m.name} (${m.category}) ₹${m.priceInr}, ${m.proteinG.toInt()}gP, ${m.calories}kcal, veg=${m.vegetarian}, vegan=${m.vegan}"
        }
        return "$prods\n$meals"
    }

    private companion object {
        const val TAG = "FitSphereStoreVM"
    }
}
