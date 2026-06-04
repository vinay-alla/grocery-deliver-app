package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.*
import com.example.viewmodel.QuickDropViewModel
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.ui.text.style.TextAlign

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickDropAppContent(viewModel: QuickDropViewModel) {
    val currentRole by viewModel.currentRole.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val activeOrders by viewModel.orders.collectAsState()
    
    // Manage local UI flow: User selected subview for Customer Role
    var customerSubView by remember { mutableStateOf("SCANNER") } // SCANNER or CART or TRACKING or ORACLE

    // Navigation and Scaffold Frame
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = NeonCyan
                ),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QD // LINK_ACTIVE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = NeonCyan
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Surge Alert",
                                tint = if (viewModel.surgeMultiplier.collectAsState().value > 1.0) GlitchYellow else DimText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = " SURGE: x${viewModel.surgeMultiplier.collectAsState().value}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = if (viewModel.surgeMultiplier.collectAsState().value > 1.0) GlitchYellow else DimText
                            )
                        }
                    }
                },
                actions = {
                    // Quick roll switcher dropdown for full-stack prototype simulation experience
                    var expanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.padding(end = 6.dp)) {
                        Button(
                            shape = RoundedCornerShape(2.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DarkGrayJet),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            onClick = { expanded = true }
                        ) {
                            Text(
                                text = currentRole.name,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = HotMagenta,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Role option list",
                                tint = HotMagenta,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(DarkGrayJet)
                        ) {
                            UserRole.values().forEach { role ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "LINK TO: ${role.name}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            color = if (currentRole == role) NeonCyan else LightText
                                        )
                                    },
                                    onClick = {
                                        viewModel.setRole(role)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            // Render specific bottom quick bar only for Customer role
            if (currentRole == UserRole.CUSTOMER) {
                NavigationBar(
                    containerColor = Color.Black,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val items = listOf("SCANNER", "CART", "TRACKING", "ORACLE")
                    val icons = listOf(Icons.Default.Search, Icons.Default.ShoppingCart, Icons.Default.LocationOn, Icons.Default.Chat)
                    
                    items.forEachIndexed { idx, subItem ->
                        NavigationBarItem(
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.Black,
                                unselectedIconColor = DimText,
                                selectedTextColor = NeonCyan,
                                unselectedTextColor = DimText,
                                indicatorColor = NeonCyan
                            ),
                            selected = customerSubView == subItem,
                            onClick = { customerSubView = subItem },
                            label = {
                                Text(
                                    subItem,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            icon = {
                                BadgedBox(badge = {
                                    if (subItem == "CART" && cart.isNotEmpty()) {
                                        Badge(containerColor = HotMagenta, contentColor = Color.White) {
                                            Text(cart.sumOf { it.quantity }.toString(), fontSize = 8.sp)
                                        }
                                    } else if (subItem == "TRACKING" && activeOrders.any { it.status != OrderStatus.DELIVERED }) {
                                        Badge(containerColor = PhosphorGreen)
                                    }
                                }) {
                                    Icon(
                                        imageVector = icons[idx],
                                        contentDescription = subItem,
                                        modifier = Modifier.size(20.dp).testTag("customer_nav_$subItem")
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        GridBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRole) {
                UserRole.CUSTOMER -> {
                    when (customerSubView) {
                        "SCANNER" -> CustomerShoppingView(viewModel, onGoToCart = { customerSubView = "CART" })
                        "CART" -> CustomerCartView(viewModel, onBackToShop = { customerSubView = "SCANNER" }, onOrderPlaced = { customerSubView = "TRACKING" })
                        "TRACKING" -> CustomerTrackingView(viewModel)
                        "ORACLE" -> GeminiOracleView(viewModel)
                    }
                }
                UserRole.RIDER -> DeliveryPartnerView(viewModel)
                UserRole.MERCHANT -> MerchantDashboardView(viewModel)
                UserRole.ADMIN -> OverlordAdminView(viewModel)
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 1. CUSTOMER SHOPPING VIEW (Combined Food & 5-Min Groceries)
// ----------------------------------------------------------------------------
@Composable
fun CustomerShoppingView(viewModel: QuickDropViewModel, onGoToCart: () -> Unit) {
    val groceryList by viewModel.groceryInventory.collectAsState()
    val restaurants by viewModel.restaurants.collectAsState()
    val surge by viewModel.surgeMultiplier.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryTab by remember { mutableStateOf("ALL") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Sophisticated Dark Top Navigation Mock Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateBlack)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "HOME",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandOrange,
                            letterSpacing = 1.5.sp
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Caret Location",
                            tint = LightText.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = "24th Cross, HSR Layout, Sector 7",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LightText.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Luxurious gradient user profile bubble
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrandOrange, Color(0xFFF43F5E))
                            )
                        )
                )
            }
        }

        // Material 3 Styled Active Search Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.SansSerif, color = LightText, fontSize = 14.sp),
                placeholder = { Text("Search 'Milk', 'Pizza', or cold groceries...", color = LightText.copy(alpha = 0.4f), fontFamily = FontFamily.SansSerif, fontSize = 13.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_field"),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "search icon", tint = LightText.copy(alpha = 0.4f), modifier = Modifier.size(20.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "clear search",
                            tint = LightText.copy(alpha = 0.4f),
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.White.copy(alpha = 0.12f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                    focusedContainerColor = DarkJetCard,
                    unfocusedContainerColor = DarkJetCard
                ),
                shape = RoundedCornerShape(16.dp),
                maxLines = 1
            )
        }

        // Elegant Mode Service Switcher (Capsule switch)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkJetCard, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val modes = listOf(
                    "ALL" to "All Sectors",
                    "5-MIN GROCERIES" to "Grocery Mode",
                    "FOOD CORPS" to "Food Delivery"
                )
                modes.forEach { (key, label) ->
                    val isSelected = selectedCategoryTab == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) BrandOrange else Color.Transparent)
                            .clickable { selectedCategoryTab = key }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else LightText.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // Premium Promo Banner Card (QuickDrop One)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkJetCard, DeepCarbon)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
        ) {
            // Background ambient glows
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(BrandOrange.copy(alpha = 0.15f), Color.Transparent),
                                radius = size.width * 0.40f
                            ),
                            radius = size.width * 0.40f,
                            center = Offset(size.width * 0.9f, size.height * 1.1f)
                        )
                    }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.3f)) {
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "QUICKDROP ONE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LightText.copy(alpha = 0.82f),
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Get Free Delivery",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandOrange
                    )
                    Text(
                        text = "on all your orders securely",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = LightText.copy(alpha = 0.8f)
                    )
                }

                // Small stylized decoration
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(BrandOrange.copy(alpha = 0.85f))
                    )
                }
            }
        }

        // Shop by Category Grid Row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shop by Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightText
                )
                Text(
                    text = "See all",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandOrange,
                    modifier = Modifier.clickable { searchQuery = "" }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val categories = listOf(
                    Triple("Fruits", "Fruits & Veg", GreenAccent),
                    Triple("Dairy", "Dairy & Bread", GoldAccent),
                    Triple("Meat", "Meat & Fish", BrandOrange),
                    Triple("Beverage", "Beverages", BlueAccent)
                )

                categories.forEach { (searchStr, label, accent) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { searchQuery = searchStr },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkJetCard)
                                .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.12f))
                                    .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = LightText.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Left-right layout for main product segments
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {

        // ----------------- GROCERY MODULE -----------------
        if (selectedCategoryTab == "ALL" || selectedCategoryTab == "5-MIN GROCERIES") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    ">> 5-MINUTE INSTANT DARKSTORE COLD CHAIN",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = NeonCyan,
                    fontWeight = FontWeight.Black
                )
                StatusPill("ULTRABLAST", PhosphorGreen)
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Filter groceries
            val filteredGroceries = groceryList.filter {
                (searchQuery.isEmpty() || it.name.lowercase().contains(searchQuery.lowercase()) || it.category.lowercase().contains(searchQuery.lowercase()))
            }

            if (filteredGroceries.isEmpty()) {
                Text(
                    "NO INVENTORY DETECTED IN THIS GRID SECTOR.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = DimText,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                // Render custom product cards
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredGroceries.forEach { item ->
                        val isOutOfStock = item.stockCount <= 0
                        CyberCard(
                            borderColor = if (isOutOfStock) DarkGrayJet else NeonCyan,
                            glowColor = if (isOutOfStock) Color.DarkGray else HotMagenta
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.name,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 14.sp,
                                        color = if (isOutOfStock) DimText else LightText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.desc,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = DimText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "CR$: ${(item.price * surge).format()}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 13.sp,
                                            color = if (isOutOfStock) DimText else PhosphorGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = "STOCK: ${if (isOutOfStock) "DEFICIT" else "${item.stockCount} UNITS"}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            color = if (isOutOfStock) HotMagenta else DimText
                                        )
                                    }
                                }

                                if (!isOutOfStock) {
                                    NeonButton(
                                        text = "LOAD_CART",
                                        onClick = { viewModel.addItemToCart(item.id, isGrocery = true) },
                                        isPrimary = true,
                                        testTag = "add_grocery_${item.id}"
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .border(1.dp, HotMagenta)
                                            .padding(6.dp)
                                            .background(Color.Black)
                                    ) {
                                        Text(
                                            "DEPLETED",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            color = HotMagenta
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ----------------- RESTAURANTS / FOOD MODULE -----------------
        if (selectedCategoryTab == "ALL" || selectedCategoryTab == "FOOD CORPS") {
            Text(
                ">> SYNTH-MEALS & COMMERCIAL SECTOR FOOD CORPS",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = HotMagenta,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val filteredRestaurants = restaurants.filter { rest ->
                rest.name.lowercase().contains(searchQuery.lowercase()) ||
                rest.cuisine.lowercase().contains(searchQuery.lowercase()) ||
                rest.menu.any { it.name.lowercase().contains(searchQuery.lowercase()) }
            }

            if (filteredRestaurants.isEmpty()) {
                Text(
                    "CONDUIT EMPTY. NO RESTAURANT ALIGNED TO THE SEARCH PATTERN.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = DimText
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    filteredRestaurants.forEach { rest ->
                        CyberCard(borderColor = HotMagenta, glowColor = NeonCyan) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = rest.name,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 15.sp,
                                        color = LightText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = rest.cuisine,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = DimText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.Star, "rating", tint = GlitchYellow, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = " ${rest.rating} | CLOCK: ${rest.deliveryTimeMin}m",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            color = GlitchYellow
                                        )
                                    }
                                }
                                rest.promoLabel?.let { label ->
                                    StatusPill(label, PhosphorGreen)
                                }
                            }

                            Divider(color = DarkGrayJet, modifier = Modifier.padding(vertical = 8.dp))

                            Text(
                                text = "TERMINAL ACCESS MENU //",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // List menu items
                            rest.menu.forEach { meal ->
                                val isOnline = meal.isAvailable
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(Color.Black.copy(alpha = 0.4f))
                                        .padding(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${meal.name} ${if (!isOnline) "[HALTED]" else ""}",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp,
                                                color = if (isOnline) LightText else DimText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "CR$: ${(meal.price * surge).format()}",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 10.sp,
                                                color = if (isOnline) PhosphorGreen else DimText
                                            )
                                        }
                                        if (isOnline) {
                                            NeonButton(
                                                text = "+ INTEGRATE",
                                                onClick = { viewModel.addItemToCart(meal.id, isGrocery = false) },
                                                isPrimary = false,
                                                testTag = "add_food_${meal.id}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}

// ----------------------------------------------------------------------------
// 2. CUSTOMER CART / CHECKOUT VIEW
// ----------------------------------------------------------------------------
@Composable
fun CustomerCartView(
    viewModel: QuickDropViewModel,
    onBackToShop: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val cart by viewModel.cart.collectAsState()
    val surge by viewModel.surgeMultiplier.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        GlitchHeader("QD // SHUTTLE CART", "TERMINAL TRANSACTION CLEARANCE")

        Spacer(modifier = Modifier.height(16.dp))

        if (cart.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Empty",
                        tint = DimText,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "SYSTEM CART CONDUIT EMPTY. NO PACKAGES DETECTED.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = DimText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    NeonButton("SCAN GRID SECTORS", onClick = onBackToShop)
                }
            }
        } else {
            // Cart lists
            LazyColumn(modifier = Modifier.weight(1f)) {
                item {
                    Text(
                        "// QUEUED LOADS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                items(cart) { item ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(ObsidianCard)
                            .border(1.dp, NeonCyan)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = LightText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "UNIT: CR$ ${item.price.format()} | NET: CR$ ${(item.price * item.quantity).format()}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = DimText
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .border(1.dp, HotMagenta)
                                        .clickable { viewModel.removeItemFromCart(item.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Remove, "Remove", tint = HotMagenta, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = item.quantity.toString(),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = NeonCyan
                                )
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .border(1.dp, NeonCyan)
                                        .clickable { viewModel.addItemToCart(item.id, item.isGrocery) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, "Add", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Order options, coupon setup, pricing breakdown
                    val rawCost = cart.sumOf { it.price * it.quantity }
                    val surgeCost = rawCost * (surge - 1.0)
                    val baseDispatchGas = 5.0
                    val finalDispatchPay = (rawCost * surge) + baseDispatchGas

                    CyberCard(borderColor = HotMagenta) {
                        Text(
                            "// RECEIPT CALCULATION LINKED",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = HotMagenta,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("MANIFEST SUM:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = DimText)
                            Text("CR$ ${rawCost.format()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = LightText)
                        }
                        if (surgeCost > 0.0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("SURGE VOLATILITY:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = GlitchYellow)
                                Text("+CR$ ${surgeCost.format()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = GlitchYellow)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ROUTING DISPATCH CHARGE:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = DimText)
                            Text("CR$ ${baseDispatchGas.format()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = LightText)
                        }
                        Divider(color = DarkGrayJet, modifier = Modifier.padding(vertical = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("TOTAL CONDUIT PAY:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                            Text("CR$ ${finalDispatchPay.format()}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Checkout trigger action
            val targetPaymentStr = "UPI / CRED // SECURE_PORTAL_9"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeonButton(
                    text = "ABORT LOAD",
                    onClick = { viewModel.clearCart() },
                    isPrimary = false,
                    modifier = Modifier.weight(0.4f)
                )
                NeonButton(
                    text = "CONFIRM DISPATCH",
                    onClick = {
                        viewModel.checkout()
                        onOrderPlaced()
                    },
                    isPrimary = true,
                    modifier = Modifier.weight(0.6f),
                    testTag = "checkout_button"
                )
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 3. REAL-TIME MAP / ORDER TRACKING VIEW (Stylized Canvas Coordinate Radar)
// ----------------------------------------------------------------------------
@Composable
fun CustomerTrackingView(viewModel: QuickDropViewModel) {
    val orders by viewModel.orders.collectAsState()
    val rCoord by viewModel.riderCoord.collectAsState()
    val cCoord by viewModel.customerCoord.collectAsState()
    val dsCoord by viewModel.darkStoreCoord.collectAsState()
    val restCoord by viewModel.restaurantCoord.collectAsState()

    val currentActiveOrder = orders.firstOrNull { it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        GlitchHeader("LIVE TRACK COMPASS", "DRONE DISPATCH LOCATION TELEMETRY")

        Spacer(modifier = Modifier.height(16.dp))

        if (currentActiveOrder == null) {
            CyberCard(borderColor = DarkGrayJet) {
                Text(
                    "// NO ONLINE SHUTTLES ACTIVE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = DimText,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "You have no pending orders right now. Build a load and authorize dispatch from the grid console.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = DimText
                )
            }
        } else {
            // Active order status monitor
            CyberCard(borderColor = NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "DISPATCH TELEMETRY: ${currentActiveOrder.id}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = HotMagenta,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(currentActiveOrder.status.name, PhosphorGreen)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Textual distance estimate
                val dx = cCoord.x - rCoord.x
                val dy = cCoord.y - rCoord.y
                val dist = sqrt((dx*dx + dy*dy).toDouble())
                val minutesLeft = if (currentActiveOrder.status == OrderStatus.EN_ROUTE) {
                    (dist * 0.4).toInt() + 1
                } else if (currentActiveOrder.status == OrderStatus.PREPARING) {
                    12
                } else {
                    15
                }

                Text(
                    "CONDUIT LOCK: ${"%.1f".format(dist)} CO-ORD BLOCKS // ETA: $minutesLeft MINS",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = NeonCyan,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { currentActiveOrder.progressPercent },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = NeonCyan,
                    trackColor = DarkGrayJet
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Radar display
            Text(
                "// GRID VECTOR MATRIX (REPRESENTATIONAL GRID MAP)",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = PhosphorGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Stylized Compass Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(Color.Black)
                    .border(2.dp, PhosphorGreen)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Drawing radar concentric circles
                    drawCircle(Color(0xFF112211), radius = w * 0.4f, style = Stroke(width = 1f))
                    drawCircle(Color(0xFF112211), radius = w * 0.2f, style = Stroke(width = 1f))
                    
                    // Crosshairs
                    drawLine(Color(0xFF112211), Offset(w * 0.1f, h / 2f), Offset(w * 0.9f, h / 2f))
                    drawLine(Color(0xFF112211), Offset(w / 2f, h * 0.1f), Offset(w / 2f, h * 0.9f))

                    // Translate Grid coordinates (0..100) to Canvas pixels
                    fun translate(coord: GridCoordinate): Offset {
                        // Keep within borders with margin
                        val px = (coord.x / 100f) * (w - 80f) + 40f
                        val py = (coord.y / 100f) * (h - 80f) + 40f
                        return Offset(px, py)
                    }

                    val customerPix = translate(cCoord)
                    val dispatchPointPix = if (currentActiveOrder.isGrocery) translate(dsCoord) else translate(restCoord)
                    val riderPix = translate(rCoord)

                    // Draw Path
                    drawLine(
                        color = Color(0x3300FFFF),
                        start = dispatchPointPix,
                        end = customerPix,
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )

                    // 1. Source dot
                    drawCircle(
                        color = if (currentActiveOrder.isGrocery) NeonCyan else HotMagenta,
                        radius = 16f,
                        center = dispatchPointPix
                    )

                    // 2. Customer Destination dot
                    drawCircle(
                        color = NeonCyan,
                        radius = 18f,
                        center = customerPix
                    )

                    // 3. active Rider dot (pulsing size)
                    val pulse = 18f + (5f * sin((System.currentTimeMillis() % 1000) / 1000f * 2 * Math.PI)).toFloat()
                    drawCircle(
                        color = PhosphorGreen,
                        radius = pulse,
                        center = riderPix
                    )
                }

                // Floating Labels inside radar to explain points clearly
                Box(modifier = Modifier.fillMaxSize()) {
                    val targetSourceText = if (currentActiveOrder.isGrocery) "DARK-STORE A // WH" else "STORE KITCHEN Sector 8"
                    
                    Text(
                        text = "YOU [COORD 50,60]",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = NeonCyan,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )

                    Text(
                        text = "ACTIVE DRONE RIDER (SPEED: RAPID)",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = PhosphorGreen,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp)
                    )

                    Text(
                        text = targetSourceText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        color = HotMagenta,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp, top = 40.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // History list logs
        Text(
            "// COMPLETED GRIDS AND ARCHIVED INVOICES",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = DimText,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        orders.filter { it.status == OrderStatus.DELIVERED }.forEach { hOrder ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .border(1.dp, DarkGrayJet)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TXN LINK ID: ${hOrder.id}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = LightText, fontWeight = FontWeight.Bold)
                        Text("${hOrder.items.size} ITEMS LOADED // CLEARANCE CODE PASS", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = DimText)
                    }
                    Text("CR$ ${hOrder.totalAmount.format()}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PhosphorGreen, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 4. GEMINI ORACLE AI CHATBOT VIEW (Immersive Typewriter Console)
// ----------------------------------------------------------------------------
@Composable
fun GeminiOracleView(viewModel: QuickDropViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    var inputMsgTxt by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        GlitchHeader("GEMINI AI ORACLE", "NEURAL RECOMMENDATION MATRIX")

        Spacer(modifier = Modifier.height(10.dp))

        // Log panel showing all message transfers
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.Black)
                .border(2.dp, HotMagenta)
                .padding(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                reverseLayout = true
            ) {
                item {
                    if (isChatLoading) {
                        Text(
                            text = ">>> SEARCHING COLD-STORE RECOMMENDATION CORUDS... TRANSCEIVING...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = GlitchYellow,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
                // Reverse to list latest chats at bottom
                items(messages.asReversed()) { msg ->
                    val color = if (msg.isUser) NeonCyan else PhosphorGreen
                    val prefix = if (msg.isUser) "INTERFACER: " else "ORACLE: "
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "$prefix",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = color
                        )
                        Text(
                            text = msg.text,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = LightText,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                        Divider(color = Color(0x33FFFFFF), modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Custom stylized input channel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputMsgTxt,
                onValueChange = { inputMsgTxt = it },
                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, color = LightText),
                placeholder = { Text("Ask Oracle what to eat / search...", color = DimText, fontFamily = FontFamily.Monospace, fontSize = 11.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("oracle_input_field"),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (inputMsgTxt.isNotBlank()) {
                        viewModel.sendChatMessage(inputMsgTxt)
                        inputMsgTxt = ""
                        focusManager.clearFocus()
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HotMagenta,
                    unfocusedBorderColor = DarkGrayJet,
                    focusedContainerColor = Color.Black,
                    unfocusedContainerColor = Color.Black
                ),
                maxLines = 2
            )

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(HotMagenta.copy(alpha = 0.2f))
                    .border(2.dp, HotMagenta)
                    .clickable {
                        if (inputMsgTxt.isNotBlank()) {
                            viewModel.sendChatMessage(inputMsgTxt)
                            inputMsgTxt = ""
                            focusManager.clearFocus()
                        }
                    }
                    .testTag("oracle_send_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = HotMagenta,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                "CLEAR DRIFT CHIP",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = DimText,
                modifier = Modifier
                    .clickable { viewModel.clearChat() }
                    .padding(4.dp)
            )
        }
    }
}

// ----------------------------------------------------------------------------
// 5. DELIVERY PARTNER (RIDER APP VIEW)
// ----------------------------------------------------------------------------
@Composable
fun DeliveryPartnerView(viewModel: QuickDropViewModel) {
    val isOnline by viewModel.isRiderOnline.collectAsState()
    val earnings by viewModel.riderEarnings.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val heatmaps by viewModel.heatmaps.collectAsState()

    // Filter pending/accepted orders for dispatcher assignment
    val activeJob = orders.firstOrNull { it.status == OrderStatus.PENDING || it.status == OrderStatus.ACCEPTED_BY_STORE || it.status == OrderStatus.PREPARING || it.status == OrderStatus.EN_ROUTE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        GlitchHeader("DISPATCHER COMM-PORTAL", "RIDER CONSOLE & SYSTEM COMPENSATION LINK")

        Spacer(modifier = Modifier.height(16.dp))

        // Status Card & Earnings
        CyberCard(borderColor = PhosphorGreen, glowColor = NeonCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "DISPATCH COMPENSATION COINS",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DimText
                    )
                    Text(
                        "CR$: ${earnings.format()}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 26.sp,
                        color = PhosphorGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Online toggler
                Box(
                    modifier = Modifier
                        .clickable { viewModel.toggleRiderStatus() }
                        .border(1.dp, if (isOnline) PhosphorGreen else HotMagenta)
                        .background(if (isOnline) PhosphorGreen.copy(alpha = 0.15f) else HotMagenta.copy(alpha = 0.15f))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isOnline) "ONLINE // ACTIVE" else "DISSOCIATED",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) PhosphorGreen else HotMagenta
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Load Allocation Section
        if (!isOnline) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.Black)
                    .border(2.dp, HotMagenta),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "CONDUIT LINK CLOSED. LOG ONLINE TO RECEIVE SYSTEM ORDERS.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = HotMagenta,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (activeJob == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(Color.Black)
                    .border(1.dp, DarkGrayJet),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "SCANNING GRID FOR DRIFT DEPOSITS... ALL PATHS NOMINAL.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = PhosphorGreen,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Display alert box with accept button
            CyberCard(borderColor = NeonCyan, glowColor = HotMagenta) {
                Text(
                    "ALERT: IMMINENT PAYLOAD ROUTE ASSIGNED //",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = GlitchYellow,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("LOAD VALUE: CR$ ${activeJob.totalAmount.format()}", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = LightText, fontWeight = FontWeight.Bold)
                        Text("TYPE: ${if (activeJob.isGrocery) "5-MIN DARKSTORE CARGO" else "RESTAURANT CHEF HOT MEAL"}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = DimText)
                        Text("DEST: ${activeJob.deliveryAddress}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = DimText)
                    }
                    StatusPill(activeJob.status.name, GlitchYellow)
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (activeJob.status) {
                    OrderStatus.PENDING -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(0.4f)
                                    .border(1.dp, HotMagenta)
                                    .clickable { viewModel.updateOrderStatus(activeJob.id, OrderStatus.CANCELLED) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("REJECT", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = HotMagenta, fontWeight = FontWeight.Bold)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(0.6f)
                                    .background(PhosphorGreen.copy(alpha = 0.2f))
                                    .border(2.dp, PhosphorGreen)
                                    .clickable { viewModel.updateOrderStatus(activeJob.id, OrderStatus.ACCEPTED_BY_STORE) }
                                    .padding(vertical = 10.dp)
                                    .testTag("rider_accept_job"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("ACCEPT LOAD", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = PhosphorGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OrderStatus.ACCEPTED_BY_STORE -> {
                        Text(
                            "STATUS: STORE LINK SECURED. COMMENCING PREPARATION TRIGGER PACKET.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = DimText,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        NeonButton(
                            text = "INITIATE PREPARATION PACKET",
                            onClick = { viewModel.updateOrderStatus(activeJob.id, OrderStatus.PREPARING) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OrderStatus.PREPARING -> {
                        Text(
                            "STATUS: KITCHEN FLUIDS STABILIZING. CONDUIT TO DESPATCH READY.",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = DimText,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        NeonButton(
                            text = "MARK OUT FOR DISPATCH (EN ROUTE)",
                            onClick = { viewModel.updateOrderStatus(activeJob.id, OrderStatus.EN_ROUTE) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OrderStatus.EN_ROUTE -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black)
                                .border(1.dp, PhosphorGreen)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = ">>> SYSTEM: DRONE AUTO-DRIVING TO DEST CO-ORD (50,60). TRACK PROGRESS GRAPH ABOVE.",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = PhosphorGreen
                            )
                        }
                    }
                    else -> {}
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Heatmaps Radar view
        Text(
            "// FLUID DEMAND DENSITY ZONES",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HotMagenta,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        heatmaps.forEach { zone ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(ObsidianCard)
                    .border(1.dp, HotMagenta)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(zone.name, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = LightText, fontWeight = FontWeight.Bold)
                        Text("MULTIPLIER ENHANCED ZONE CACHE", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = DimText)
                    }
                    Box(
                        modifier = Modifier
                            .background(HotMagenta.copy(alpha = zone.demandIndex))
                            .border(1.dp, HotMagenta)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "DENSITY: ${(zone.demandIndex * 100).toInt()}%",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = LightText
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 6. MERCHANT (RESTAURANT & DARK-STORE PARTNER DASHBOARD)
// ----------------------------------------------------------------------------
@Composable
fun MerchantDashboardView(viewModel: QuickDropViewModel) {
    val restaurants by viewModel.restaurants.collectAsState()
    val groceries by viewModel.groceryInventory.collectAsState()
    val orders by viewModel.orders.collectAsState()

    var activeTab by remember { mutableStateOf("FOOD_STAFF") } // FOOD_STAFF or COLD_STOCK

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        GlitchHeader("STORE KEEPER SYSTEM", "INVENTORY COPT WRITER & RESTAURANT LOGIC")

        Spacer(modifier = Modifier.height(16.dp))

        // Total orders prep statistics, dynamic values
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(ObsidianCard)
                    .border(1.dp, NeonCyan)
                    .padding(8.dp)
            ) {
                Column {
                    Text("ACTIVE DISPATCHES", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = DimText)
                    Text("${orders.count { it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED }} LINES", fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(ObsidianCard)
                    .border(1.dp, HotMagenta)
                    .padding(8.dp)
            ) {
                Column {
                    Text("GROSS REVENUE", fontFamily = FontFamily.Monospace, fontSize = 8.sp, color = DimText)
                    val completedTotal = orders.filter { it.status == OrderStatus.DELIVERED }.sumOf { it.totalAmount }
                    Text("CR$ ${completedTotal.format()}", fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = HotMagenta, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Segment switchers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { activeTab = "FOOD_STAFF" }
                    .border(1.dp, if (activeTab == "FOOD_STAFF") NeonCyan else DarkGrayJet)
                    .background(if (activeTab == "FOOD_STAFF") NeonCyan.copy(alpha = 0.12f) else Color.Black)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("FOOD CORPORATION MENU", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = if (activeTab == "FOOD_STAFF") NeonCyan else LightText, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { activeTab = "COLD_STOCK" }
                    .border(1.dp, if (activeTab == "COLD_STOCK") HotMagenta else DarkGrayJet)
                    .background(if (activeTab == "COLD_STOCK") HotMagenta.copy(alpha = 0.12f) else Color.Black)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("GROCERY WAREHOUSE STOCK", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = if (activeTab == "COLD_STOCK") HotMagenta else LightText, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == "FOOD_STAFF") {
            Text(
                "// ACTIVE RESTAURANTS & FOOD AVAILABILITY CONDUITS",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = GlassPrimaryColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            restaurants.forEach { rest ->
                CyberCard(borderColor = NeonCyan) {
                    Text(
                        rest.name,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    rest.menu.forEach { meal ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(meal.name, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = LightText)
                                Text("COST: CR$ ${meal.price.format()}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = DimText)
                            }

                            // Stock availability toggler
                            Box(
                                modifier = Modifier
                                    .clickable { viewModel.toggleProductAvailability(meal.id) }
                                    .border(1.dp, if (meal.isAvailable) PhosphorGreen else HotMagenta)
                                    .background(if (meal.isAvailable) PhosphorGreen.copy(alpha = 0.1f) else HotMagenta.copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (meal.isAvailable) "IN ACTIVE STOCK" else "SUSPENDED",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 9.sp,
                                    color = if (meal.isAvailable) PhosphorGreen else HotMagenta
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        } else {
            Text(
                "// 5-MIN DARKSTORE COLD CHAIN STOCK UNITS",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = GlassSecondaryColor,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            groceries.forEach { item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(ObsidianCard)
                        .border(1.dp, HotMagenta)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(item.name, fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = LightText, fontWeight = FontWeight.Bold)
                            Text("CATEGORY: ${item.category}", fontFamily = FontFamily.Monospace, fontSize = 9.sp, color = DimText)
                        }

                        // Stock editor buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "decrease stock",
                                tint = HotMagenta,
                                modifier = Modifier
                                    .size(24.dp)
                                    .border(1.dp, HotMagenta)
                                    .clickable { viewModel.updateGroceryStock(item.id, (item.stockCount - 5).coerceAtLeast(0)) }
                                    .padding(4.dp)
                            )
                            Text(
                                text = "${item.stockCount} U",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                color = if (item.stockCount < 10) GlitchYellow else PhosphorGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "increase stock",
                                tint = NeonCyan,
                                modifier = Modifier
                                    .size(24.dp)
                                    .border(1.dp, NeonCyan)
                                    .clickable { viewModel.updateGroceryStock(item.id, item.stockCount + 5) }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// 7. OVERLORD ADMIN (THE MAIN SYSTEM ADMINISTRATIVE PANEL)
// ----------------------------------------------------------------------------
@Composable
fun OverlordAdminView(viewModel: QuickDropViewModel) {
    val orders by viewModel.orders.collectAsState()
    val surgeMultiplier by viewModel.surgeMultiplier.collectAsState()
    val commission by viewModel.commissionRate.collectAsState()
    val fraudAlert by viewModel.fraudAlertEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        GlitchHeader("OVERLORD MASTER CONTROL", "SYSTEM LEVEL GRID ARBITER")

        Spacer(modifier = Modifier.height(16.dp))

        // System state analytical overview
        CyberCard(borderColor = GlitchYellow) {
            Text(
                "SYSTEM INTEGRITY METRICS // ONLINE",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = GlitchYellow,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TOTAL ENTRANTS CO-ORD PLACED:", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = DimText)
                Text("${orders.size} TRANSMISSIONS", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = LightText, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("CURRENT INTEGRATION EFFICIENCY:", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = DimText)
                Text("99.98% OPTIMIZED", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PhosphorGreen, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 1. SURGE MULTIPLIER REGULATOR (DYNAMIC SURGE SLIDER)
        Text(
            "// DYNAMIC DISPATCH MULTIPLIER (SURGE REGULATOR)",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HotMagenta,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        CyberCard(borderColor = HotMagenta) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE RATE: x$surgeMultiplier",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = if (surgeMultiplier > 1.0) GlitchYellow else NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(if (surgeMultiplier > 1.5) "VOLATILITY HIGH" else "NOMINAL", if (surgeMultiplier > 1.5) GlitchYellow else PhosphorGreen)
            }
            
            Slider(
                value = surgeMultiplier.toFloat(),
                onValueChange = { viewModel.setSurgeMultiplier(it.toDouble()) },
                valueRange = 1.0f..3.0f,
                steps = 19, // 0.1 intervals
                colors = SliderDefaults.colors(
                    thumbColor = HotMagenta,
                    activeTrackColor = HotMagenta,
                    inactiveTrackColor = DarkGrayJet
                ),
                modifier = Modifier.testTag("surge_slider")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2. SYSTEM COMMISSION RATE SLIDER
        Text(
            "// COMMISSION RATE ARBITRATION (%)",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = NeonCyan,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        CyberCard(borderColor = NeonCyan) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RATE: $commission%",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Slider(
                value = commission.toFloat(),
                onValueChange = { viewModel.setCommissionRate(it.toInt()) },
                valueRange = 5.0f..30.0f,
                steps = 25,
                colors = SliderDefaults.colors(
                    thumbColor = NeonCyan,
                    activeTrackColor = NeonCyan,
                    inactiveTrackColor = DarkGrayJet
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. FRAUD ACTION & ALARMS
        Text(
            "// PROACTIVE FRAUD DETECTION TRIGGERS",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = GlitchYellow,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ObsidianCard)
                .border(2.dp, if (fraudAlert) GlitchYellow else DarkGrayJet)
                .clickable { viewModel.toggleFraudAlert() }
                .padding(14.dp)
                .testTag("admin_fraud_toggle")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AUTOMATED ANOMALY SHIELD",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = if (fraudAlert) GlitchYellow else LightText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Flags high velocity requests or strange addresses instantly.",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = DimText
                    )
                }

                Box(
                    modifier = Modifier
                        .border(1.dp, if (fraudAlert) GlitchYellow else DimText)
                        .background(if (fraudAlert) GlitchYellow.copy(alpha = 0.15f) else Color.Transparent)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (fraudAlert) "ARMOURED" else "INERT",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = if (fraudAlert) GlitchYellow else DimText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// UTILITIES EXTENSION
// ----------------------------------------------------------------------------
private val GlassPrimaryColor = NeonCyan
private val GlassSecondaryColor = HotMagenta

fun Double.format() = "%.2f".format(this)
