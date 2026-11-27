package com.example.ui.screens.store

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FitSphereStoreCatalog
import com.example.data.model.StoreFavorite
import com.example.data.model.StoreMeal
import com.example.data.model.StoreOrder
import com.example.data.model.StoreProduct
import com.example.data.model.StoreSubscription
import com.example.data.model.StoreVendor
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassCard
import com.example.ui.theme.SectionHeader

private val OrderStages = listOf(
    "placed" to "Placed",
    "confirmed" to "Confirmed",
    "preparing" to "Preparing",
    "dispatched" to "Dispatched",
    "out_for_delivery" to "Out for Delivery",
    "delivered" to "Delivered"
)

@Composable
fun StoreOrdersTab(
    orders: List<StoreOrder>,
    onCancelOrder: (String) -> Unit,
    onRequestReturn: (String) -> Unit,
    onReorder: (StoreOrder) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Order History & Tracking",
                subtitle = "${orders.size} order(s) synced in real time"
            )
        }
        if (orders.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "You haven't placed any orders yet. Explore supplements, meals, or weekly packs to get started.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val stageIdx = OrderStages.indexOfFirst { it.first == order.status }
                val terminalCancelled = order.status == "cancelled" || order.status == "returned"
                GlassCard(accentBorder = order.status == "out_for_delivery" || order.status == "dispatched") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(order.vendorName, style = MaterialTheme.typography.titleMedium)
                            Text("Order #${order.id.take(8).uppercase()} • ${order.dateKey}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (terminalCancelled) CoralAlert.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = order.status.replace('_', ' ').uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (terminalCancelled) CoralAlert else CyberCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    order.items.forEach { itemMap ->
                        val title = itemMap["title"] as? String ?: "Item"
                        val qty = (itemMap["quantity"] as? Number)?.toLong() ?: 1L
                        val price = (itemMap["unitPriceInr"] as? Number)?.toLong() ?: 0L
                        Text("• ${qty}x $title (₹$price)", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payment: ${order.paymentMethod.uppercase()} (${order.paymentStatus.replace('_', ' ')})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Total: ₹${order.totalInr}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }

                    // 6-Stage Tracking Stepper (or Cancelled/Returned Banner)
                    Spacer(Modifier.height(10.dp))
                    if (!terminalCancelled) {
                        val progress = ((stageIdx.coerceAtLeast(0) + 1).toFloat() / OrderStages.size.toFloat())
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OrderStages.forEachIndexed { idx, (_, label) ->
                                val reached = idx <= stageIdx
                                Text(
                                    text = label.substringBefore(' '),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reached) CyberCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Show genuine seller-supplied carrier/tracking metadata only when provided
                    if (!order.carrierName.isNullOrBlank() || !order.trackingCode.isNullOrBlank() || !order.estimatedDelivery.isNullOrBlank() || !order.trackingNote.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (!order.carrierName.isNullOrBlank() || !order.trackingCode.isNullOrBlank()) {
                                    Text(
                                        "Carrier: ${order.carrierName.orEmpty()} ${if (!order.trackingCode.isNullOrBlank()) "• Track #${order.trackingCode}" else ""}".trim(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberCyan
                                    )
                                }
                                if (!order.estimatedDelivery.isNullOrBlank()) {
                                    Text("Seller Est. Delivery: ${order.estimatedDelivery}", style = MaterialTheme.typography.labelSmall)
                                }
                                if (!order.trackingNote.isNullOrBlank()) {
                                    Text(order.trackingNote, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onReorder(order) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reorder")
                        }
                        if (order.status in listOf("placed", "confirmed")) {
                            OutlinedButton(onClick = { onCancelOrder(order.id) }, modifier = Modifier.weight(1f)) {
                                Text("Cancel", color = CoralAlert)
                            }
                        } else if (order.status == "delivered") {
                            OutlinedButton(onClick = { onRequestReturn(order.id) }, modifier = Modifier.weight(1f)) {
                                Text("Return", color = AmberEnergy)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoreSavedAndSubsTab(
    favorites: List<StoreFavorite>,
    subscriptions: List<StoreSubscription>,
    onRemoveFavorite: (StoreFavorite) -> Unit,
    onQuickAddFavoriteToCart: (StoreFavorite) -> Unit,
    onUpdateSubscription: (StoreSubscription, String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Repeat Order Subscriptions",
                subtitle = "Scheduled wellness refills — pause or cancel anytime"
            )
        }
        if (subscriptions.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "No active repeat orders yet. Open any product, meal, or bundle and tap Subscribe to set a weekly, bi-weekly, or monthly schedule.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(subscriptions, key = { it.id }) { sub ->
                GlassCard(accentBorder = sub.status == "active") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub.title, style = MaterialTheme.typography.titleMedium)
                            Text("${sub.frequency.uppercase()} • ₹${sub.pricePerDeliveryInr}/delivery • Next: ${sub.nextDeliveryDateKey}", style = MaterialTheme.typography.bodySmall, color = CyberCyan)
                        }
                        Text(
                            sub.status.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sub.status == "active") CyberCyan else AmberEnergy
                        )
                    }
                    if (sub.status != "cancelled") {
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val next = if (sub.status == "active") "paused" else "active"
                                    onUpdateSubscription(sub, next, sub.frequency)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (sub.status == "active") "Pause" else "Resume")
                            }
                            OutlinedButton(
                                onClick = {
                                    val nextFreq = when (sub.frequency) {
                                        "weekly" -> "biweekly"
                                        "biweekly" -> "monthly"
                                        else -> "weekly"
                                    }
                                    onUpdateSubscription(sub, sub.status, nextFreq)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cycle")
                            }
                            OutlinedButton(
                                onClick = { onUpdateSubscription(sub, "cancelled", sub.frequency) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = CoralAlert)
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Saved Favorites (${favorites.size})")
        }
        if (favorites.isEmpty()) {
            item {
                GlassCard {
                    Text("Tap the heart icon on any supplement or meal to save favorites here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(favorites, key = { it.id }) { fav ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fav.title, style = MaterialTheme.typography.titleSmall)
                            Text("${fav.subtitle} • ₹${fav.priceInr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(onClick = { onQuickAddFavoriteToCart(fav) }) { Text("Add") }
                        IconButton(onClick = { onRemoveFavorite(fav) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove favorite")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoreVendorHubTab(
    currentUserId: String,
    isAdmin: Boolean,
    vendors: List<StoreVendor>,
    products: List<StoreProduct>,
    meals: List<StoreMeal>,
    vendorOrders: List<StoreOrder>,
    allAdminOrders: List<StoreOrder>,
    onRegisterVendor: (String, String, String, String) -> Unit,
    onUpsertProduct: (StoreProduct) -> Unit,
    onUpsertMeal: (StoreMeal) -> Unit,
    onUpdateOrderTracking: (String, String, String, String, String, String) -> Unit
) {
    val myVendor = vendors.firstOrNull { it.ownerUid == currentUserId }
    val managedOrders = if (isAdmin) allAdminOrders else vendorOrders
    var showVendorRegDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<StoreProduct?>(null) }
    var editingMeal by remember { mutableStateOf<StoreMeal?>(null) }
    var editingOrder by remember { mutableStateOf<StoreOrder?>(null) }

    val canAddCatalog = isAdmin || myVendor != null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CyberCyan)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isAdmin) "FitSphere Admin & Store Portal" else "Vendor Management Portal",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (myVendor != null) "Active Vendor: ${myVendor.name} (${if (myVendor.verified || isAdmin) "Verified" else "Standard"})"
                    else if (isAdmin) "Signed in as verified store admin. Manage catalog, inventory, pricing & order tracking."
                    else "Register your healthy kitchen or supplement vendor storefront to list products and fulfill orders.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                if (myVendor == null) {
                    Button(onClick = { showVendorRegDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Register Vendor Storefront")
                    }
                }
                if (canAddCatalog) {
                    val activeVendorId = myVendor?.id ?: "v_puremacro"
                    val activeVendorName = myVendor?.name ?: "PureMacro Labs"
                    val activeVerified = (myVendor?.verified == true) || isAdmin
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                editingProduct = StoreProduct(
                                    vendorId = activeVendorId,
                                    vendorOwnerUid = currentUserId,
                                    vendorName = activeVendorName,
                                    vendorVerified = activeVerified
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Product")
                        }
                        OutlinedButton(
                            onClick = {
                                editingMeal = StoreMeal(
                                    vendorId = activeVendorId,
                                    vendorOwnerUid = currentUserId,
                                    vendorName = activeVendorName,
                                    vendorVerified = activeVerified
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Meal")
                        }
                    }
                }
            }
        }

        // Order Fulfillment Queue
        item {
            SectionHeader(
                title = "Fulfillment & Dispatch (${managedOrders.size})",
                subtitle = "Update customer tracking stages & courier details"
            )
        }
        if (managedOrders.isEmpty()) {
            item {
                GlassCard {
                    Text("No orders assigned to your storefront yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(managedOrders, key = { "vend_ord_${it.id}" }) { ord ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${ord.id.take(8).uppercase()} • ${ord.customerName}", style = MaterialTheme.typography.titleSmall)
                            Text("₹${ord.totalInr} • ${ord.city} (${ord.pincode}) • ${ord.status.uppercase()}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        }
                        if (ord.status !in listOf("cancelled", "returned")) {
                            OutlinedButton(onClick = { editingOrder = ord }) {
                                Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Track")
                            }
                        }
                    }
                }
            }
        }

        // Inventory Management
        val editableProducts = products.filter { isAdmin || it.vendorOwnerUid == currentUserId }
        if (editableProducts.isNotEmpty()) {
            item { SectionHeader(title = "Manage Products (${editableProducts.size})") }
            items(editableProducts, key = { "v_p_${it.id}" }) { prod ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall)
                            Text("₹${prod.priceInr} • Stock: ${prod.stockCount} • ${if (prod.available) "Listed" else "Paused"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { editingProduct = prod }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit product")
                        }
                    }
                }
            }
        }

        val editableMeals = meals.filter { isAdmin || it.vendorOwnerUid == currentUserId }
        if (editableMeals.isNotEmpty()) {
            item { SectionHeader(title = "Manage Meals (${editableMeals.size})") }
            items(editableMeals, key = { "v_m_${it.id}" }) { meal ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(meal.name, style = MaterialTheme.typography.titleSmall)
                            Text("₹${meal.priceInr} • Stock: ${meal.stockCount} • ${if (meal.available) "Available" else "Paused"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { editingMeal = meal }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit meal")
                        }
                    }
                }
            }
        }
    }

    if (showVendorRegDialog) {
        var vName by remember { mutableStateOf("") }
        var vDesc by remember { mutableStateOf("") }
        var vSpec by remember { mutableStateOf("Fresh Protein Meals") }
        var vEst by remember { mutableStateOf("35-45 mins") }
        AlertDialog(
            onDismissRequest = { showVendorRegDialog = false },
            title = { Text("Register Vendor Storefront") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = vName, onValueChange = { vName = it }, label = { Text("Vendor Name") }, singleLine = true)
                    OutlinedTextField(value = vDesc, onValueChange = { vDesc = it }, label = { Text("Short Description") })
                    OutlinedTextField(value = vSpec, onValueChange = { vSpec = it }, label = { Text("Specialty") }, singleLine = true)
                    OutlinedTextField(value = vEst, onValueChange = { vEst = it }, label = { Text("Delivery Estimate") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRegisterVendor(vName, vDesc, vSpec, vEst)
                        showVendorRegDialog = false
                    },
                    enabled = vName.isNotBlank() && vDesc.isNotBlank()
                ) { Text("Create Vendor") }
            },
            dismissButton = { TextButton(onClick = { showVendorRegDialog = false }) { Text("Cancel") } }
        )
    }

    editingProduct?.let { prod ->
        ProductEditorDialog(
            initial = prod,
            onSave = { updated ->
                onUpsertProduct(updated)
                editingProduct = null
            },
            onDismiss = { editingProduct = null }
        )
    }

    editingMeal?.let { meal ->
        MealEditorDialog(
            initial = meal,
            onSave = { updated ->
                onUpsertMeal(updated)
                editingMeal = null
            },
            onDismiss = { editingMeal = null }
        )
    }

    editingOrder?.let { ord ->
        OrderTrackingUpdateDialog(
            order = ord,
            onUpdate = { st, carrier, code, note, est ->
                onUpdateOrderTracking(ord.id, st, carrier, code, note, est)
                editingOrder = null
            },
            onDismiss = { editingOrder = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
    initial: StoreProduct,
    onSave: (StoreProduct) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var brand by remember { mutableStateOf(initial.brand.ifBlank { "FitSphere" }) }
    var category by remember { mutableStateOf(initial.category) }
    var desc by remember { mutableStateOf(initial.description.ifBlank { "Clean fitness nutrition product." }) }
    var price by remember { mutableStateOf(initial.priceInr.toString()) }
    var stock by remember { mutableStateOf(initial.stockCount.toString()) }
    var protein by remember { mutableStateOf(initial.proteinPerServingG.toString()) }
    var available by remember { mutableStateOf(initial.available) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Product" else "Edit Product") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, singleLine = true)
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, singleLine = true)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FitSphereStoreCatalog.productCategories.filter { it.first != "all" }.take(6).forEach { (id, lbl) ->
                        FilterChip(selected = category == id, onClick = { category = id }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Protein / serving (g)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = available, onCheckedChange = { available = it })
                    Text("Available for purchase")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = price.toLongOrNull()?.coerceAtLeast(1L) ?: initial.priceInr
                    onSave(
                        initial.copy(
                            name = name.ifBlank { "Protein Product" },
                            brand = brand,
                            category = category,
                            description = desc,
                            priceInr = p,
                            mrpInr = initial.mrpInr.coerceAtLeast(p),
                            stockCount = stock.toLongOrNull()?.coerceAtLeast(0L) ?: initial.stockCount,
                            proteinPerServingG = protein.toDoubleOrNull()?.coerceAtLeast(0.0) ?: initial.proteinPerServingG,
                            available = available
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MealEditorDialog(
    initial: StoreMeal,
    onSave: (StoreMeal) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var category by remember { mutableStateOf(initial.category) }
    var desc by remember { mutableStateOf(initial.description.ifBlank { "Fresh macro-balanced kitchen meal." }) }
    var price by remember { mutableStateOf(initial.priceInr.toString()) }
    var protein by remember { mutableStateOf(initial.proteinG.toString()) }
    var calories by remember { mutableStateOf(initial.calories.toString()) }
    var stock by remember { mutableStateOf(initial.stockCount.toString()) }
    var available by remember { mutableStateOf(initial.available) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Add Healthy Meal" else "Edit Meal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Meal Name") }, singleLine = true)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FitSphereStoreCatalog.mealCategories.filter { it.first != "all" }.take(6).forEach { (id, lbl) ->
                        FilterChip(selected = category == id, onClick = { category = id }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Protein (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = calories, onValueChange = { calories = it }, label = { Text("Calories") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = available, onCheckedChange = { available = it })
                    Text("Available for order")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.ifBlank { "Healthy Protein Bowl" },
                            category = category,
                            description = desc,
                            priceInr = price.toLongOrNull()?.coerceAtLeast(1L) ?: initial.priceInr,
                            proteinG = protein.toDoubleOrNull()?.coerceAtLeast(0.0) ?: initial.proteinG,
                            calories = calories.toLongOrNull()?.coerceAtLeast(0L) ?: initial.calories,
                            stockCount = stock.toLongOrNull()?.coerceAtLeast(0L) ?: initial.stockCount,
                            available = available,
                            prepDetails = initial.prepDetails.ifBlank { "Freshly cooked with clean oils." }
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderTrackingUpdateDialog(
    order: StoreOrder,
    onUpdate: (String, String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var status by remember { mutableStateOf(order.status) }
    var carrier by remember { mutableStateOf(order.carrierName.orEmpty()) }
    var trackingCode by remember { mutableStateOf(order.trackingCode.orEmpty()) }
    var note by remember { mutableStateOf(order.trackingNote.orEmpty()) }
    var estimate by remember { mutableStateOf(order.estimatedDelivery.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Order #${order.id.take(8).uppercase()}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select Order Status:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OrderStages.forEach { (id, lbl) ->
                        FilterChip(selected = status == id, onClick = { status = id }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = carrier, onValueChange = { carrier = it }, label = { Text("Courier / Delivery Partner") }, singleLine = true)
                OutlinedTextField(value = trackingCode, onValueChange = { trackingCode = it }, label = { Text("Tracking Code (if dispatched)") }, singleLine = true)
                OutlinedTextField(value = estimate, onValueChange = { estimate = it }, label = { Text("Delivery ETA (e.g., Today 7 PM)") }, singleLine = true)
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Status Update Note") })
            }
        },
        confirmButton = {
            Button(onClick = { onUpdate(status, carrier, trackingCode, note, estimate) }) { Text("Publish Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
