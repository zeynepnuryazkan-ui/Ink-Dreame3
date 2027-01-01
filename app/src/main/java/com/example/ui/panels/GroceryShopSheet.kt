package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.EmojiNature
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveBakkalShop
import com.example.data.model.CartLineItem
import com.example.data.model.CheckoutPaymentMethod
import com.example.data.model.FerryResidentSnapshot
import com.example.data.model.NpcShopState
import com.example.data.model.ShopProduct
import com.example.data.model.ShopProductIcon
import com.example.data.model.ShopkeeperSpec
import com.example.data.model.ShoppingReceipt
import com.example.data.model.computeCartPricing
import com.example.data.model.dailyStockLimitForProduct
import com.example.data.model.effectiveUnitShopPrice
import com.example.data.model.isEveningFreshnessDiscount
import com.example.data.model.nextLoyaltyThreshold
import com.example.data.model.shopkeeperLoyaltyTier
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentWarm
import com.example.ui.theme.SurfaceWhite
import com.example.ui.world.parseHexColor

private val BakkalEmerald = Color(0xFF2E8B57)
private val BakkalGoldBag = Color(0xFFD4882A)

@Composable
fun BakkalShopSheet(
    shop: ActiveBakkalShop,
    playerMoney: Long,
    loyaltyPoints: Int = 0,
    minuteOfDay: Int = 600,
    purchasedTodayCounts: Map<String, Int> = emptyMap(),
    cartQuantities: Map<String, Int> = emptyMap(),
    lastReceipt: ShoppingReceipt? = null,
    onClose: () -> Unit,
    onBuyConsume: (ShopProduct) -> Unit,
    onAddToCart: (ShopProduct) -> Unit,
    onRemoveFromCart: (ShopProduct) -> Unit,
    onCheckoutCart: (CheckoutPaymentMethod) -> Unit,
    onClearReceipt: () -> Unit = {}
) {
    BackHandler { onClose() }
    val tier = shopkeeperLoyaltyTier(loyaltyPoints)
    val discountPct = tier.discountPct
    val keeper = shop.shopkeeper
    val veresiyeUnlocked = keeper != null && loyaltyPoints >= 3
    val eveningActive = isEveningFreshnessDiscount(minuteOfDay)
    var selectedPayment by remember(veresiyeUnlocked) { mutableStateOf(CheckoutPaymentMethod.CASH) }

    val cartItems = remember(shop.products, cartQuantities) {
        shop.products.mapNotNull { prod ->
            val q = cartQuantities[prod.id] ?: 0
            if (q > 0) CartLineItem(prod, q) else null
        }
    }
    val cartSummary = remember(cartItems, discountPct, minuteOfDay) {
        computeCartPricing(cartItems, discountPct, minuteOfDay)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.54f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 22.dp,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(max = 690.dp)
                .testTag("bakkal_shop_sheet_${shop.shopId}")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BakkalEmerald)
                    ) {
                        Icon(
                            imageVector = if (lastReceipt != null) Icons.Rounded.ReceiptLong else Icons.Rounded.ShoppingBasket,
                            contentDescription = shop.title,
                            tint = SurfaceWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shop.title,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ParchmentLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val keeperSuffix = if (keeper != null) " · ${keeper.name}" else ""
                        Text(
                            text = "${shop.districtLabel}$keeperSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_bakkal_shop_sheet")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Bakkal tezgâhını kapat",
                            tint = ParchmentLight
                        )
                    }
                }

                // Printed Receipt Screen if checkout just completed
                if (lastReceipt != null) {
                    ShoppingReceiptCard(
                        receipt = lastReceipt,
                        onContinueShopping = onClearReceipt,
                        onCarryOut = onClose
                    )
                    return@Column
                }

                // Loyalty, Evening Freshness & Balance Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        if (keeper != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (discountPct > 0) BakkalEmerald.copy(alpha = 0.16f) else SurfaceWhite,
                                border = BorderStroke(1.dp, if (discountPct > 0) BakkalEmerald else ParchmentBorder)
                            ) {
                                Text(
                                    text = if (discountPct > 0) "${tier.label} · %$discountPct" else tier.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (discountPct > 0) BakkalEmerald else InkNavy,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (eveningActive) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = BakkalGoldBag.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, BakkalGoldBag)
                            ) {
                                Text(
                                    text = "Akşam Tazelik -%15",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavyDeep,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder)
                    ) {
                        Text(
                            text = "Bakiye: $playerMoney ₺",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shop.products, key = { it.id }) { product ->
                        val maxStock = dailyStockLimitForProduct(product, shop.shopId)
                        val boughtToday = purchasedTodayCounts[product.id] ?: 0
                        val inCart = cartQuantities[product.id] ?: 0
                        val remainingStock = (maxStock - boughtToday - inCart).coerceAtLeast(0)
                        val effectivePrice = effectiveUnitShopPrice(
                            basePrice = product.price,
                            loyaltyDiscountPct = discountPct,
                            minuteOfDay = minuteOfDay,
                            productIcon = product.icon
                        )
                        val canAffordSingle = playerMoney >= effectivePrice
                        BakkalProductCard(
                            product = product,
                            effectivePrice = effectivePrice,
                            originalPrice = product.price,
                            remainingStock = remainingStock,
                            cartQty = inCart,
                            canAfford = canAffordSingle,
                            onBuyConsume = { onBuyConsume(product) },
                            onAddToCart = { onAddToCart(product) },
                            onRemoveFromCart = { onRemoveFromCart(product) }
                        )
                    }
                }

                // Cart Checkout Footer
                if (cartSummary.itemCount > 0) {
                    Surface(
                        color = SurfaceWhite,
                        border = BorderStroke(1.2.dp, BrassGold),
                        shadowElevation = 10.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sepet (${cartSummary.itemCount} ürün)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavy
                                )
                                val savedTotal = cartSummary.loyaltyDiscountAmount + cartSummary.eveningDiscountAmount
                                Text(
                                    text = if (savedTotal > 0) {
                                        "Toplam: ${cartSummary.totalToPay} ₺ (-$savedTotal ₺ indirim)"
                                    } else {
                                        "Toplam: ${cartSummary.totalToPay} ₺"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BakkalEmerald
                                )
                            }

                            // Payment method chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val options = buildList {
                                    add(CheckoutPaymentMethod.CASH)
                                    add(CheckoutPaymentMethod.CARD)
                                    if (veresiyeUnlocked) add(CheckoutPaymentMethod.VERESIYE)
                                }
                                options.forEach { method ->
                                    val icon = when (method) {
                                        CheckoutPaymentMethod.CASH -> Icons.Rounded.Payments
                                        CheckoutPaymentMethod.CARD -> Icons.Rounded.CreditCard
                                        CheckoutPaymentMethod.VERESIYE -> Icons.Rounded.ReceiptLong
                                    }
                                    FilterChip(
                                        selected = selectedPayment == method,
                                        onClick = { selectedPayment = method },
                                        leadingIcon = {
                                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        label = {
                                            Text(method.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = InkNavy,
                                            selectedLabelColor = ParchmentLight,
                                            selectedLeadingIconColor = BrassGold
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("payment_method_${method.name.lowercase()}")
                                    )
                                }
                            }

                            val canCheckout = when (selectedPayment) {
                                CheckoutPaymentMethod.VERESIYE -> veresiyeUnlocked && cartSummary.totalToPay <= 180L
                                else -> playerMoney >= cartSummary.totalToPay
                            }
                            Button(
                                onClick = { onCheckoutCart(selectedPayment) },
                                enabled = canCheckout,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedPayment == CheckoutPaymentMethod.VERESIYE) BakkalGoldBag else BakkalEmerald,
                                    contentColor = SurfaceWhite
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("bakkal_checkout_cart_button")
                            ) {
                                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                val actionTitle = when {
                                    selectedPayment == CheckoutPaymentMethod.VERESIYE && cartSummary.totalToPay > 180L ->
                                        "Veresiye limiti 180 ₺ (${cartSummary.totalToPay} ₺)"
                                    selectedPayment == CheckoutPaymentMethod.VERESIYE ->
                                        "Veresiye Defterine Yaz & Poşetle (${cartSummary.totalToPay} ₺)"
                                    !canCheckout ->
                                        "Yetersiz Bakiye (${cartSummary.totalToPay} ₺)"
                                    else ->
                                        "${selectedPayment.label} Öde & Poşetle (${cartSummary.totalToPay} ₺)"
                                }
                                Text(text = actionTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoppingReceiptCard(
    receipt: ShoppingReceipt,
    onContinueShopping: () -> Unit,
    onCarryOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp)
            .testTag("shopping_receipt_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFCF3),
            border = BorderStroke(1.2.dp, ParchmentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = receipt.shopTitle.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = InkNavy
                    )
                    Text(
                        text = receipt.timestampLabel,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
                if (receipt.shopkeeperName != null) {
                    Text(
                        text = "Kasiyer: ${receipt.shopkeeperName} · Fiş #${receipt.receiptId}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = InkMuted
                    )
                }
                HorizontalDivider(color = ParchmentBorder)
                receipt.items.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${line.quantity}x ${line.product.title}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = InkNavyDeep,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${line.product.price * line.quantity} ₺",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkNavy
                        )
                    }
                }
                HorizontalDivider(color = ParchmentBorder)
                if (receipt.totalDiscount > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (receipt.eveningDiscountApplied) "Müdavim + Akşam İnd." else "Müdavim İndirimi",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = BakkalEmerald
                        )
                        Text(
                            text = "-${receipt.totalDiscount} ₺",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BakkalEmerald
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TOPLAM (${receipt.paymentMethod.label})",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = InkNavy
                    )
                    Text(
                        text = "${receipt.totalPaid} ₺",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = InkNavy
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BakkalEmerald.copy(alpha = 0.12f),
            border = BorderStroke(1.dp, BakkalEmerald.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Poşetin hazırlandı! Karakterin şimdi elinde poşetle yürüyebilir; evde dolaba koyduğunda +Huzur kazanırsın.",
                fontSize = 12.sp,
                color = InkNavyDeep,
                modifier = Modifier.padding(12.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onContinueShopping,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, InkNavy),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("receipt_continue_shopping")
            ) {
                Text("Başka Ürün Al", fontWeight = FontWeight.SemiBold, color = InkNavy)
            }
            Button(
                onClick = onCarryOut,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BakkalEmerald, contentColor = SurfaceWhite),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("receipt_carry_bag_done")
            ) {
                Text("Poşeti Al", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BakkalProductCard(
    product: ShopProduct,
    effectivePrice: Long,
    originalPrice: Long,
    remainingStock: Int,
    cartQty: Int,
    canAfford: Boolean,
    onBuyConsume: () -> Unit,
    onAddToCart: () -> Unit,
    onRemoveFromCart: () -> Unit
) {
    val hasConsumeEffect = product.hungerGain > 0 || product.energyGain > 0 || product.funGain > 0 || product.inspirationGain > 0
    val iconColor = if (product.icon == ShopProductIcon.SPECIALTY) BrassGold else BakkalEmerald

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, if (cartQty > 0) BakkalEmerald else ParchmentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bakkal_product_${product.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconColor.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = productIconFor(product.icon),
                        contentDescription = product.title,
                        tint = if (product.icon == ShopProductIcon.SPECIALTY) Color(0xFF9B6816) else BakkalEmerald,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = product.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ParchmentWarm,
                        border = BorderStroke(1.dp, ParchmentBorder)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            if (effectivePrice < originalPrice) {
                                Text(
                                    text = "$originalPrice ₺",
                                    fontSize = 10.sp,
                                    color = InkMuted,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }
                            Text(
                                text = "$effectivePrice ₺",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (effectivePrice < originalPrice) BakkalEmerald else InkNavyDeep
                            )
                        }
                    }
                    Text(
                        text = if (remainingStock > 0) "Stok: $remainingStock" else "Tükendi",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (remainingStock > 0) InkMuted else Color(0xFFA84A35)
                    )
                }
            }

            // Stat pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (product.hungerGain > 0) StatGainChip("+${product.hungerGain} Açlık", Color(0xFFCC6B34))
                if (product.energyGain > 0) StatGainChip("+${product.energyGain} Enerji", BakkalEmerald)
                if (product.inspirationGain > 0) StatGainChip("+${product.inspirationGain} İlham", Color(0xFF2F6E7E))
                if (product.funGain > 0) StatGainChip("+${product.funGain} Eğlence", Color(0xFF9B59B6))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasConsumeEffect) {
                    OutlinedButton(
                        onClick = onBuyConsume,
                        enabled = canAfford && (remainingStock > 0 || cartQty > 0),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, if (canAfford) BakkalEmerald else ParchmentBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bakkal_buy_consume_${product.id}")
                    ) {
                        Text(
                            text = "Hemen Tüket",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canAfford) BakkalEmerald else InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Cart Quantity Stepper
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (cartQty > 0) BakkalEmerald.copy(alpha = 0.12f) else ParchmentWarm,
                    border = BorderStroke(1.dp, if (cartQty > 0) BakkalEmerald else ParchmentBorder),
                    modifier = if (hasConsumeEffect) Modifier else Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onRemoveFromCart,
                            enabled = cartQty > 0,
                            modifier = Modifier.testTag("bakkal_cart_remove_${product.id}")
                        ) {
                            Icon(
                                Icons.Rounded.Remove,
                                contentDescription = "${product.title} sepetten azalt",
                                tint = if (cartQty > 0) InkNavy else InkMuted
                            )
                        }
                        Text(
                            text = if (cartQty > 0) "$cartQty Sepette" else "Sepete Ekle",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (cartQty > 0) BakkalEmerald else InkNavy,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = onAddToCart,
                            enabled = remainingStock > 0,
                            modifier = Modifier.testTag("bakkal_cart_add_${product.id}")
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "${product.title} sepete ekle",
                                tint = if (remainingStock > 0) BakkalEmerald else InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShopkeeperCard(
    shopkeeper: ShopkeeperSpec,
    loyaltyPoints: Int,
    treatClaimed: Boolean,
    onClose: () -> Unit,
    onOpenCounter: () -> Unit,
    onChat: () -> Unit,
    onClaimTreat: () -> Unit
) {
    BackHandler { onClose() }
    val tier = shopkeeperLoyaltyTier(loyaltyPoints)
    val nextThreshold = nextLoyaltyThreshold(loyaltyPoints)
    val progress = if (nextThreshold != null) {
        ((loyaltyPoints - tier.minPoints).toFloat() / (nextThreshold - tier.minPoints).coerceAtLeast(1)).coerceIn(0f, 1f)
    } else 1f
    val treatUnlocked = loyaltyPoints >= 2 && !treatClaimed
    val apronColor = parseHexColor(shopkeeper.apronColorHex, BakkalEmerald)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = ParchmentLight,
            border = BorderStroke(1.5.dp, BrassGold),
            shadowElevation = 20.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .testTag("shopkeeper_card_${shopkeeper.id}")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(start = 18.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(apronColor)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = shopkeeper.name,
                            tint = if (shopkeeper.apronColorHex.equals("#F2EDE1", ignoreCase = true)) InkNavy else SurfaceWhite,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shopkeeper.name,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = ParchmentLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${shopkeeper.roleLabel} · ${shopkeeper.districtLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_shopkeeper_card")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Esnaf kartını kapat",
                            tint = ParchmentLight
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Loyalty progress strip
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ParchmentWarm,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Müdavimlik: ${tier.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavy
                                )
                                Text(
                                    text = if (tier.discountPct > 0) "%${tier.discountPct} indirim aktif" else "$loyaltyPoints puan",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (tier.discountPct > 0) BakkalEmerald else InkMuted
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = BakkalEmerald,
                                trackColor = ParchmentBorder.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }

                    // Warm greeting speech bubble
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "“${shopkeeper.greeting}”",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkNavy,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Button(
                        onClick = onOpenCounter,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BakkalEmerald, contentColor = SurfaceWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("shopkeeper_open_counter_button")
                    ) {
                        Icon(Icons.Rounded.ShoppingBasket, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (tier.discountPct > 0) "Tezgâha Geç (%${tier.discountPct} İndirim)" else "Tezgâha Geç (Alışveriş)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onChat,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, InkNavy),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("shopkeeper_chat_button")
                        ) {
                            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = InkNavy, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Sohbet Et", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkNavy)
                        }

                        Button(
                            onClick = onClaimTreat,
                            enabled = treatUnlocked,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassGold,
                                contentColor = InkNavyDeep,
                                disabledContainerColor = ParchmentWarm,
                                disabledContentColor = InkMuted
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("shopkeeper_treat_button")
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = when {
                                    treatClaimed -> "İkram Alındı"
                                    loyaltyPoints < 2 -> "İkram (2 Puan)"
                                    else -> "İkramı Al!"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatGainChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.13f)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ResidentInteractionCard(
    resident: FerryResidentSnapshot,
    onClose: () -> Unit,
    onGreet: () -> Unit,
    onAskTip: () -> Unit,
    onGoToShop: (String) -> Unit
) {
    BackHandler { onClose() }
    val stateColor = when (resident.shopState) {
        NpcShopState.WALKING -> Color(0xFF3B7E34)
        NpcShopState.BROWSING -> Color(0xFF2F6E7E)
        NpcShopState.SHOPPING -> BakkalEmerald
        NpcShopState.CARRYING_BAG -> BakkalGoldBag
    }
    val outfitColor = parseHexColor(resident.outfitColor, InkNavy)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.36f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = ParchmentLight,
            border = BorderStroke(1.4.dp, BrassGold),
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .testTag("resident_interaction_card_${resident.id}")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InkNavy)
                        .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(outfitColor)
                    ) {
                        Icon(
                            imageVector = if (resident.carryingBag) Icons.Rounded.ShoppingBag else Icons.Rounded.Person,
                            contentDescription = resident.name,
                            tint = SurfaceWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = resident.name,
                            fontFamily = EditorialSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = ParchmentLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = stateColor.copy(alpha = 0.92f)
                        ) {
                            Text(
                                text = resident.shopState.label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_resident_card")
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Semt sakini kartını kapat",
                            tint = ParchmentLight
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = resident.activityText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = InkNavy
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ParchmentWarm,
                        border = BorderStroke(1.dp, ParchmentBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "“${resident.tipText}”",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onGreet,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = InkNavy, contentColor = ParchmentLight),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("resident_greet_button")
                        ) {
                            Icon(Icons.Rounded.WavingHand, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Selam Ver", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onAskTip,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, BrassGold),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("resident_tip_button")
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Color(0xFF9B6816), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("İpucu Al", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkNavy)
                        }
                    }

                    val shopId = resident.currentShopId
                    val shopTitle = resident.currentShopTitle
                    if (shopId != null && shopTitle != null) {
                        Button(
                            onClick = { onGoToShop(shopId) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BakkalEmerald, contentColor = SurfaceWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("resident_visit_shop_button")
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "$shopTitle Dükkanına Git",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun productIconFor(icon: ShopProductIcon): ImageVector = when (icon) {
    ShopProductIcon.BREAD -> Icons.Rounded.BakeryDining
    ShopProductIcon.TEA -> Icons.Rounded.LocalCafe
    ShopProductIcon.MILK -> Icons.Rounded.LocalDrink
    ShopProductIcon.FRUIT -> Icons.Rounded.EmojiNature
    ShopProductIcon.SNACK -> Icons.Rounded.Fastfood
    ShopProductIcon.NOTEBOOK -> Icons.Rounded.MenuBook
    ShopProductIcon.SPECIALTY -> Icons.Rounded.Star
}
