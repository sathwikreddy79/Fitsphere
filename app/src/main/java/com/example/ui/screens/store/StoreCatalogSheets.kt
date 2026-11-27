package com.example.ui.screens.store

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.catalog.FitSphereStoreCatalog
import com.example.data.model.MealBundle
import com.example.data.model.StoreMeal
import com.example.data.model.StoreProduct
import com.example.data.model.StoreReview
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.WellnessDisclaimerBanner

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailDialog(
    product: StoreProduct,
    isFavorite: Boolean,
    reviews: List<StoreReview>,
    onToggleFavorite: () -> Unit,
    onAddToCart: (String) -> Unit,
    onSubscribe: (String) -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSize by remember(product.id) {
        mutableStateOf(product.availableSizes.firstOrNull() ?: "Standard")
    }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.brand.uppercase(), style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text(product.name, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close product details")
                    }
                }

                Image(
                    painter = painterResource(id = FitSphereStoreCatalog.resolveDrawable(product.imageKey)),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )

                // Vendor + Rating + Stock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sold by ${product.vendorName}", style = MaterialTheme.typography.labelMedium)
                        if (product.vendorVerified) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.Verified, contentDescription = "Verified vendor", tint = CyberCyan, modifier = Modifier.size(16.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberEnergy, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${product.ratingAvg} (${product.reviewCount + reviews.size})", style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Price + Protein badge
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("₹${product.priceInr}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (product.mrpInr > product.priceInr) {
                        Text(
                            "₹${product.mrpInr}",
                            style = MaterialTheme.typography.bodyMedium,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = if (product.stockCount > 0 && product.available) "In Stock (${product.stockCount})" else "Out of Stock",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(product.description, style = MaterialTheme.typography.bodyMedium)

                // Sizes
                Text("Select Size / Pack", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.availableSizes.forEach { sz ->
                        FilterChip(selected = selectedSize == sz, onClick = { selectedSize = sz }, label = { Text(sz) })
                    }
                }

                // Nutrition & Specs Card
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Label Facts & Specs", style = MaterialTheme.typography.titleSmall)
                        Text("Serving Size: ${product.servingSize}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Protein: ${product.proteinPerServingG}g per serving • Calories: ${product.caloriesPerServing} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan
                        )
                        Text(
                            "Diet: ${if (product.vegan) "Vegan" else if (product.vegetarian) "Vegetarian" else "Non-Veg"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text("Ingredients: ${product.ingredients.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Allergens: ${if (product.allergens.isEmpty()) "None listed" else product.allergens.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (product.allergens.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else AmberEnergy
                        )
                    }
                }

                if (product.foodAlternativeTip.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(14.dp), color = CyberCyan.copy(alpha = 0.1f)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(product.foodAlternativeTip, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (product.safetyNotice.isNotBlank()) {
                    WellnessDisclaimerBanner(text = product.safetyNotice)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onSubscribe(selectedSize) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Subscribe")
                    }
                    Button(
                        onClick = {
                            onAddToCart(selectedSize)
                            onDismiss()
                        },
                        enabled = product.available && product.stockCount > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add to Cart")
                    }
                }

                HorizontalDivider()

                // Customer Reviews Section
                Text("Customer Reviews (${reviews.size})", style = MaterialTheme.typography.titleSmall)
                reviews.take(5).forEach { rev ->
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(rev.userName, style = MaterialTheme.typography.labelLarge)
                                Text("★ ${rev.rating}/5", style = MaterialTheme.typography.labelMedium, color = AmberEnergy)
                            }
                            Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Text("Write a Review", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { r ->
                        FilterChip(
                            selected = reviewRating == r,
                            onClick = { reviewRating = r },
                            label = { Text("$r★") }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Share taste, mixability or value...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSubmitReview(reviewRating, reviewText)
                            reviewText = ""
                        },
                        enabled = reviewText.isNotBlank()
                    ) { Text("Post") }
                }
            }
        }
    }
}

@Composable
fun MealDetailDialog(
    meal: StoreMeal,
    isFavorite: Boolean,
    reviews: List<StoreReview>,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit,
    onLogToNutrition: () -> Unit,
    onSubscribe: () -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewText by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${meal.category.replace('_', ' ').uppercase()} • ${meal.cuisine}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text(meal.name, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save meal favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close meal details")
                    }
                }

                Image(
                    painter = painterResource(id = FitSphereStoreCatalog.resolveDrawable(meal.imageKey)),
                    contentDescription = meal.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("₹${meal.priceInr} • ${meal.portionSize}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(meal.deliveryEstimate, style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Macro Grid
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${meal.proteinG.toInt()}g", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CyberCyan)
                            Text("Protein", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${meal.calories}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Calories", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${meal.carbsG.toInt()}g", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Carbs", style = MaterialTheme.typography.labelSmall)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${meal.fatG.toInt()}g", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Fat", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Text(meal.description, style = MaterialTheme.typography.bodyMedium)
                Text("Ingredients: ${meal.ingredients.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                Text("Prep Details: ${meal.prepDetails}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (meal.allergens.isNotEmpty()) {
                    Text("Allergens: ${meal.allergens.joinToString(", ")}", style = MaterialTheme.typography.labelMedium, color = AmberEnergy)
                }

                OutlinedButton(
                    onClick = {
                        onLogToNutrition()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Directly to Nutrition Tracker")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onSubscribe, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Repeat Plan")
                    }
                    Button(
                        onClick = {
                            onAddToCart()
                            onDismiss()
                        },
                        enabled = meal.available && meal.stockCount > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Order Meal")
                    }
                }

                HorizontalDivider()
                Text("Meal Reviews (${reviews.size})", style = MaterialTheme.typography.titleSmall)
                reviews.take(4).forEach { rev ->
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(rev.userName, style = MaterialTheme.typography.labelLarge)
                                Text("★ ${rev.rating}/5", style = MaterialTheme.typography.labelMedium, color = AmberEnergy)
                            }
                            Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Rate & review meal...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSubmitReview(reviewRating, reviewText)
                            reviewText = ""
                        },
                        enabled = reviewText.isNotBlank()
                    ) { Text("Post") }
                }
            }
        }
    }
}

