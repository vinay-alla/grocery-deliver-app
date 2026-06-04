package com.example.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import com.example.network.GeminiService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class QuickDropViewModel : ViewModel() {

    // Roles and Admin settings
    private val _currentRole = MutableStateFlow(UserRole.CUSTOMER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _surgeMultiplier = MutableStateFlow(1.0)
    val surgeMultiplier: StateFlow<Double> = _surgeMultiplier.asStateFlow()

    private val _commissionRate = MutableStateFlow(12) // 12% default comission
    val commissionRate: StateFlow<Int> = _commissionRate.asStateFlow()

    private val _fraudAlertEnabled = MutableStateFlow(false)
    val fraudAlertEnabled: StateFlow<Boolean> = _fraudAlertEnabled.asStateFlow()

    // Grocery Catalog
    private val _groceryInventory = MutableStateFlow<List<GroceryItem>>(emptyList())
    val groceryInventory: StateFlow<List<GroceryItem>> = _groceryInventory.asStateFlow()

    // Restaurant Catalog
    private val _restaurants = MutableStateFlow<List<Restaurant>>(emptyList())
    val restaurants: StateFlow<List<Restaurant>> = _restaurants.asStateFlow()

    // Cart and Active Selection
    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    // Active Orders
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    // Map/Simulation coordinates
    private val _customerCoord = MutableStateFlow(GridCoordinate(50f, 60f))
    val customerCoord = _customerCoord.asStateFlow()

    private val _darkStoreCoord = MutableStateFlow(GridCoordinate(25f, 25f))
    val darkStoreCoord = _darkStoreCoord.asStateFlow()

    private val _restaurantCoord = MutableStateFlow(GridCoordinate(75f, 30f))
    val restaurantCoord = _restaurantCoord.asStateFlow()

    private val _riderCoord = MutableStateFlow(GridCoordinate(25f, 25f))
    val riderCoord = _riderCoord.asStateFlow()

    // Rider earnings & offline/online status
    private val _isRiderOnline = MutableStateFlow(true)
    val isRiderOnline = _isRiderOnline.asStateFlow()

    private val _riderEarnings = MutableStateFlow(128.50)
    val riderEarnings = _riderEarnings.asStateFlow()

    // Heatmaps for Rider view
    private val _heatmaps = MutableStateFlow<List<HeatZone>>(emptyList())
    val heatmaps = _heatmaps.asStateFlow()

    // Chat logs
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    // Delivery tracking timer job
    private var trackingJob: Job? = null

    init {
        loadMockCatalog()
        setupHeatmaps()
        // Welcome message from Gemini Oracle
        _chatMessages.value = listOf(
            ChatMessage("welcome", "QUICKDROP CHIP INTEGRATED. SYSTEM INGESTION COMPLETE. SPECIFY FOOD OR GROCERY QUERY. ORACLE ONLINE.", false, true)
        )
    }

    private fun loadMockCatalog() {
        // Groceries Catalog
        _groceryInventory.value = listOf(
            GroceryItem("g1", "CYBER-APPLE", "Bio-hacked ultra crisp red apple with juicy flavor", 4.5, "Synthesized Fruits", 45),
            GroceryItem("g2", "ORGANIC REPLICATED CHERRIES", "Infused with standard sugar, non-synthetic feel", 8.0, "Synthesized Fruits", 12),
            GroceryItem("g3", "NUCLEO-MILK", "High calcium, shelf stable for 45 years. Hot-fused.", 3.0, "Cyber-Dairy", 8),
            GroceryItem("g4", "QUANTUM-BUTTER", "Solidified lipid foam, melts in double time", 5.5, "Cyber-Dairy", 19),
            GroceryItem("g5", "STRAWBERRY METHANE CHIPS", "Nitrogen cooled spicy chips, crunch triggers warning", 2.5, "Nano-Snacks", 99),
            GroceryItem("g6", "HYPER-DENSITY COFFEE PODS", "Pure caffeine crystal slurry. Warning: do not sleep.", 6.0, "Nano-Snacks", 40),
            GroceryItem("g7", "STIM-PACK NITRO RECOVERY", "Legally permitted energy supplement, high taurine", 7.0, "Chem-Permit", 60),
            GroceryItem("g8", "GLITCH-SODA MAGENTA", "Hot-fizzed soda that makes tongue glow", 2.2, "Chem-Permit", 0) // Out of stock
        )

        // Restaurants
        _restaurants.value = listOf(
            Restaurant(
                "r1", "NEO-TOKYO CYBER RAMEN", "Synth Broths & Glitch-Noodles", 4.8, 14, 1.0,
                listOf(
                    FoodItem("f1", "SHOYU REPLICANT RAMEN", "Authentic synthetic shoyu broth, pork substitute slice", 12.0, "Cyber-Ramen", 4.9, 12, ""),
                    FoodItem("f2", "SPICY SICHUAN SEAR", "Hot chili oil overlay, instant mouth-tear warning", 14.5, "Cyber-Ramen", 4.7, 10, "")
                ),
                "", "FREE OVERCHARGE DELIVERY"
            ),
            Restaurant(
                "r2", "THE HYPER-DENSITY BURGER CONDUIT", "Megabyte Meals & Heavy Grease", 4.5, 18, 1.0,
                listOf(
                    FoodItem("f3", "NEO-SALSA PULSE BURGER", "Hot magenta jalapeño paste, raw protein slab", 11.0, "Synth-Burger", 4.6, 11, ""),
                    FoodItem("f4", "GRID-CRASH FRY BASKET", "Cyan ketchup drizzle on high-frequency fries", 5.0, "Quantum-Fries", 4.3, 7, "")
                ),
                "", "SURGE WAIVED"
            ),
            Restaurant(
                "r3", "SYNTHETIC PIZZA SECTOR 9", "Glow-cheese and Pepperoni blocks", 4.2, 22, 1.0,
                listOf(
                    FoodItem("f5", "MEGABYTE DOUBLE CHEESE", "Phosphor mozzarella, high melt point", 16.0, "Pizzas", 4.2, 15, "")
                ),
                ""
            )
        )
    }

    private fun setupHeatmaps() {
        _heatmaps.value = listOf(
            HeatZone("Sector 3 (High Demand)", 0.9f, 40f, 30f),
            HeatZone("Downtown Transit Hub", 0.7f, 65f, 45f),
            HeatZone("Dark-Store Conduit A", 0.5f, 25f, 25f)
        )
    }

    fun setRole(role: UserRole) {
        _currentRole.value = role
    }

    fun setSurgeMultiplier(multiplier: Double) {
        _surgeMultiplier.value = ("%.1f".format(multiplier)).toDouble()
    }

    fun setCommissionRate(rate: Int) {
        _commissionRate.value = rate
    }

    fun toggleFraudAlert() {
        _fraudAlertEnabled.value = !_fraudAlertEnabled.value
    }

    fun toggleRiderStatus() {
        _isRiderOnline.value = !_isRiderOnline.value
    }

    // --- Cart Actions ---
    fun addItemToCart(itemId: String, isGrocery: Boolean, customizations: List<String> = emptyList()) {
        val currentCart = _cart.value.toMutableList()
        val existing = currentCart.find { it.id == itemId }

        if (existing != null) {
            val idx = currentCart.indexOf(existing)
            currentCart[idx] = existing.copy(quantity = existing.quantity + 1)
        } else {
            val item = if (isGrocery) {
                val g = _groceryInventory.value.find { it.id == itemId }
                g?.let { CartItem(it.id, it.name, it.price, 1, true) }
            } else {
                var foundFood: FoodItem? = null
                for (rest in _restaurants.value) {
                    val f = rest.menu.find { it.id == itemId }
                    if (f != null) {
                        foundFood = f
                        break
                    }
                }
                foundFood?.let { CartItem(it.id, it.name, it.price, 1, false, customizations) }
            }

            if (item != null) {
                currentCart.add(item)
            }
        }
        _cart.value = currentCart
    }

    fun removeItemFromCart(itemId: String) {
        val currentCart = _cart.value.toMutableList()
        val existing = currentCart.find { it.id == itemId } ?: return

        if (existing.quantity > 1) {
            val idx = currentCart.indexOf(existing)
            currentCart[idx] = existing.copy(quantity = existing.quantity - 1)
        } else {
            currentCart.remove(existing)
        }
        _cart.value = currentCart
    }

    fun clearCart() {
        _cart.value = emptyList()
    }

    // --- Store stock toggling ---
    fun toggleProductAvailability(foodItemId: String) {
        val updated = _restaurants.value.map { rest ->
            val updatedMenu = rest.menu.map { fItem ->
                if (fItem.id == foodItemId) {
                    fItem.copy(isAvailable = !fItem.isAvailable)
                } else fItem
            }
            rest.copy(menu = updatedMenu)
        }
        _restaurants.value = updated
    }

    fun updateGroceryStock(groceryId: String, newStock: Int) {
        val updated = _groceryInventory.value.map { gItem ->
            if (gItem.id == groceryId) {
                gItem.copy(stockCount = newStock)
            } else gItem
        }
        _groceryInventory.value = updated
    }

    // --- Order placement ---
    fun checkout() {
        val currentCart = _cart.value
        if (currentCart.isEmpty()) return

        val isGroceryOrder = currentCart.any { it.isGrocery }
        val rawTotal = currentCart.sumOf { it.price * it.quantity }
        val finalTotal = rawTotal * _surgeMultiplier.value

        val newOrder = Order(
            id = "QD-" + (1000..9999).random().toString(),
            items = currentCart,
            totalAmount = finalTotal,
            status = OrderStatus.PENDING,
            isGrocery = isGroceryOrder,
            deliveryAddress = "NEO-GRID COORDINATE 50,60"
        )

        val updatedOrders = _orders.value.toMutableList()
        updatedOrders.add(0, newOrder)
        _orders.value = updatedOrders

        // Reset cart
        _cart.value = emptyList()

        // Initialize rider location to darkstore/restaurant to simulate delivery path
        if (isGroceryOrder) {
            _riderCoord.value = _darkStoreCoord.value
        } else {
            _riderCoord.value = _restaurantCoord.value
        }
    }

    // --- Transitioning Orders ---
    fun updateOrderStatus(orderId: String, nextStatus: OrderStatus) {
        val updated = _orders.value.map { order ->
            if (order.id == orderId) {
                var updatedProgress = when (nextStatus) {
                    OrderStatus.PENDING -> 0.0f
                    OrderStatus.ACCEPTED_BY_STORE -> 0.2f
                    OrderStatus.PREPARING -> 0.4f
                    OrderStatus.EN_ROUTE -> 0.6f
                    OrderStatus.DELIVERED -> 1.0f
                    OrderStatus.CANCELLED -> 0.0f
                }
                
                order.copy(status = nextStatus, progressPercent = updatedProgress)
            } else order
        }
        _orders.value = updated

        if (nextStatus == OrderStatus.EN_ROUTE) {
            startTrackingSimulation(orderId)
        }
    }

    // --- Real-time maps/delivery simulation (GPS simulation) ---
    private fun startTrackingSimulation(orderId: String) {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            val order = _orders.value.find { it.id == orderId } ?: return@launch
            val startLoc = if (order.isGrocery) _darkStoreCoord.value else _restaurantCoord.value
            val targetLoc = _customerCoord.value

            _riderCoord.value = startLoc

            val steps = 15
            for (i in 1..steps) {
                delay(1200) // update coordinate every 1.2s
                val ratio = i.toFloat() / steps.toFloat()
                val nextX = startLoc.x + (targetLoc.x - startLoc.x) * ratio
                val nextY = startLoc.y + (targetLoc.y - startLoc.y) * ratio
                _riderCoord.value = GridCoordinate(nextX, nextY)

                // update order percentage
                _orders.value = _orders.value.map { o ->
                    if (o.id == orderId) {
                        o.copy(progressPercent = 0.6f + (0.4f * ratio))
                    } else o
                }
            }

            // Order complete!
            updateOrderStatus(orderId, OrderStatus.DELIVERED)
            // Add to rider's earnings on success
            val baseFare = (order.totalAmount * 0.15) + (5.0 * _surgeMultiplier.value)
            _riderEarnings.value += baseFare
        }
    }

    // --- Chat Room bot interaction with Gemini Oracle ---
    fun sendChatMessage(msgText: String) {
        if (msgText.isBlank()) return

        val userMsgId = "user-" + System.currentTimeMillis()
        val updatedMsgs = _chatMessages.value.toMutableList()
        updatedMsgs.add(ChatMessage(userMsgId, msgText, true))
        _chatMessages.value = updatedMsgs

        _isChatLoading.value = true

        viewModelScope.launch {
            // Build descriptions of available dishes / grocery items
            val foodDescList = _restaurants.value.flatMap { it.menu }.map { "${it.name} [Food/Restaurant item], Price: ${it.price}" }
            val groceryDescList = _groceryInventory.value.map { "${it.name} [Grocery item in stock], Price: ${it.price}" }
            val fullCatalogText = (foodDescList + groceryDescList).joinToString("\n")

            // Query Oracle
            val oracleReply = GeminiService.getOracleResponse(msgText, fullCatalogText)
            
            // Artificial delay to make cyberpunk terminal typing simulation look phenomenal
            delay(500)
            
            val replyMsgId = "oracle-" + System.currentTimeMillis()
            val finalMsgs = _chatMessages.value.toMutableList()
            finalMsgs.add(ChatMessage(replyMsgId, oracleReply, false))
            _chatMessages.value = finalMsgs
            
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("welcome", "ORACLE DRIFT RE-INITIALIZED. RE-LINK COMPLETED. SEARCH GRID PARAMS LOADED.", false, true)
        )
    }
}
