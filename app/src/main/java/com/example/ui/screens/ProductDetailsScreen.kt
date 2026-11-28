package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ReferralSettings
import com.example.model.ServiceAccessLevel
import com.example.model.ServiceCatalogItem
import com.example.model.VyronUser
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VyronAsyncImage
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGoldBright
import com.example.ui.theme.VyronMagenta
import kotlinx.coroutines.launch

@Composable
fun ProductDetailsScreen(
    product: ServiceCatalogItem,
    accessLevel: ServiceAccessLevel,
    user: VyronUser?,
    settings: ReferralSettings,
    isSaved: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onAddToCart: (quantity: Int) -> Unit,
    onPlaceOrder: (quantity: Int, paymentMethod: String, orderNote: String) -> Unit,
    onRequireAuthForOrder: (quantity: Int, paymentMethod: String, orderNote: String) -> Unit
) {
    BackHandler { onBack() }

    val glass = LocalVyronGlass.current
    val scope = rememberCoroutineScope()
    val gallery = remember(product.id, product.imageUrls, product.imageUrl) {
        product.imageUrls.filter { it.isNotBlank() }.ifEmpty {
            if (product.imageUrl.isNotBlank()) listOf(product.imageUrl) else emptyList()
        }
    }
    val pageCount = gallery.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })

    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var selectedMethod by remember(product.id) { mutableStateOf("bKash") }
    var orderNote by remember(product.id) { mutableStateOf("") }
    val methods = listOf("bKash", "Nagad", "Rocket", "Bank Transfer")

    val inStock = product.stockCount > 0
    val maxQty = if (inStock) product.stockCount.coerceIn(1, 20) else 1
    val subtotalPaisa = product.pricePaisa * quantity
    val totalPayablePaisa = subtotalPaisa + product.shippingPaisa
    val cbRate = if (user?.isActiveBusinessMember == true) {
        settings.memberCashbackRatesBps[product.category] ?: 0L
    } else {
        settings.customerCashbackRatesBps[product.category] ?: 0L
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Header Bar
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .testTag("product_details_back")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = glass.textPrimary
                            )
                        }
                        Text(
                            text = "Product Details",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .testTag("product_details_wishlist_btn")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isSaved) "Remove from Saved" else "Save Product",
                                tint = if (isSaved) VyronMagenta else glass.textSecondary
                            )
                        }
                    }
                }

                // Multi-Image Gallery Card
                item {
                    LiquidGlassCard(elevated = true, cornerRadius = 26.dp, padding = PaddingValues(14.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (glass.isDark) Color.White.copy(alpha = 0.06f)
                                    else Color.White.copy(alpha = 0.88f)
                                )
                                .border(1.dp, glass.glassBorder, RoundedCornerShape(20.dp))
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                val img = gallery.getOrNull(page)
                                val hasAnyPhoto = !img.isNullOrBlank() || product.defaultImageResId != null
                                VyronAsyncImage(
                                    imageUrl = img,
                                    contentDescription = "${product.title} image ${page + 1}",
                                    contentScale = if (img.isNullOrBlank() && product.defaultImageResId != null) ContentScale.Crop else ContentScale.Fit,
                                    fallbackIcon = product.icon,
                                    fallbackTint = product.tint,
                                    fallbackResId = product.defaultImageResId,
                                    iconSize = 68.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(if (hasAnyPhoto) 0.dp else 24.dp)
                                )
                            }

                            if (gallery.size > 1) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.58f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "${pagerState.currentPage + 1} / ${gallery.size}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = (if (inStock) StatusEmerald else StatusCrimson).copy(alpha = 0.90f),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Inventory2,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (inStock) "In Stock (${product.stockCount})" else "Out of Stock",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (gallery.size > 1) {
                            Spacer(Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(gallery) { index, thumbUrl ->
                                    val selected = pagerState.currentPage == index
                                    Box(
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(glass.glassFillElevated)
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) VyronMagenta else glass.glassBorder,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                scope.launch { pagerState.animateScrollToPage(index) }
                                            }
                                            .padding(4.dp)
                                    ) {
                                        VyronAsyncImage(
                                            imageUrl = thumbUrl,
                                            contentDescription = "Thumbnail ${index + 1}",
                                            contentScale = ContentScale.Crop,
                                            fallbackIcon = product.icon,
                                            fallbackTint = product.tint,
                                            fallbackResId = product.defaultImageResId,
                                            iconSize = 22.dp,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Category-Matched 16:9 Product Banner
                if (product.bannerUrl.isNotBlank() || product.defaultBannerResId != null) {
                    item {
                        LiquidGlassCard(elevated = true, cornerRadius = 22.dp, padding = PaddingValues(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(product.tint.copy(alpha = 0.12f))
                                    .border(1.dp, glass.glassBorder, RoundedCornerShape(16.dp))
                            ) {
                                VyronAsyncImage(
                                    imageUrl = product.bannerUrl,
                                    contentDescription = "${product.title} banner",
                                    contentScale = ContentScale.Crop,
                                    fallbackIcon = product.icon,
                                    fallbackTint = product.tint,
                                    fallbackResId = product.defaultBannerResId,
                                    iconSize = 44.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                // Title, Price, Rating & Description Card
                item {
                    LiquidGlassCard(elevated = true, cornerRadius = 24.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = glass.accentMagenta.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = product.shopCategory,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.accentMagenta,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = "Rating",
                                        tint = VyronGoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${product.rating}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            ServiceAccessChip(accessLevel)
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (product.subtitle.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = product.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = formatBdt(product.pricePaisa),
                                style = MaterialTheme.typography.headlineMedium,
                                color = glass.accentMagenta,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (product.shippingPaisa > 0L) "+${formatBdt(product.shippingPaisa)} Delivery" else "Free Delivery",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = product.description.ifBlank { "Authentic VYRON Shop item with verified delivery across Bangladesh." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.textPrimary
                        )

                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = StatusEmerald.copy(alpha = 0.13f),
                            border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.30f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StatusEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Estimated Cashback (${if (user?.isActiveBusinessMember == true) "Lifetime Member" else "Customer"} ${formatBps(cbRate)}): credited upon verification.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusEmerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Order & Payment Controls Card
                item {
                    LiquidGlassCard(elevated = true, cornerRadius = 24.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Quantity", style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    enabled = inStock && quantity > 1
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity", tint = glass.textPrimary)
                                }
                                Text(
                                    text = "$quantity",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { if (quantity < maxQty) quantity++ },
                                    enabled = inStock && quantity < maxQty
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase quantity", tint = glass.textPrimary)
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = orderNote,
                            onValueChange = { orderNote = it },
                            label = { Text("Delivery Address / Variant Note") },
                            placeholder = { Text(product.notePlaceholder) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VyronMagenta,
                                unfocusedBorderColor = glass.glassBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))
                        Text("Payment Method", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                        Spacer(Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(methods) { m ->
                                FilterChip(
                                    selected = selectedMethod == m,
                                    onClick = { selectedMethod = m },
                                    label = { Text(m) }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Payable", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                            Text(formatBdt(totalPayablePaisa), style = MaterialTheme.typography.titleLarge, color = glass.accentMagenta, fontWeight = FontWeight.ExtraBold)
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onAddToCart(quantity) },
                                enabled = inStock,
                                border = BorderStroke(1.5.dp, glass.accentMagenta),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(48.dp)
                                    .testTag("product_details_add_to_cart")
                            ) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = glass.accentMagenta, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Add to Cart",
                                    color = glass.accentMagenta,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            GlossyCapsuleButton(
                                text = when {
                                    !inStock -> "Out of Stock"
                                    user == null -> "Sign In & Order"
                                    else -> "Order Now"
                                },
                                enabled = inStock,
                                tag = "product_details_order_now",
                                modifier = Modifier.weight(1.15f),
                                onClick = {
                                    if (user == null) {
                                        onRequireAuthForOrder(quantity, selectedMethod, orderNote)
                                    } else {
                                        onPlaceOrder(quantity, selectedMethod, orderNote)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
