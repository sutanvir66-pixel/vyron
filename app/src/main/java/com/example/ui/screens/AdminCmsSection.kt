package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BrandConfig
import com.example.model.HeroBannerConfig
import com.example.model.ServiceCatalogItem
import com.example.model.effectiveAccessLevel
import com.example.model.formatBdt
import com.example.model.resolveCatalogColor
import com.example.model.resolveCatalogIcon
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VyronAsyncImage
import com.example.ui.components.VyronOfficialLogo
import com.example.ui.components.encodePickedImageToDataUri
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronMagenta
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMediaAndCmsColumn(
    brandConfig: BrandConfig,
    heroBanner: HeroBannerConfig,
    products: List<ServiceCatalogItem>,
    services: List<ServiceCatalogItem>,
    accessRules: Map<String, String>,
    isBusy: Boolean,
    onSaveBrandConfig: (BrandConfig) -> Unit,
    onSaveHeroBannerConfig: (HeroBannerConfig) -> Unit,
    onUpsertProduct: (ServiceCatalogItem) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpsertService: (ServiceCatalogItem, String) -> Unit,
    onDeleteService: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val glass = LocalVyronGlass.current

    var logoUrl by remember(brandConfig) { mutableStateOf(brandConfig.logoUrl) }
    var brandName by remember(brandConfig) { mutableStateOf(brandConfig.brandName) }
    var tagline by remember(brandConfig) { mutableStateOf(brandConfig.tagline) }
    var logoError by remember { mutableStateOf<String?>(null) }

    var bannerTitle by remember(heroBanner) { mutableStateOf(heroBanner.title) }
    var bannerSubtitle by remember(heroBanner) { mutableStateOf(heroBanner.subtitle) }
    var bannerButtonText by remember(heroBanner) { mutableStateOf(heroBanner.buttonText) }
    var bannerImageUrl by remember(heroBanner) { mutableStateOf(heroBanner.imageUrl) }
    var bannerVisible by remember(heroBanner) { mutableStateOf(heroBanner.isVisible) }
    var bannerError by remember { mutableStateOf<String?>(null) }

    var editingProduct by remember { mutableStateOf<ServiceCatalogItem?>(null) }
    var isNewProduct by remember { mutableStateOf(false) }
    var deleteProductConfirm by remember { mutableStateOf<ServiceCatalogItem?>(null) }

    var editingService by remember { mutableStateOf<ServiceCatalogItem?>(null) }
    var editingServiceAccess by remember { mutableStateOf("ACCOUNT_REQUIRED") }
    var isNewService by remember { mutableStateOf(false) }
    var deleteServiceConfirm by remember { mutableStateOf<ServiceCatalogItem?>(null) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            logoError = null
            scope.launch {
                encodePickedImageToDataUri(context, uri, maxDim = 440, maxBytes = 65_000).fold(
                    onSuccess = { dataUri -> logoUrl = dataUri },
                    onFailure = { err -> logoError = err.message ?: "Failed to read logo image." }
                )
            }
        }
    }

    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            bannerError = null
            scope.launch {
                encodePickedImageToDataUri(context, uri, maxDim = 560, maxBytes = 75_000).fold(
                    onSuccess = { dataUri -> bannerImageUrl = dataUri },
                    onFailure = { err -> bannerError = err.message ?: "Failed to read banner image." }
                )
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Official Brand & Logo Management
        LiquidGlassCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Official Logo & Branding", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    Text(
                        text = "Upload from device or paste an HTTPS URL. Keeps official VYRON emblem fallback.",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                Spacer(Modifier.width(12.dp))
                VyronOfficialLogo(logoUrl = logoUrl, size = 62.dp, cornerRadius = 18.dp)
            }

            Spacer(Modifier.height(12.dp))
            SingleImageSourceControls(
                value = logoUrl,
                urlLabel = "Logo Image URL (or upload below)",
                onValueChange = { logoUrl = it },
                onPickFromGallery = {
                    logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            if (!logoError.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(logoError!!, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Brand Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Brand Tagline") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        logoUrl = ""
                        brandName = "VYRON"
                        tagline = "One Platform. Endless Possibilities."
                    },
                    enabled = !isBusy,
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Default")
                }
                GlossyCapsuleButton(
                    text = "Save Branding",
                    loading = isBusy,
                    tag = "admin_save_branding_btn",
                    modifier = Modifier.weight(1.3f),
                    onClick = {
                        onSaveBrandConfig(
                            BrandConfig(
                                logoUrl = logoUrl.trim(),
                                brandName = brandName.trim().ifBlank { "VYRON" },
                                tagline = tagline.trim().ifBlank { "One Platform. Endless Possibilities." }
                            )
                        )
                    }
                )
            }
        }

        // 2. Hero Banner Management
        LiquidGlassCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Homepage Hero Banner", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    Text("Edit banner headline, photo, CTA button, or visibility.", style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
                Switch(
                    checked = bannerVisible,
                    onCheckedChange = { bannerVisible = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = VyronMagenta)
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(glass.accentMagenta.copy(alpha = 0.14f))
                        .border(1.dp, glass.glassBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    VyronAsyncImage(
                        imageUrl = bannerImageUrl,
                        contentDescription = "Hero Banner Preview",
                        contentScale = ContentScale.Crop,
                        fallbackIcon = Icons.Rounded.Image,
                        fallbackTint = glass.accentMagenta,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    SingleImageSourceControls(
                        value = bannerImageUrl,
                        urlLabel = "Banner Photo URL (Optional)",
                        onValueChange = { bannerImageUrl = it },
                        onPickFromGallery = {
                            bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                }
            }
            if (!bannerError.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(bannerError!!, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = bannerTitle,
                onValueChange = { bannerTitle = it },
                label = { Text("Banner Headline") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = bannerSubtitle,
                onValueChange = { bannerSubtitle = it },
                label = { Text("Banner Subtitle") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = bannerButtonText,
                onValueChange = { bannerButtonText = it },
                label = { Text("Button Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            GlossyCapsuleButton(
                text = "Save Hero Banner",
                loading = isBusy,
                tag = "admin_save_hero_banner_btn",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSaveHeroBannerConfig(
                        HeroBannerConfig(
                            title = bannerTitle.trim().ifBlank { "Smart Life\nMade Easy" },
                            subtitle = bannerSubtitle.trim().ifBlank { "Shop • Recharge • Pay • More" },
                            buttonText = bannerButtonText.trim().ifBlank { "Explore Now" },
                            imageUrl = bannerImageUrl.trim(),
                            isVisible = bannerVisible
                        )
                    )
                }
            )
        }

        // 3. Product Catalog & Multi-Image Management
        LiquidGlassCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Online Shop Products (${products.size})", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    Text("Add products, edit prices/stock, or upload up to 5 photos per item.", style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
                OutlinedButton(
                    onClick = {
                        isNewProduct = true
                        editingProduct = ServiceCatalogItem(
                            id = "p_${UUID.randomUUID().toString().take(8)}",
                            title = "",
                            subtitle = "",
                            description = "",
                            category = "ECOMMERCE",
                            shopCategory = "Electronics",
                            rating = 4.7f,
                            pricePaisa = 99900L,
                            shippingPaisa = 6000L,
                            icon = resolveCatalogIcon("SHOPPING"),
                            tint = resolveCatalogColor("#D81B60"),
                            stockCount = 20,
                            iconKey = "SHOPPING",
                            tintHex = "#D81B60",
                            sortOrder = (products.maxOfOrNull { it.sortOrder } ?: 0L) + 1L
                        )
                    },
                    modifier = Modifier.testTag("admin_add_product_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                products.forEach { prod ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(glass.glassFill)
                            .border(1.dp, glass.glassBorder, RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(prod.tint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            VyronAsyncImage(
                                imageUrl = prod.imageUrls.firstOrNull() ?: prod.imageUrl,
                                contentDescription = prod.title,
                                contentScale = ContentScale.Crop,
                                fallbackIcon = prod.icon,
                                fallbackTint = prod.tint,
                                fallbackResId = prod.defaultImageResId,
                                iconSize = 24.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${formatBdt(prod.pricePaisa)} • Stock: ${prod.stockCount} • ${prod.imageUrls.size} photos",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                        IconButton(onClick = {
                            isNewProduct = false
                            editingProduct = prod
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${prod.title}", tint = glass.accentMagenta)
                        }
                        IconButton(onClick = { deleteProductConfirm = prod }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${prod.title}", tint = StatusCrimson)
                        }
                    }
                }
            }
        }

        // 4. Services Catalog & Visual Icons/Images Manager
        LiquidGlassCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Services & Images (${services.size})", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                    Text("Customize service photos/logos, Bangla labels, pricing, and public access.", style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                }
                OutlinedButton(
                    onClick = {
                        isNewService = true
                        editingServiceAccess = "ACCOUNT_REQUIRED"
                        editingService = ServiceCatalogItem(
                            id = "s_${UUID.randomUUID().toString().take(8)}",
                            title = "",
                            banglaTitle = "",
                            subtitle = "",
                            description = "",
                            category = "DIGITAL_SERVICE",
                            pricePaisa = 20000L,
                            shippingPaisa = 0L,
                            icon = resolveCatalogIcon("APPS"),
                            tint = resolveCatalogColor("#D81B60"),
                            iconKey = "APPS",
                            tintHex = "#D81B60",
                            sortOrder = (services.maxOfOrNull { it.sortOrder } ?: 0L) + 1L
                        )
                    },
                    modifier = Modifier.testTag("admin_add_service_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }

            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                services.forEach { svc ->
                    val effectiveAccess = effectiveAccessLevel(svc, accessRules)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(glass.glassFill)
                            .border(1.dp, glass.glassBorder, RoundedCornerShape(16.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(svc.tint.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            VyronAsyncImage(
                                imageUrl = svc.imageUrl,
                                contentDescription = svc.title,
                                contentScale = ContentScale.Crop,
                                fallbackIcon = svc.icon,
                                fallbackTint = svc.tint,
                                fallbackResId = svc.defaultImageResId,
                                iconSize = 24.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(svc.title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${formatBdt(svc.pricePaisa)} • ${if (effectiveAccess.name == "PUBLIC") "Public" else "Account"}${if (svc.popular) " • Popular" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (effectiveAccess.name == "PUBLIC") StatusEmerald else StatusAmber
                            )
                        }
                        IconButton(onClick = {
                            isNewService = false
                            editingServiceAccess = effectiveAccess.name
                            editingService = svc
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${svc.title}", tint = glass.accentMagenta)
                        }
                        IconButton(onClick = { deleteServiceConfirm = svc }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${svc.title}", tint = StatusCrimson)
                        }
                    }
                }
            }
        }
    }

    editingProduct?.let { target ->
        ProductEditorSheet(
            initial = target,
            isNew = isNewProduct,
            isBusy = isBusy,
            onDismiss = { editingProduct = null },
            onSave = { updated ->
                editingProduct = null
                onUpsertProduct(updated)
            }
        )
    }

    editingService?.let { target ->
        ServiceEditorSheet(
            initial = target,
            initialAccessLevel = editingServiceAccess,
            isNew = isNewService,
            isBusy = isBusy,
            onDismiss = { editingService = null },
            onSave = { updated, accessLevel ->
                editingService = null
                onUpsertService(updated, accessLevel)
            }
        )
    }

    deleteProductConfirm?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteProductConfirm = null },
            title = { Text("Delete Product?") },
            text = { Text("Remove \"${target.title}\" from Online Shop? Existing orders remain safe in history.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteProductConfirm = null
                        onDeleteProduct(target.id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = StatusCrimson)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteProductConfirm = null }) { Text("Cancel") }
            }
        )
    }

    deleteServiceConfirm?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteServiceConfirm = null },
            title = { Text("Delete Service?") },
            text = { Text("Remove \"${target.title}\" from All Services?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteServiceConfirm = null
                        onDeleteService(target.id)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = StatusCrimson)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteServiceConfirm = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SingleImageSourceControls(
    value: String,
    urlLabel: String,
    onValueChange: (String) -> Unit,
    onPickFromGallery: () -> Unit
) {
    val isDataUri = value.trim().startsWith("data:image", ignoreCase = true)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isDataUri) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StatusEmerald.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Uploaded photo ready (${(value.length / 1024).coerceAtLeast(1)} KB)",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusEmerald,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onValueChange("") }) {
                        Text("Clear", color = StatusCrimson)
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(urlLabel) },
                placeholder = { Text("https://...") },
                leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedButton(
            onClick = onPickFromGallery,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Upload Photo from Device")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorSheet(
    initial: ServiceCatalogItem,
    isNew: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (ServiceCatalogItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val glass = LocalVyronGlass.current

    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var subtitle by remember(initial.id) { mutableStateOf(initial.subtitle) }
    var description by remember(initial.id) { mutableStateOf(initial.description) }
    var shopCategory by remember(initial.id) { mutableStateOf(initial.shopCategory.ifBlank { "Electronics" }) }
    var priceTaka by remember(initial.id) { mutableStateOf((initial.pricePaisa / 100L).toString()) }
    var shippingTaka by remember(initial.id) { mutableStateOf((initial.shippingPaisa / 100L).toString()) }
    var stockText by remember(initial.id) { mutableStateOf(initial.stockCount.toString()) }
    var ratingText by remember(initial.id) { mutableStateOf(initial.rating.toString()) }
    var notePlaceholder by remember(initial.id) { mutableStateOf(initial.notePlaceholder) }
    var imageList by remember(initial.id) {
        mutableStateOf(
            initial.imageUrls.filter { it.isNotBlank() }.ifEmpty {
                if (initial.imageUrl.isNotBlank()) listOf(initial.imageUrl) else emptyList()
            }
        )
    }
    var bannerUrl by remember(initial.id) { mutableStateOf(initial.bannerUrl) }
    var newImageUrl by remember { mutableStateOf("") }
    var editorError by remember { mutableStateOf<String?>(null) }

    val multiPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            editorError = null
            scope.launch {
                val next = imageList.toMutableList()
                for (uri in uris) {
                    if (next.size >= 5) break
                    encodePickedImageToDataUri(context, uri, maxDim = 512, maxBytes = 65_000).fold(
                        onSuccess = { dataUri -> next.add(dataUri) },
                        onFailure = { err -> editorError = err.message ?: "Image encoding failed." }
                    )
                }
                imageList = next.take(5)
            }
        }
    }

    val prodBannerPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            editorError = null
            scope.launch {
                encodePickedImageToDataUri(context, uri, maxDim = 640, maxBytes = 75_000).fold(
                    onSuccess = { dataUri -> bannerUrl = dataUri },
                    onFailure = { err -> editorError = err.message ?: "Banner encoding failed." }
                )
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isNew) "Add New Product" else "Edit Product: ${initial.title}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Multi-image gallery preview & controls
            Text("Product Photos (${imageList.size}/5)", style = MaterialTheme.typography.labelLarge)
            if (imageList.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(imageList) { index, img ->
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, glass.glassBorder, RoundedCornerShape(14.dp))
                        ) {
                            VyronAsyncImage(
                                imageUrl = img,
                                contentDescription = "Product image ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            IconButton(
                                onClick = {
                                    imageList = imageList.toMutableList().apply { removeAt(index) }
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove image", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                            if (index == 0) {
                                Surface(
                                    color = VyronMagenta,
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                ) {
                                    Text("Main", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                enabled = imageList.size < 5,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (imageList.size >= 5) "Maximum 5 Photos Added" else "Upload Multi-Images from Gallery")
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newImageUrl,
                    onValueChange = { newImageUrl = it },
                    label = { Text("Or Paste Image URL") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        val trimmed = newImageUrl.trim()
                        if (trimmed.isNotBlank() && imageList.size < 5) {
                            imageList = imageList + trimmed
                            newImageUrl = ""
                        }
                    },
                    enabled = newImageUrl.isNotBlank() && imageList.size < 5
                ) { Text("Add") }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Product Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Short Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Full Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Text("Shop Category", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Electronics", "Fashion", "Home", "Lifestyle")) { cat ->
                    FilterChip(
                        selected = shopCategory.equals(cat, ignoreCase = true),
                        onClick = { shopCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceTaka,
                    onValueChange = { priceTaka = it },
                    label = { Text("Price (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = shippingTaka,
                    onValueChange = { shippingTaka = it },
                    label = { Text("Delivery (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it },
                    label = { Text("Stock Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ratingText,
                    onValueChange = { ratingText = it },
                    label = { Text("Rating (0-5)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = notePlaceholder,
                onValueChange = { notePlaceholder = it },
                label = { Text("Order Note Prompt") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Product Banner (16:9)", style = MaterialTheme.typography.labelLarge)
            if (bannerUrl.isNotBlank() || initial.defaultBannerResId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, glass.glassBorder, RoundedCornerShape(14.dp))
                ) {
                    VyronAsyncImage(
                        imageUrl = bannerUrl,
                        contentDescription = "Product Banner Preview",
                        contentScale = ContentScale.Crop,
                        fallbackIcon = initial.icon,
                        fallbackTint = initial.tint,
                        fallbackResId = initial.defaultBannerResId,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            SingleImageSourceControls(
                value = bannerUrl,
                urlLabel = "Product Banner URL (16:9)",
                onValueChange = { bannerUrl = it },
                onPickFromGallery = {
                    prodBannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            if (!editorError.isNullOrBlank()) {
                Text(editorError!!, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }

            Spacer(Modifier.height(4.dp))
            GlossyCapsuleButton(
                text = if (isNew) "Create Product" else "Save Product Changes",
                loading = isBusy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val cleanTitle = title.trim()
                    val priceVal = priceTaka.trim().toLongOrNull() ?: 0L
                    if (cleanTitle.length < 2 || priceVal <= 0L) {
                        editorError = "Please provide a valid title and positive price (৳)."
                        return@GlossyCapsuleButton
                    }
                    val shippingVal = (shippingTaka.trim().toLongOrNull() ?: 0L).coerceAtLeast(0L)
                    val stockVal = (stockText.trim().toIntOrNull() ?: 0).coerceAtLeast(0)
                    val ratingVal = (ratingText.trim().toFloatOrNull() ?: 4.6f).coerceIn(0f, 5f)
                    onSave(
                        initial.copy(
                            title = cleanTitle,
                            banglaTitle = cleanTitle,
                            subtitle = subtitle.trim().ifBlank { "VYRON Official Product" },
                            description = description.trim().ifBlank { "Verified VYRON e-commerce item delivered across Bangladesh." },
                            shopCategory = shopCategory,
                            pricePaisa = priceVal * 100L,
                            shippingPaisa = shippingVal * 100L,
                            stockCount = stockVal,
                            rating = ratingVal,
                            notePlaceholder = notePlaceholder.trim().ifBlank { "Delivery area & contact note" },
                            imageUrl = imageList.firstOrNull() ?: "",
                            imageUrls = imageList,
                            bannerUrl = bannerUrl.trim()
                        )
                    )
                }
            )
            Spacer(Modifier.height(22.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceEditorSheet(
    initial: ServiceCatalogItem,
    initialAccessLevel: String,
    isNew: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (ServiceCatalogItem, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(initial.id) { mutableStateOf(initial.title) }
    var banglaTitle by remember(initial.id) { mutableStateOf(initial.banglaTitle) }
    var subtitle by remember(initial.id) { mutableStateOf(initial.subtitle) }
    var description by remember(initial.id) { mutableStateOf(initial.description) }
    var category by remember(initial.id) { mutableStateOf(initial.category) }
    var priceTaka by remember(initial.id) { mutableStateOf((initial.pricePaisa / 100L).toString()) }
    var imageUrl by remember(initial.id) { mutableStateOf(initial.imageUrl) }
    var bannerUrl by remember(initial.id) { mutableStateOf(initial.bannerUrl) }
    var iconKey by remember(initial.id) { mutableStateOf(initial.iconKey) }
    var isPublic by remember(initial.id) { mutableStateOf(initialAccessLevel == "PUBLIC") }
    var isPopular by remember(initial.id) { mutableStateOf(initial.popular) }
    var editorError by remember { mutableStateOf<String?>(null) }

    val svcImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            editorError = null
            scope.launch {
                encodePickedImageToDataUri(context, uri, maxDim = 420, maxBytes = 60_000).fold(
                    onSuccess = { dataUri -> imageUrl = dataUri },
                    onFailure = { err -> editorError = err.message ?: "Image encoding failed." }
                )
            }
        }
    }

    val svcBannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            editorError = null
            scope.launch {
                encodePickedImageToDataUri(context, uri, maxDim = 640, maxBytes = 75_000).fold(
                    onSuccess = { dataUri -> bannerUrl = dataUri },
                    onFailure = { err -> editorError = err.message ?: "Banner encoding failed." }
                )
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isNew) "Add New Service" else "Edit Service: ${initial.title}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(initial.tint.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    VyronAsyncImage(
                        imageUrl = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        fallbackIcon = resolveCatalogIcon(iconKey),
                        fallbackTint = initial.tint,
                        fallbackResId = initial.defaultImageResId,
                        iconSize = 30.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    SingleImageSourceControls(
                        value = imageUrl,
                        urlLabel = "Service Logo / Photo URL",
                        onValueChange = { imageUrl = it },
                        onPickFromGallery = {
                            svcImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                }
            }

            Text("Service Banner (16:9)", style = MaterialTheme.typography.labelLarge)
            if (bannerUrl.isNotBlank() || initial.defaultBannerResId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    VyronAsyncImage(
                        imageUrl = bannerUrl,
                        contentDescription = "Service Banner Preview",
                        contentScale = ContentScale.Crop,
                        fallbackIcon = resolveCatalogIcon(iconKey),
                        fallbackTint = initial.tint,
                        fallbackResId = initial.defaultBannerResId,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            SingleImageSourceControls(
                value = bannerUrl,
                urlLabel = "Service Banner URL (16:9)",
                onValueChange = { bannerUrl = it },
                onPickFromGallery = {
                    svcBannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )

            Text("Matching Service Icon", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("PHONE", "WIFI", "MINUTE", "BILL", "ISLAMIC", "BLOOD", "DESIGNSERVICES", "JOBS", "MEDICAL", "RIDE", "SHIPPING", "STORE", "APPS")) { key ->
                    FilterChip(
                        selected = iconKey.equals(key, ignoreCase = true) || (iconKey.equals("COMPUTER", ignoreCase = true) && key == "DESIGNSERVICES"),
                        onClick = { iconKey = key },
                        label = { Text(key) }
                    )
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Title (English) *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = banglaTitle, onValueChange = { banglaTitle = it }, label = { Text("Bangla Tile Label (optional)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            Text("Commission Category", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("MOBILE_RECHARGE", "INTERNET_PACK", "DIGITAL_SERVICE", "RESTAURANT", "OTHER")) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            OutlinedTextField(
                value = priceTaka,
                onValueChange = { priceTaka = it },
                label = { Text("Base Price (BDT ৳)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Public Service (usable without login)", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = isPublic, onCheckedChange = { isPublic = it }, colors = SwitchDefaults.colors(checkedTrackColor = StatusEmerald))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show in Popular Services on Home", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = isPopular, onCheckedChange = { isPopular = it }, colors = SwitchDefaults.colors(checkedTrackColor = VyronMagenta))
            }

            if (!editorError.isNullOrBlank()) {
                Text(editorError!!, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }

            GlossyCapsuleButton(
                text = if (isNew) "Create Service" else "Save Service Changes",
                loading = isBusy,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.length < 2) {
                        editorError = "Please enter a valid service title."
                        return@GlossyCapsuleButton
                    }
                    val priceVal = (priceTaka.trim().toLongOrNull() ?: 100L).coerceAtLeast(0L)
                    val accessStr = if (isPublic) "PUBLIC" else "ACCOUNT_REQUIRED"
                    onSave(
                        initial.copy(
                            title = cleanTitle,
                            banglaTitle = banglaTitle.trim().ifBlank { cleanTitle },
                            subtitle = subtitle.trim().ifBlank { "VYRON Digital Service" },
                            description = description.trim().ifBlank { "Official VYRON service powered in Bangladesh." },
                            category = category,
                            pricePaisa = priceVal * 100L,
                            imageUrl = imageUrl.trim(),
                            imageUrls = if (imageUrl.isNotBlank()) listOf(imageUrl.trim()) else emptyList(),
                            bannerUrl = bannerUrl.trim(),
                            iconKey = iconKey,
                            icon = resolveCatalogIcon(iconKey),
                            popular = isPopular,
                            defaultAccessLevel = accessStr
                        ),
                        accessStr
                    )
                }
            )
            Spacer(Modifier.height(22.dp))
        }
    }
}