@Composable
fun ProductCompareDialog(
    first: StoreProduct,
    second: StoreProduct,
    onAddFirst: () -> Unit,
    onAddSecond: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Product Comparison") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompareRow("Product", first.name, second.name)
                CompareRow("Brand", first.brand, second.brand)
                CompareRow("Price", "₹${first.priceInr}", "₹${second.priceInr}")
                CompareRow("Serving", first.servingSize, second.servingSize)
                CompareRow("Protein / Serv", "${first.proteinPerServingG}g", "${second.proteinPerServingG}g")
                CompareRow("Calories", "${first.caloriesPerServing} kcal", "${second.caloriesPerServing} kcal")
                CompareRow(
                    "Diet",
                    if (first.vegan) "Vegan" else if (first.vegetarian) "Veg" else "Non-Veg",
                    if (second.vegan) "Vegan" else if (second.vegetarian) "Veg" else "Non-Veg"
                )
                CompareRow(
                    "Allergens",
                    first.allergens.ifEmpty { listOf("None") }.joinToString(),
                    second.allergens.ifEmpty { listOf("None") }.joinToString()
                )
                CompareRow("Rating", "${first.ratingAvg}★", "${second.ratingAvg}★")
                WellnessDisclaimerBanner(text = "Choose based on tolerance, budget, and dietary goals alongside whole foods.")
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onAddFirst(); onDismiss() }) { Text("Add #1") }
                Button(onClick = { onAddSecond(); onDismiss() }) { Text("Add #2") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun CompareRow(label: String, v1: String, v2: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = CyberCyan, modifier = Modifier.weight(0.8f))
            Text(v1, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.1f))
            Text(v2, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.1f))
        }
    }
}

@Composable
fun BundleDetailDialog(
    bundle: MealBundle,
    onAddToCart: () -> Unit,
    onSubscribe: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bundle.title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(bundle.tagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${bundle.priceInr}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("₹${bundle.originalPriceInr}", textDecoration = TextDecoration.LineThrough, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Includes (${bundle.servingsLabel}):", style = MaterialTheme.typography.titleSmall)
                bundle.includedItems.forEach { item ->
                    Text("• $item", style = MaterialTheme.typography.bodySmall)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Text("Est. Daily Pack Macros:", style = MaterialTheme.typography.labelMedium, color = CyberCyan)
                        Text("${bundle.dailyProteinEstG.toInt()}g Protein • ${bundle.dailyCaloriesEst} kcal • ${bundle.carbsEstG.toInt()}g Carbs • ${bundle.fatEstG.toInt()}g Fat", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("Delivery Options:", style = MaterialTheme.typography.titleSmall)
                bundle.deliveryOptions.forEach { opt ->
                    Text("• $opt", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onSubscribe(); onDismiss() }) { Text("Subscribe") }
                Button(onClick = { onAddToCart(); onDismiss() }) { Text("Add Bundle") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun SubscriptionSetupDialog(
    title: String,
    priceInr: Long,
    onConfirm: (frequency: String, consent: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var frequency by remember { mutableStateOf("weekly") }
    var consent by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Repeat Order Subscription") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text("Delivery Price: ₹$priceInr per dispatch (Pay on Delivery or per-cycle authorization; cancel or pause anytime).", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("weekly" to "Weekly", "biweekly" to "Bi-Weekly", "monthly" to "Monthly").forEach { (id, lbl) ->
                        FilterChip(selected = frequency == id, onClick = { frequency = id }, label = { Text(lbl) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it })
                    Text("I confirm recurring $frequency order schedule at ₹$priceInr/delivery.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(frequency, consent)
                    onDismiss()
                },
                enabled = consent
            ) {
                Text("Activate Repeat Plan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
