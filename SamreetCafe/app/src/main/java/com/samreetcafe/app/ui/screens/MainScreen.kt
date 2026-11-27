
package com.samreetcafe.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.samreetcafe.app.model.CartItem
import com.samreetcafe.app.model.DeliveryAddress
import com.samreetcafe.app.model.DeliveryLocation
import com.samreetcafe.app.model.FoodItem
import com.samreetcafe.app.ui.theme.CardWhite
import com.samreetcafe.app.ui.theme.CoffeeBrown
import com.samreetcafe.app.utils.DeliveryCalculator
import com.samreetcafe.app.utils.OpenRouteService
import com.samreetcafe.app.utils.WhatsAppHelper
import kotlinx.coroutines.launch

// Primary café WhatsApp number only.
private const val CAFE_WHATSAPP_NUMBER = "919876065580"

private enum class MainTab {
    HOME,
    MENU,
    CART
}

@Composable
fun MainScreen() {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val cartItems = remember {
        mutableStateListOf<CartItem>()
    }

    var selectedTab by remember {
        mutableStateOf(MainTab.HOME)
    }

    var deliveryAddress by remember {
        mutableStateOf(DeliveryAddress())
    }

    var selectedDeliveryLocation by remember {
        mutableStateOf<DeliveryLocation?>(null)
    }

    var distanceMeters by remember {
        mutableStateOf<Int?>(null)
    }

    var deliveryFee by remember {
        mutableIntStateOf(0)
    }

    var isCalculatingDelivery by remember {
        mutableStateOf(false)
    }

    var deliveryError by remember {
        mutableStateOf<String?>(null)
    }

    // Prevent outdated route requests from updating the UI.
    var routeRequestId by remember {
        mutableIntStateOf(0)
    }

    val subtotal = cartItems.sumOf {
        it.totalPrice
    }

    fun clearDeliveryResult() {
        routeRequestId++

        distanceMeters = null
        deliveryFee = 0
        deliveryError = null
        isCalculatingDelivery = false
    }

    fun addToCart(food: FoodItem) {

        val index = cartItems.indexOfFirst {
            it.foodItem.id == food.id
        }

        if (index >= 0) {
            cartItems[index] = cartItems[index].copy(
                quantity = cartItems[index].quantity + 1
            )
        } else {
            cartItems.add(CartItem(food, 1))
        }
    }

    fun updateQuantity(
        id: Int,
        change: Int
    ) {

        val index = cartItems.indexOfFirst {
            it.foodItem.id == id
        }

        if (index < 0) return

        val updated = cartItems[index].quantity + change

        if (updated <= 0) {
            cartItems.removeAt(index)
        } else {
            cartItems[index] = cartItems[index].copy(
                quantity = updated
            )
        }
    }

    fun calculateDelivery() {

        val addressSnapshot = deliveryAddress
        val locationSnapshot = selectedDeliveryLocation

        if (!addressSnapshot.isValid()) {
            clearDeliveryResult()
            deliveryError =
                "Please complete the required address fields and enter a valid six-digit PIN code."
            return
        }

        if (cartItems.isEmpty()) {
            clearDeliveryResult()
            deliveryError = "Please add items to your cart first."
            return
        }

        if (locationSnapshot == null || !locationSnapshot.isValid()) {
            clearDeliveryResult()
            deliveryError =
                "Please select and confirm your delivery location on the map."
            return
        }

        routeRequestId++
        val requestId = routeRequestId

        distanceMeters = null
        deliveryFee = 0
        deliveryError = null
        isCalculatingDelivery = true

        scope.launch {

            try {

                val meters =
                    OpenRouteService.getDrivingDistanceMeters(
                        locationSnapshot
                    )

                // Ignore results if the address or pin changed
                // while the routing request was running.
                if (
                    requestId == routeRequestId &&
                    deliveryAddress == addressSnapshot &&
                    selectedDeliveryLocation == locationSnapshot
                ) {

                    distanceMeters = meters

                    deliveryFee =
                        DeliveryCalculator.calculateDeliveryFee(meters)

                    deliveryError = null
                }

            } catch (e: Exception) {

                if (
                    requestId == routeRequestId &&
                    deliveryAddress == addressSnapshot &&
                    selectedDeliveryLocation == locationSnapshot
                ) {

                    deliveryError = e.message
                        ?: "Unable to calculate the driving distance. Please try again."

                    distanceMeters = null
                    deliveryFee = 0
                }

            } finally {

                if (requestId == routeRequestId) {
                    isCalculatingDelivery = false
                }
            }
        }
    }

    fun callCafe(number: String) {

        val intent = Intent(
            Intent.ACTION_DIAL,
            Uri.parse("tel:$number")
        )

        context.startActivity(intent)
    }

    // Only one WhatsApp checkout destination.
    fun checkout() {

        val meters = distanceMeters ?: return
        val location = selectedDeliveryLocation ?: return

        if (
            cartItems.isEmpty() ||
            !deliveryAddress.isValid() ||
            !location.isValid() ||
            isCalculatingDelivery
        ) {
            return
        }

        val message = WhatsAppHelper.createOrderMessage(
            cartItems = cartItems.toList(),
            deliveryAddress = deliveryAddress.formattedAddress(),
            distanceMeters = meters,
            deliveryFee = deliveryFee,
            subtotal = subtotal
        )

        try {
            WhatsAppHelper.openWhatsAppOrder(
                context,
                CAFE_WHATSAPP_NUMBER,
                message
            )
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context,
                "Unable to open WhatsApp. Please try again.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    Scaffold(
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,

        bottomBar = {

            NavigationBar(
                containerColor = CardWhite
            ) {

                NavigationBarItem(
                    selected = selectedTab == MainTab.HOME,
                    onClick = {
                        selectedTab = MainTab.HOME
                    },
                    icon = {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = {
                        Text("Home")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CardWhite,
                        indicatorColor = CoffeeBrown,
                        selectedTextColor = CoffeeBrown
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == MainTab.MENU,
                    onClick = {
                        selectedTab = MainTab.MENU
                    },
                    icon = {
                        Text("☰")
                    },
                    label = {
                        Text("Menu")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CardWhite,
                        indicatorColor = CoffeeBrown,
                        selectedTextColor = CoffeeBrown
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == MainTab.CART,
                    onClick = {
                        selectedTab = MainTab.CART
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cartItems.isNotEmpty()) {
                                    Badge {
                                        Text(
                                            cartItems.sumOf {
                                                it.quantity
                                            }.toString()
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = "Cart"
                            )
                        }
                    },
                    label = {
                        Text("Cart")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CardWhite,
                        indicatorColor = CoffeeBrown,
                        selectedTextColor = CoffeeBrown
                    )
                )
            }
        }

    ) { padding ->

        Box(
            Modifier.padding(padding)
        ) {

            when (selectedTab) {

                MainTab.HOME -> {
                    HomeScreen(
                        onExploreMenu = {
                            selectedTab = MainTab.MENU
                        }
                    )
                }

                MainTab.MENU -> {
                    MenuScreen(
                        onAddToCart = ::addToCart
                    )
                }

                MainTab.CART -> {

                    CartScreen(
                        cartItems = cartItems,

                        onIncrease = {
                            updateQuantity(it, 1)
                        },

                        onDecrease = {
                            updateQuantity(it, -1)
                        },

                        onRemove = { id ->
                            cartItems.removeAll {
                                it.foodItem.id == id
                            }
                        },

                        deliveryAddress = deliveryAddress,

                        onDeliveryAddressChange = {
                            deliveryAddress = it

                            // A changed address requires a newly
                            // confirmed map location.
                            selectedDeliveryLocation = null
                            clearDeliveryResult()
                        },

                        selectedDeliveryLocation =
                            selectedDeliveryLocation,

                        onDeliveryLocationChange = {
                            selectedDeliveryLocation = it
                            clearDeliveryResult()
                        },

                        distanceMeters = distanceMeters,
                        deliveryFee = deliveryFee,
                        isCalculatingDelivery = isCalculatingDelivery,
                        deliveryError = deliveryError,

                        onCalculateDelivery = ::calculateDelivery,

                        onCheckoutFirstNumber = ::checkout,

                        onCallFirstNumber = {
                            callCafe("9417644460")
                        },

                        onCallSecondNumber = {
                            callCafe("9876065580")
                        }
                    )
                }
            }
        }
    }
}
