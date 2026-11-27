package com.example.ui.screens.store

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.catalog.FitSphereStoreCatalog
import com.example.data.model.MealBundle
import com.example.data.model.MealLog
import com.example.data.model.StoreMeal
import com.example.data.model.StoreProduct
import com.example.data.model.StoreSortOption
import com.example.data.model.UserProfile
import com.example.ui.theme.AiEstimateBadge
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassCard
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.WellnessDisclaimerBanner
import com.example.ui.viewmodel.FitSphereStoreViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FitSphereStoreScreen(
    storeViewModel: FitSphereStoreViewModel,
    profile: UserProfile,
    todayMeals: List<MealLog>,
    onLogMealToNutrition: (StoreMeal) -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val vendors by storeViewModel.vendorsState.collectAsStateWithLifecycle()
    val products by storeViewModel.productsState.collectAsStateWithLifecycle()
    val meals by storeViewModel.mealsState.collectAsStateWithLifecycle()
    val cartItems by storeViewModel.cartItemsState.collectAsStateWithLifecycle()
    val cartPricing by storeViewModel.cartPricingState.collectAsStateWithLifecycle()
    val addresses by storeViewModel.addressesState.collectAsStateWithLifecycle()
    val favorites by storeViewModel.favoritesState.collectAsStateWithLifecycle()
    val subscriptions by storeViewModel.subscriptionsState.collectAsStateWithLifecycle()
    val myOrders by storeViewModel.myOrdersState.collectAsStateWithLifecycle()
    val vendorOrders by storeViewModel.vendorOrdersState.collectAsStateWithLifecycle()
    val allAdminOrders by storeViewModel.allAdminOrdersState.collectAsStateWithLifecycle()
    val reviews by storeViewModel.selectedReviewsState.collectAsStateWithLifecycle()
    val compareIds by storeViewModel.compareProductIds.collectAsStateWithLifecycle()
    val couponInput by storeViewModel.couponInput.collectAsStateWithLifecycle()
    val checkoutBusy by storeViewModel.checkoutInProgress.collectAsStateWithLifecycle()
    val aiRecText by storeViewModel.aiRecText.collectAsStateWithLifecycle()
    val aiRecBusy by storeViewModel.aiRecBusy.collectAsStateWithLifecycle()
    val shopChatMessages by storeViewModel.shoppingChatMessages.collectAsStateWithLifecycle()
    val shopChatBusy by storeViewModel.shoppingChatBusy.collectAsStateWithLifecycle()
    val feedback by storeViewModel.storeFeedback.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        feedback?.let {
            onShowToast(it)
            storeViewModel.clearStoreFeedback()
        }
    }

    val cartTotalQty = cartItems.sumOf { it.quantity }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf(
        "Supplements",
        "Healthy Meals",
        "Bundles",
        "Shop AI",
        "Cart ($cartTotalQty)",
        "Orders",
        "Saved & Subs",
        "Vendor Hub"
    )

    var selectedProduct by remember { mutableStateOf<StoreProduct?>(null) }
    var selectedMeal by remember { mutableStateOf<StoreMeal?>(null) }
    var selectedBundle by remember { mutableStateOf<MealBundle?>(null) }
    var showCompareDialog by remember { mutableStateOf(false) }
    var subscriptionSetupPayload by remember {
        mutableStateOf<SubscriptionDraft?>(null)
    }

    val todayProteinConsumed = todayMeals.sumOf { it.proteinG }.toInt()
    val proteinGap = (profile.dailyProteinTargetG - todayProteinConsumed).coerceAtLeast(0L)

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp
        ) {
            tabTitles.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("store_tab_$idx"),
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (selectedTab) {
            0 -> SupplementsCatalogTab(
                products = products,
                favoritesIds = favorites.filter { it.itemType == "product" }.map { it.itemId }.toSet(),
                compareIds = compareIds,
                proteinTarget = profile.dailyProteinTargetG,
                proteinConsumed = todayProteinConsumed,
                proteinGap = proteinGap,
                aiRecText = aiRecText,
                aiRecBusy = aiRecBusy,
                onGenerateAiRec = { storeViewModel.generatePersonalizedRecommendation(profile, todayMeals) },
                onSelectProduct = {
                    storeViewModel.loadReviews("product", it.id)
                    selectedProduct = it
                },
                onQuickAdd = { p -> storeViewModel.addProductToCart(p, p.availableSizes.firstOrNull() ?: "1 kg") },
                onToggleFav = storeViewModel::toggleFavoriteProduct,
                onToggleCompare = storeViewModel::toggleCompareProduct,
                onOpenCompare = { showCompareDialog = true },
                onClearCompare = storeViewModel::clearCompare
            )

            1 -> HealthyMealsTab(
                meals = meals,
                favoritesIds = favorites.filter { it.itemType == "meal" }.map { it.itemId }.toSet(),
                proteinTarget = profile.dailyProteinTargetG,
                proteinConsumed = todayProteinConsumed,
                proteinGap = proteinGap,
                onSelectMeal = {
                    storeViewModel.loadReviews("meal", it.id)
                    selectedMeal = it
                },
                onQuickAdd = storeViewModel::addMealToCart,
                onToggleFav = storeViewModel::toggleFavoriteMeal,
                onLogMealToNutrition = onLogMealToNutrition
            )

            2 -> MealBundlesTab(
                bundles = FitSphereStoreCatalog.mealBundles,
                onOpenBundle = { selectedBundle = it },
                onAddBundle = storeViewModel::addBundleToCart
            )

            3 -> SmartShoppingAssistantTab(
                messages = shopChatMessages,
                busy = shopChatBusy,
                onSend = { q -> storeViewModel.sendShoppingAssistantQuestion(q, profile, todayMeals) },
                onAnswerAll = { qs -> storeViewModel.answerAllShoppingQuestions(qs, profile, todayMeals) }
            )

            4 -> StoreCartTab(
                cartItems = cartItems,
                pricing = cartPricing,
                addresses = addresses,
                couponCodeInput = couponInput,
                isRazorpayConfigured = storeViewModel.isRazorpayConfigured,
                checkoutBusy = checkoutBusy,
                onUpdateQty = storeViewModel::updateCartItemQuantity,
                onApplyCoupon = storeViewModel::applyCouponCode,
                onSaveAddress = storeViewModel::saveDeliveryAddress,
                onDeleteAddress = storeViewModel::deleteAddress,
                onCheckoutCod = { addr ->
                    storeViewModel.placeCodOrder(addr)
                    selectedTab = 5
                },
                onCheckoutRazorpay = { addr ->
                    if (activity != null) {
                        storeViewModel.initiateRazorpayCheckout(activity, addr)
                    } else {
                        onShowToast("Unable to launch payment screen from this context.")
                    }
                },
                onBrowseShop = { selectedTab = 0 }
            )

            5 -> StoreOrdersTab(
                orders = myOrders,
                onCancelOrder = storeViewModel::cancelOrder,
                onRequestReturn = storeViewModel::requestReturnOrder,
                onReorder = { ord ->
                    storeViewModel.reorderFromOrder(ord)
                    selectedTab = 4
                }
            )

            6 -> StoreSavedAndSubsTab(
                favorites = favorites,
                subscriptions = subscriptions,
                onRemoveFavorite = { fav ->
                    products.firstOrNull { it.id == fav.itemId }?.let { storeViewModel.toggleFavoriteProduct(it) }
                    meals.firstOrNull { it.id == fav.itemId }?.let { storeViewModel.toggleFavoriteMeal(it) }
                },
                onQuickAddFavoriteToCart = { fav ->
                    if (fav.itemType == "meal") {
                        meals.firstOrNull { it.id == fav.itemId }?.let { storeViewModel.addMealToCart(it) }
                    } else {
                        products.firstOrNull { it.id == fav.itemId }?.let { storeViewModel.addProductToCart(it, it.availableSizes.firstOrNull() ?: "Standard") }
                    }
                    selectedTab = 4
                },
                onUpdateSubscription = storeViewModel::updateSubscription
            )

            7 -> StoreVendorHubTab(
                currentUserId = storeViewModel.currentUserId,
                isAdmin = storeViewModel.isAdmin,
                vendors = vendors,
                products = products,
                meals = meals,
                vendorOrders = vendorOrders,
                allAdminOrders = allAdminOrders,
                onRegisterVendor = storeViewModel::registerAsVendor,
                onUpsertProduct = storeViewModel::upsertStoreProduct,
                onUpsertMeal = storeViewModel::upsertStoreMeal,
                onUpdateOrderTracking = storeViewModel::updateVendorOrderTracking
            )
        }
    }

    selectedProduct?.let { prod ->
        ProductDetailDialog(
            product = prod,
            isFavorite = favorites.any { it.itemType == "product" && it.itemId == prod.id },
            reviews = reviews,
            onToggleFavorite = { storeViewModel.toggleFavoriteProduct(prod) },
            onAddToCart = { size -> storeViewModel.addProductToCart(prod, size) },
            onSubscribe = { size ->
                subscriptionSetupPayload = SubscriptionDraft(
                    title = "${prod.name} ($size)",
                    itemId = prod.id,
                    itemType = "product",
                    variantLabel = size,
                    vendorId = prod.vendorId,
                    vendorName = prod.vendorName,
                    priceInr = prod.priceInr
                )
            },
            onSubmitReview = { rating, comment ->
                storeViewModel.addProductOrMealReview("product", prod.id, profile.displayName, rating, comment)
            },
            onDismiss = { selectedProduct = null }
        )
    }

    selectedMeal?.let { meal ->
        MealDetailDialog(
            meal = meal,
            isFavorite = favorites.any { it.itemType == "meal" && it.itemId == meal.id },
            reviews = reviews,
            onToggleFavorite = { storeViewModel.toggleFavoriteMeal(meal) },
            onAddToCart = { storeViewModel.addMealToCart(meal) },
            onLogToNutrition = { onLogMealToNutrition(meal) },
            onSubscribe = {
                subscriptionSetupPayload = SubscriptionDraft(
                    title = meal.name,
                    itemId = meal.id,
                    itemType = "meal",
                    variantLabel = meal.portionSize,
                    vendorId = meal.vendorId,
                    vendorName = meal.vendorName,
                    priceInr = meal.priceInr
                )
            },
            onSubmitReview = { rating, comment ->
                storeViewModel.addProductOrMealReview("meal", meal.id, profile.displayName, rating, comment)
            },
            onDismiss = { selectedMeal = null }
        )
    }

    selectedBundle?.let { bundle ->
        BundleDetailDialog(
            bundle = bundle,
            onAddToCart = { storeViewModel.addBundleToCart(bundle) },
            onSubscribe = {
                subscriptionSetupPayload = SubscriptionDraft(
                    title = bundle.title,
                    itemId = bundle.id,
                    itemType = "bundle",
                    variantLabel = bundle.servingsLabel.take(55),
                    vendorId = bundle.vendorId,
                    vendorName = bundle.vendorName,
                    priceInr = bundle.priceInr
                )
            },
            onDismiss = { selectedBundle = null }
        )
    }

    if (showCompareDialog && compareIds.size == 2) {
        val p1 = products.firstOrNull { it.id == compareIds[0] }
        val p2 = products.firstOrNull { it.id == compareIds[1] }
        if (p1 != null && p2 != null) {
            ProductCompareDialog(
                first = p1,
                second = p2,
                onAddFirst = { storeViewModel.addProductToCart(p1, p1.availableSizes.firstOrNull() ?: "Standard") },
                onAddSecond = { storeViewModel.addProductToCart(p2, p2.availableSizes.firstOrNull() ?: "Standard") },
                onDismiss = { showCompareDialog = false }
            )
        }
    }

    subscriptionSetupPayload?.let { draft ->
        SubscriptionSetupDialog(
            title = draft.title,
            priceInr = draft.priceInr,
            onConfirm = { freq, consent ->
                storeViewModel.createRepeatOrderSubscription(
                    title = draft.title,
                    itemId = draft.itemId,
                    itemType = draft.itemType,
                    variantLabel = draft.variantLabel,
                    vendorId = draft.vendorId,
                    vendorName = draft.vendorName,
                    frequency = freq,
                    pricePerDeliveryInr = draft.priceInr,
                    confirmedConsent = consent
                )
            },
            onDismiss = { subscriptionSetupPayload = null }
        )
    }
}

