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
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiNature
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveBakkalShop
import com.example.data.model.FerryResidentSnapshot
import com.example.data.model.NpcShopState
import com.example.data.model.ShopProduct
import com.example.data.model.ShopProductIcon
import com.example.data.model.ShopkeeperSpec
import com.example.data.model.discountedShopPrice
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
    onClose: () -> Unit,
    onBuyConsume: (ShopProduct) -> Unit,
    onBuyToBag: (ShopProduct) -> Unit,
    onBuyVeresiye: ((ShopProduct) -> Unit)? = null
) {
    BackHandler { onClose() }
    val tier = shopkeeperLoyaltyTier(loyaltyPoints)
    val discountPct = tier.discountPct
    val keeper = shop.shopkeeper
    val veresiyeUnlocked = keeper != null && loyaltyPoints >= 3 && onBuyVeresiye != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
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
                .heightIn(max = 640.dp)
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
                            imageVector = Icons.Rounded.ShoppingBasket,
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

                // Loyalty & Balance Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentWarm)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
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
                                    text = if (discountPct > 0) "${tier.label} · %$discountPct indirim" else tier.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (discountPct > 0) BakkalEmerald else InkNavy,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = shop.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = InkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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

                if (veresiyeUnlocked) {
                    Surface(
                        color = BakkalGoldBag.copy(alpha = 0.13f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${keeper!!.name}: “Bakiyen yetmezse müdavim veresiyesi deftere yazılır evladım!”",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkNavyDeep,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shop.products, key = { it.id }) { product ->
                        val effectivePrice = discountedShopPrice(product.price, discountPct)
                        val canAfford = playerMoney >= effectivePrice
                        val allowVeresiye = !canAfford && veresiyeUnlocked && effectivePrice <= 80L
                        BakkalProductCard(
                            product = product,
                            effectivePrice = effectivePrice,
                            discountPct = discountPct,
                            canAfford = canAfford,
                            allowVeresiye = allowVeresiye,
                            onBuyConsume = { onBuyConsume(product) },
                            onBuyToBag = { onBuyToBag(product) },
                            onBuyVeresiye = { onBuyVeresiye?.invoke(product) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(6.dp)) }
                }
            }
        }
    }
}

@Composable
private fun BakkalProductCard(
    product: ShopProduct,
    effectivePrice: Long,
    discountPct: Int,
    canAfford: Boolean,
    allowVeresiye: Boolean,
    onBuyConsume: () -> Unit,
    onBuyToBag: () -> Unit,
    onBuyVeresiye: () -> Unit
) {
    val hasConsumeEffect = product.hungerGain > 0 || product.energyGain > 0 || product.funGain > 0 || product.inspirationGain > 0
    val iconColor = if (product.icon == ShopProductIcon.SPECIALTY) BrassGold else BakkalEmerald

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, ParchmentBorder),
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
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ParchmentWarm,
                    border = BorderStroke(1.dp, ParchmentBorder)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        if (discountPct > 0 && effectivePrice < product.price) {
                            Text(
                                text = "${product.price} ₺",
                                fontSize = 10.sp,
                                color = InkMuted,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        Text(
                            text = "$effectivePrice ₺",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (discountPct > 0) BakkalEmerald else InkNavyDeep
                        )
                    }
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (allowVeresiye) {
                    Button(
                        onClick = onBuyVeresiye,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakkalGoldBag,
                            contentColor = SurfaceWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("bakkal_buy_veresiye_${product.id}")
                    ) {
                        Text(
                            text = "Veresiye Al (Deftere Yaz)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    if (hasConsumeEffect) {
                        Button(
                            onClick = onBuyConsume,
                            enabled = canAfford,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BakkalEmerald,
                                contentColor = SurfaceWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("bakkal_buy_consume_${product.id}")
                        ) {
                            Text(
                                text = "Al & Tüket",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onBuyToBag,
                        enabled = canAfford,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, if (canAfford) InkNavy else ParchmentBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("bakkal_buy_bag_${product.id}")
                    ) {
                        Text(
                            text = "Çantaya Al",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (canAfford) InkNavy else InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
