package com.example.ui.screens.store

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FitSphereStoreCatalog
import com.example.data.model.CartItem
import com.example.data.model.DeliveryAddress
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.GlassCard
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.WellnessDisclaimerBanner
import com.example.ui.viewmodel.CartPricingSummary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreCartTab(
    cartItems: List<CartItem>,
    pricing: CartPricingSummary,
    addresses: List<DeliveryAddress>,
    couponCodeInput: String,
    isRazorpayConfigured: Boolean,
    checkoutBusy: Boolean,
    onUpdateQty: (String, Long) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onSaveAddress: (String, String, String, String, String, String, Boolean) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onCheckoutCod: (DeliveryAddress) -> Unit,
    onCheckoutRazorpay: (DeliveryAddress) -> Unit,
    onBrowseShop: () -> Unit
) {
    var promoField by remember(couponCodeInput) { mutableStateOf(couponCodeInput) }
    var selectedAddressId by remember { mutableStateOf<String?>(null) }
    var paymentMethod by remember { mutableStateOf("cod") }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    LaunchedEffect(addresses) {
        if (selectedAddressId == null || addresses.none { it.id == selectedAddressId }) {
            selectedAddressId = addresses.firstOrNull { it.defaultAddress }?.id ?: addresses.firstOrNull()?.id
        }
    }

    val selectedAddress = addresses.firstOrNull { it.id == selectedAddressId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (cartItems.isEmpty()) {
            item {
                GlassCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Your FitSphere Cart is Empty", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Explore whey/plant proteins, fresh chicken/paneer/vegan meals, or 7-day bundles.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onBrowseShop) { Text("Explore Store") }
                    }
                }
            }
        } else {
            item {
                SectionHeader(
                    title = "Your Bag (${cartItems.sumOf { it.quantity }})",
                    subtitle = "Est. total nutrition in bag: ${pricing.totalProteinG.toInt()}g Protein"
                )
            }

            items(cartItems, key = { it.id }) { ci ->
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = FitSphereStoreCatalog.resolveDrawable(ci.imageKey)),
                            contentDescription = ci.title,
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ci.title, style = MaterialTheme.typography.titleSmall)
                            Text("${ci.variantLabel} • ${ci.vendorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("₹${ci.unitPriceInr} each • ${ci.proteinG.toInt()}g P", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onUpdateQty(ci.id, ci.quantity - 1L) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                            }
                            Text("${ci.quantity}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onUpdateQty(ci.id, ci.quantity + 1L) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                            }
                        }
                    }
                }
            }

            // Promo / Discount Section
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = AmberEnergy)
                        Spacer(Modifier.width(8.dp))
                        Text("Promo Codes", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FitSphereStoreCatalog.promoCodes.values.forEach { promo ->
                            FilterChip(
                                selected = pricing.appliedCoupon == promo.code,
                                onClick = {
                                    promoField = promo.code
                                    onApplyCoupon(promo.code)
                                },
                                label = { Text("${promo.code} (${promo.percent}% off)") }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = promoField,
                            onValueChange = { promoField = it },
                            label = { Text("Enter coupon code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { onApplyCoupon(promoField) }) { Text("Apply") }
                    }
                    pricing.couponMessage?.let { msg ->
                        Spacer(Modifier.height(6.dp))
                        Text(msg, style = MaterialTheme.typography.labelMedium, color = if (pricing.appliedCoupon != null) CyberCyan else AmberEnergy)
                    }
                }
            }

            // Delivery Address Section
            item {
                GlassCard {
                    SectionHeader(
                        title = "Delivery Address",
                        actionLabel = "+ New Address",
                        onActionClick = { showAddAddressDialog = true }
                    )
                    Spacer(Modifier.height(8.dp))
                    if (addresses.isEmpty()) {
                        Text("No saved address yet. Add your delivery address to continue checkout.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        addresses.forEach { addr ->
                            val selected = addr.id == selectedAddressId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { selectedAddressId = addr.id }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = selected, onClick = { selectedAddressId = addr.id })
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${addr.label} • ${addr.fullName}", style = MaterialTheme.typography.titleSmall)
                                        Text("${addr.streetLine}, ${addr.city} - ${addr.pincode}", style = MaterialTheme.typography.bodySmall)
                                        Text("Phone: ${addr.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete address")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Payment Method Selection (Honest Payment Integration)
            item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Payments, contentDescription = null, tint = CyberCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Payment Method", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(8.dp))

                    // Option 1: Pay on Delivery
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (paymentMethod == "cod") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().clickable { paymentMethod = "cod" }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = paymentMethod == "cod", onClick = { paymentMethod = "cod" })
                            Column {
                                Text("Pay on Delivery (Cash / UPI at Doorstep)", style = MaterialTheme.typography.titleSmall)
                                Text("Pay safely when your fresh meal or supplement arrives.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))

                    // Option 2: Razorpay Live Checkout (Explicitly disabled if key is missing)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (paymentMethod == "razorpay") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isRazorpayConfigured) { paymentMethod = "razorpay" }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = paymentMethod == "razorpay",
                                onClick = { if (isRazorpayConfigured) paymentMethod = "razorpay" },
                                enabled = isRazorpayConfigured
                            )
                            Column {
                                Text("Razorpay Online Payment (UPI / Cards / NetBanking)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (isRazorpayConfigured) "Secured by Razorpay Checkout SDK"
                                    else "Requires RAZORPAY_KEY_ID in Secrets panel — use Pay on Delivery in the meantime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isRazorpayConfigured) CyberCyan else AmberEnergy
                                )
                            }
                        }
                    }
                }
            }

            // Order Summary & Checkout CTA
            item {
                GlassCard(accentBorder = true) {
                    Text("Order Summary", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SummaryLine("Items Subtotal", "₹${pricing.subtotalInr}")
                    if (pricing.discountInr > 0L) {
                        SummaryLine("Coupon Discount (${pricing.appliedCoupon})", "-₹${pricing.discountInr}")
                    }
                    SummaryLine(
                        "Delivery Charge",
                        if (pricing.deliveryFeeInr == 0L) "FREE (Orders ≥ ₹999)" else "₹${pricing.deliveryFeeInr}"
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Payable", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("₹${pricing.totalInr}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = CyberCyan)
                    }
                    Spacer(Modifier.height(10.dp))
                    WellnessDisclaimerBanner(
                        text = "Transparent checkout: Zero hidden fees. Unopened sealed supplements qualify for 7-day return; fresh meals are cancelable prior to kitchen dispatch."
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val addr = selectedAddress ?: return@Button
                            if (paymentMethod == "razorpay" && isRazorpayConfigured) {
                                onCheckoutRazorpay(addr)
                            } else {
                                onCheckoutCod(addr)
                            }
                        },
                        enabled = selectedAddress != null && !checkoutBusy,
                        modifier = Modifier.fillMaxWidth().testTag("place_order_button")
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                selectedAddress == null -> "Add Delivery Address Above"
                                checkoutBusy -> "Placing Order..."
                                paymentMethod == "razorpay" && isRazorpayConfigured -> "Pay ₹${pricing.totalInr} with Razorpay"
                                else -> "Confirm Order • ₹${pricing.totalInr} (Pay on Delivery)"
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddAddressDialog) {
        AddDeliveryAddressDialog(
            onSave = { lbl, name, phone, street, city, pin, isDef ->
                onSaveAddress(lbl, name, phone, street, city, pin, isDef)
                showAddAddressDialog = false
            },
            onDismiss = { showAddAddressDialog = false }
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddDeliveryAddressDialog(
    onSave: (String, String, String, String, String, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var label by remember { mutableStateOf("Home") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var makeDefault by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Delivery Address") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Home", "Gym", "Work").forEach { tag ->
                        FilterChip(selected = label == tag, onClick = { label = tag }, label = { Text(tag) })
                    }
                }
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Flat / Street / Area") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pincode, onValueChange = { pincode = it }, label = { Text("Pincode") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = makeDefault, onCheckedChange = { makeDefault = it })
                    Text("Set as default delivery address", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(label, fullName, phone, street, city, pincode, makeDefault) },
                enabled = fullName.isNotBlank() && phone.length >= 6 && street.length >= 3 && city.length >= 2 && pincode.length >= 4
            ) {
                Text("Save Address")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
