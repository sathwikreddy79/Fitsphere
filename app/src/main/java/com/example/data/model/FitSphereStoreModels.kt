package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StoreVendor(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val name: String = "",
    val description: String = "",
    val specialty: String = "Supplements",
    val deliveryEstimate: String = "1-2 days",
    val verified: Boolean = false,
    val ratingAvg: Double = 4.6,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreProduct(
    @DocumentId val id: String = "",
    val vendorId: String = "",
    val vendorOwnerUid: String = "",
    val vendorName: String = "",
    val vendorVerified: Boolean = false,
    val name: String = "",
    val brand: String = "",
    val category: String = "whey_protein",
    val description: String = "",
    val priceInr: Long = 999L,
    val mrpInr: Long = 1199L,
    val servingSize: String = "30g scoop",
    val proteinPerServingG: Double = 24.0,
    val caloriesPerServing: Long = 120L,
    val ingredients: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val availableSizes: List<String> = listOf("1 kg"),
    val vegetarian: Boolean = true,
    val vegan: Boolean = false,
    val safetyNotice: String = "",
    val foodAlternativeTip: String = "",
    val imageKey: String = "whey",
    val stockCount: Long = 20L,
    val available: Boolean = true,
    val ratingAvg: Double = 4.7,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreMeal(
    @DocumentId val id: String = "",
    val vendorId: String = "",
    val vendorOwnerUid: String = "",
    val vendorName: String = "",
    val vendorVerified: Boolean = false,
    val name: String = "",
    val category: String = "post_workout",
    val description: String = "",
    val ingredients: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val proteinG: Double = 32.0,
    val calories: Long = 450L,
    val carbsG: Double = 45.0,
    val fatG: Double = 14.0,
    val priceInr: Long = 249L,
    val portionSize: String = "400g bowl",
    val prepDetails: String = "",
    val deliveryEstimate: String = "30-40 mins",
    val vegetarian: Boolean = false,
    val vegan: Boolean = false,
    val cuisine: String = "Indian",
    val imageKey: String = "meal_bowl",
    val stockCount: Long = 25L,
    val available: Boolean = true,
    val ratingAvg: Double = 4.7,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val targetId: String = "",
    val targetType: String = "product",
    val rating: Long = 5L,
    val comment: String = "",
    val verifiedBuyer: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemType: String = "product",
    val title: String = "",
    val variantLabel: String = "Standard",
    val vendorId: String = "",
    val vendorOwnerUid: String = "",
    val vendorName: String = "",
    val unitPriceInr: Long = 0L,
    val proteinG: Double = 0.0,
    val calories: Long = 0L,
    val quantity: Long = 1L,
    val imageKey: String = "whey",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeliveryAddress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "Home",
    val fullName: String = "",
    val phone: String = "",
    val streetLine: String = "",
    val city: String = "",
    val pincode: String = "",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreFavorite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemId: String = "",
    val itemType: String = "product",
    val title: String = "",
    val subtitle: String = "",
    val priceInr: Long = 0L,
    val proteinG: Double = 0.0,
    val imageKey: String = "whey",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreSubscription(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val itemId: String = "",
    val itemType: String = "bundle",
    val variantLabel: String = "Weekly Plan",
    val vendorId: String = "",
    val vendorName: String = "",
    val frequency: String = "weekly",
    val quantity: Long = 1L,
    val pricePerDeliveryInr: Long = 0L,
    val status: String = "active",
    val nextDeliveryDateKey: String = "",
    val confirmedConsent: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoreOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val vendorId: String = "",
    val vendorOwnerUid: String = "",
    val vendorName: String = "",
    val items: List<Map<String, Any>> = emptyList(),
    val subtotalInr: Long = 0L,
    val discountInr: Long = 0L,
    val deliveryFeeInr: Long = 0L,
    val totalInr: Long = 0L,
    val couponCode: String? = null,
    val addressSummary: String = "",
    val city: String = "",
    val pincode: String = "",
    val paymentMethod: String = "cod",
    val paymentStatus: String = "pending_cod",
    val paymentReference: String? = null,
    val status: String = "placed",
    val carrierName: String? = null,
    val trackingCode: String? = null,
    val trackingNote: String? = null,
    val estimatedDelivery: String? = null,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MealBundle(
    val id: String,
    val title: String,
    val tagline: String,
    val vendorId: String,
    val vendorName: String,
    val priceInr: Long,
    val originalPriceInr: Long,
    val servingsLabel: String,
    val dailyProteinEstG: Double,
    val dailyCaloriesEst: Int,
    val carbsEstG: Double,
    val fatEstG: Double,
    val includedItems: List<String>,
    val deliveryOptions: List<String>,
    val vegetarian: Boolean,
    val vegan: Boolean,
    val imageKey: String
)

enum class StoreSortOption(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    PROTEIN_HIGH_LOW("Protein: High to Low"),
    RATING_HIGH_LOW("Rating: Top Rated")
}