private data class SubscriptionDraft(
    val title: String,
    val itemId: String,
    val itemType: String,
    val variantLabel: String,
    val vendorId: String,
    val vendorName: String,
    val priceInr: Long
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupplementsCatalogTab(
    products: List<StoreProduct>,
    favoritesIds: Set<String>,
    compareIds: List<String>,
    proteinTarget: Long,
    proteinConsumed: Int,
    proteinGap: Long,
    aiRecText: String?,
    aiRecBusy: Boolean,
    onGenerateAiRec: () -> Unit,
    onSelectProduct: (StoreProduct) -> Unit,
    onQuickAdd: (StoreProduct) -> Unit,
    onToggleFav: (StoreProduct) -> Unit,
    onToggleCompare: (String) -> Unit,
    onOpenCompare: () -> Unit,
    onClearCompare: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("all") }
    var vegOnly by remember { mutableStateOf(false) }
    var veganOnly by remember { mutableStateOf(false) }
    var inStockOnly by remember { mutableStateOf(false) }
    var excludedAllergen by remember { mutableStateOf<String?>(null) }
    var sortOption by remember { mutableStateOf(StoreSortOption.RECOMMENDED) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val filtered = remember(products, search, selectedCat, vegOnly, veganOnly, inStockOnly, excludedAllergen, sortOption) {
        val base = products.filter { p ->
            (selectedCat == "all" || p.category == selectedCat) &&
                (!vegOnly || p.vegetarian) &&
                (!veganOnly || p.vegan) &&
                (!inStockOnly || (p.available && p.stockCount > 0L)) &&
                (excludedAllergen == null || p.allergens.none { it.equals(excludedAllergen, ignoreCase = true) }) &&
                (search.isBlank() || p.name.contains(search, ignoreCase = true) || p.brand.contains(search, ignoreCase = true) || p.description.contains(search, ignoreCase = true))
        }
        when (sortOption) {
            StoreSortOption.PRICE_LOW_HIGH -> base.sortedBy { it.priceInr }
            StoreSortOption.PRICE_HIGH_LOW -> base.sortedByDescending { it.priceInr }
            StoreSortOption.PROTEIN_HIGH_LOW -> base.sortedByDescending { it.proteinPerServingG }
            StoreSortOption.RATING_HIGH_LOW -> base.sortedByDescending { it.ratingAvg }
            StoreSortOption.RECOMMENDED -> base
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Personalized Protein Gap Recommendation Card
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Protein Target: ${proteinConsumed}g / ${proteinTarget}g", style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                        Text(
                            if (proteinGap > 0L) "You need ~${proteinGap}g more today. Prefer whole foods first; supplements are optional."
                            else "Daily protein target reached! Browse recovery & snack staples.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = onGenerateAiRec, enabled = !aiRecBusy) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (aiRecBusy) "..." else "AI Pick")
                    }
                }
                aiRecText?.let { rec ->
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            AiEstimateBadge("AI Store Match")
                            Spacer(Modifier.height(4.dp))
                            Text(rec, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // Compare Banner
        if (compareIds.isNotEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = CyberCyan.copy(alpha = 0.14f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (compareIds.size == 1) "1 product selected — pick 1 more to compare"
                            else "2 products ready for side-by-side comparison",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            TextButton(onClick = onClearCompare) { Text("Clear") }
                            if (compareIds.size == 2) {
                                Button(onClick = onOpenCompare) {
                                    Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Compare")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search + Sort + Category Filters
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = { Text("Search whey, creatine, soy, bars...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Box {
                    OutlinedButton(onClick = { sortMenuExpanded = true }) {
                        Icon(Icons.Rounded.Sort, contentDescription = "Sort products")
                    }
                    DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                        StoreSortOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = {
                                    sortOption = opt
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(FitSphereStoreCatalog.productCategories, key = { it.first }) { (id, lbl) ->
                    FilterChip(selected = selectedCat == id, onClick = { selectedCat = id }, label = { Text(lbl) })
                }
            }
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item { FilterChip(selected = vegOnly, onClick = { vegOnly = !vegOnly }, label = { Text("Veg") }) }
                item { FilterChip(selected = veganOnly, onClick = { veganOnly = !veganOnly }, label = { Text("Vegan") }) }
                item { FilterChip(selected = inStockOnly, onClick = { inStockOnly = !inStockOnly }, label = { Text("In Stock") }) }
                items(listOf("Dairy", "Soy", "Tree Nuts")) { allergen ->
                    FilterChip(
                        selected = excludedAllergen == allergen,
                        onClick = { excludedAllergen = if (excludedAllergen == allergen) null else allergen },
                        label = { Text("No $allergen") }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { prod ->
            val isFav = prod.id in favoritesIds
            val isCompared = prod.id in compareIds
            GlassCard(onClick = { onSelectProduct(prod) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = FitSphereStoreCatalog.resolveDrawable(prod.imageKey)),
                        contentDescription = prod.name,
                        modifier = Modifier.size(82.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(prod.brand, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                            if (prod.vendorVerified) {
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Rounded.Verified, contentDescription = "Verified vendor", tint = CyberCyan, modifier = Modifier.size(14.dp))
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { onToggleFav(prod) }, modifier = Modifier.size(28.dp)) {
                                Icon(
                                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(prod.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${prod.proteinPerServingG.toInt()}g protein / ${prod.servingSize}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("₹${prod.priceInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (prod.mrpInr > prod.priceInr) {
                                Text("₹${prod.mrpInr}", style = MaterialTheme.typography.bodySmall, textDecoration = TextDecoration.LineThrough, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberEnergy, modifier = Modifier.size(14.dp))
                            Text("${prod.ratingAvg}", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onToggleCompare(prod.id) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isCompared) "Compared" else "Compare")
                    }
                    Button(
                        onClick = { onQuickAdd(prod) },
                        enabled = prod.available && prod.stockCount > 0,
                        modifier = Modifier.weight(1f).testTag("add_prod_${prod.id}")
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (prod.stockCount > 0 && prod.available) "Add" else "Sold Out")
                    }
                }
            }
        }

        item {
            WellnessDisclaimerBanner(
                text = "Supplement Disclaimer: Protein powders & creatine support training alongside balanced whole foods; they are not medical treatments."
            )
        }
    }
}

@Composable
private fun HealthyMealsTab(
    meals: List<StoreMeal>,
    favoritesIds: Set<String>,
    proteinTarget: Long,
    proteinConsumed: Int,
    proteinGap: Long,
    onSelectMeal: (StoreMeal) -> Unit,
    onQuickAdd: (StoreMeal) -> Unit,
    onToggleFav: (StoreMeal) -> Unit,
    onLogMealToNutrition: (StoreMeal) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("all") }
    var vegOnly by remember { mutableStateOf(false) }
    var under200 by remember { mutableStateOf(false) }

    val filtered = remember(meals, search, selectedCat, vegOnly, under200) {
        meals.filter { m ->
            val catMatch = when (selectedCat) {
                "all" -> true
                "vegetarian" -> m.vegetarian
                "vegan" -> m.vegan
                else -> m.category == selectedCat
            }
            catMatch &&
                (!vegOnly || m.vegetarian) &&
                (!under200 || m.priceInr <= 200L) &&
                (search.isBlank() || m.name.contains(search, ignoreCase = true) || m.ingredients.any { it.contains(search, ignoreCase = true) })
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(accentBorder = true) {
                Text("Fresh Macro-Measured Meal Delivery", style = MaterialTheme.typography.titleMedium, color = CyberCyan)
                Text(
                    if (proteinGap > 0L) "Need ~${proteinGap}g more protein today (at $proteinConsumed/${proteinTarget}g). Order ready bowls or log directly to your Nutrition Tracker."
                    else "Daily protein hit! Save favorites or schedule weekly meal packs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                label = { Text("Search chicken, paneer, fish, eggs, vegan...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(FitSphereStoreCatalog.mealCategories, key = { it.first }) { (id, lbl) ->
                    FilterChip(selected = selectedCat == id, onClick = { selectedCat = id }, label = { Text(lbl) })
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = vegOnly, onClick = { vegOnly = !vegOnly }, label = { Text("Veg Only") })
                FilterChip(selected = under200, onClick = { under200 = !under200 }, label = { Text("Under ₹200") })
            }
        }

        items(filtered, key = { it.id }) { meal ->
            val isFav = meal.id in favoritesIds
            GlassCard(onClick = { onSelectMeal(meal) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = FitSphereStoreCatalog.resolveDrawable(meal.imageKey)),
                        contentDescription = meal.name,
                        modifier = Modifier.size(82.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(meal.deliveryEstimate, style = MaterialTheme.typography.labelSmall, color = AmberEnergy)
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { onToggleFav(meal) }, modifier = Modifier.size(28.dp)) {
                                Icon(
                                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favorite meal",
                                    tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(meal.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                        Text("${meal.proteinG.toInt()}g Protein • ${meal.calories} kcal • ${meal.portionSize}", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                        Text("₹${meal.priceInr} • ${if (meal.vegan) "Vegan" else if (meal.vegetarian) "Veg" else "High-Protein"}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onLogMealToNutrition(meal) }, modifier = Modifier.weight(1f)) {
                        Text("Log Macros")
                    }
                    Button(
                        onClick = { onQuickAdd(meal) },
                        enabled = meal.available && meal.stockCount > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Order ₹${meal.priceInr}")
                    }
                }
            }
        }
    }
}

@Composable
private fun MealBundlesTab(
    bundles: List<MealBundle>,
    onOpenBundle: (MealBundle) -> Unit,
    onAddBundle: (MealBundle) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Smart Weekly Meal Bundles",
                subtitle = "Curated combos with bundle savings & macro balance"
            )
        }
        items(bundles, key = { it.id }) { b ->
            GlassCard(onClick = { onOpenBundle(b) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = FitSphereStoreCatalog.resolveDrawable(b.imageKey)),
                        contentDescription = b.title,
                        modifier = Modifier.size(78.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(b.title, style = MaterialTheme.typography.titleMedium)
                        Text(b.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("₹${b.priceInr}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CyberCyan)
                            Text("₹${b.originalPriceInr}", style = MaterialTheme.typography.bodySmall, textDecoration = TextDecoration.LineThrough, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("~${b.dailyProteinEstG.toInt()}g daily protein est. • ${b.servingsLabel}", style = MaterialTheme.typography.labelSmall, color = AmberEnergy)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onOpenBundle(b) }, modifier = Modifier.weight(1f)) { Text("Details") }
                    Button(onClick = { onAddBundle(b) }, modifier = Modifier.weight(1f)) { Text("Add Bundle") }
                }
            }
        }
    }
}

@Composable
private fun SmartShoppingAssistantTab(
    messages: List<com.example.data.model.ChatMessage>,
    busy: Boolean,
    onSend: (String) -> Unit,
    onAnswerAll: (List<String>) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val prompts = listOf(
        "Which protein powder suits my budget?",
        "Which protein products are vegetarian?",
        "Suggest protein meals under ₹200",
        "Compare Whey Concentrate vs Soy Isolate",
        "Recommend food-based alternatives to supplements",
        "Suggest a weekly protein food budget"
    )
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = { onAnswerAll(prompts) },
                modifier = Modifier.testTag("store_answer_all_btn")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Answer All ${prompts.size} Store Qs")
            }
            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Live", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(prompts) { p ->
                FilterChip(selected = false, onClick = { onSend(p) }, label = { Text(p) })
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (msg.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            if (msg.fromUser) "You" else "Smart Shopping AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(msg.text.ifBlank { if (msg.streaming) "Comparing catalog & macros..." else "" }, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Ask about protein, ₹/g value, allergies, meals...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (input.isNotBlank()) {
                        onSend(input)
                        input = ""
                    }
                }),
                modifier = Modifier.weight(1f).testTag("store_ai_input")
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    onSend(input)
                    input = ""
                },
                enabled = input.isNotBlank()
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send shopping question")
            }
        }
    }
}
