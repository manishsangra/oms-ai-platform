
package com.samreetcafe.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samreetcafe.app.model.CartItem
import com.samreetcafe.app.model.DeliveryAddress
import com.samreetcafe.app.model.DeliveryLocation
import com.samreetcafe.app.ui.theme.*
import com.samreetcafe.app.utils.DeliveryCalculator
import java.util.Locale

private const val CAFE_PHONE_1 = "9417644460"
private const val CAFE_PHONE_2 = "9876065580"

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    onIncrease: (Int) -> Unit,
    onDecrease: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    deliveryAddress: DeliveryAddress,
    onDeliveryAddressChange: (DeliveryAddress) -> Unit,
    selectedDeliveryLocation: DeliveryLocation?,
    onDeliveryLocationChange: (DeliveryLocation?) -> Unit,
    distanceMeters: Int?,
    deliveryFee: Int,
    isCalculatingDelivery: Boolean,
    deliveryError: String?,
    onCalculateDelivery: () -> Unit,
    onCheckoutFirstNumber: () -> Unit,
    onCallFirstNumber: () -> Unit,
    onCallSecondNumber: () -> Unit
) {

    var showMapPicker by remember {
        mutableStateOf(false)
    }

    val subtotal = cartItems.sumOf { it.totalPrice }
    val total = subtotal + deliveryFee

    if (showMapPicker) {
        DeliveryLocationPickerDialog(
            address = deliveryAddress.geocodingAddress(),
            onDismiss = {
                showMapPicker = false
            },
            onConfirm = { location ->
                onDeliveryLocationChange(location)
                showMapPicker = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 18.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            Column {
                Text(
                    "Your basket",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = CoffeeBrown
                )

                Text(
                    "Review your favourites before checkout",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (cartItems.isEmpty()) {

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardWhite
                    )
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🛍️", fontSize = 48.sp)

                        Spacer(Modifier.height(10.dp))

                        Text(
                            "Your cart is empty",
                            style = MaterialTheme.typography.titleLarge,
                            color = CoffeeBrown,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Explore the menu and add something delicious.",
                            color = SecondaryText
                        )
                    }
                }
            }

        } else {

            items(
                cartItems,
                key = { it.foodItem.id }
            ) { item ->

                CartItemCard(
                    cartItem = item,
                    onIncrease = {
                        onIncrease(item.foodItem.id)
                    },
                    onDecrease = {
                        onDecrease(item.foodItem.id)
                    },
                    onRemove = {
                        onRemove(item.foodItem.id)
                    }
                )
            }

            item {

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardWhite
                    )
                ) {

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        Text(
                            "DELIVERY ADDRESS",
                            color = GoldenYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            "Where should we bring your order?",
                            color = CoffeeBrown,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Enter your address, then select your exact delivery location on the map.",
                            color = SecondaryText,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(Modifier.height(14.dp))

                        AddressField(
                            "House / Flat number (optional)",
                            deliveryAddress.houseNumber,
                            {
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(houseNumber = it)
                                )
                            },
                            "e.g. 95, Floor 1"
                        )

                        AddressField(
                            "Street / Area *",
                            deliveryAddress.streetArea,
                            {
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(streetArea = it)
                                )
                            },
                            "e.g. Ranjit Avenue"
                        )

                        AddressField(
                            "Nearby landmark (optional)",
                            deliveryAddress.landmark,
                            {
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(landmark = it)
                                )
                            },
                            "e.g. Near bus stand"
                        )

                        AddressField(
                            "City / Town / Village *",
                            deliveryAddress.city,
                            {
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(city = it)
                                )
                            },
                            "e.g. Rupnagar"
                        )

                        AddressField(
                            "District *",
                            deliveryAddress.district,
                            {
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(district = it)
                                )
                            },
                            "e.g. Rupnagar"
                        )

                        AddressField(
                            "State *",
                            deliveryAddress.state,
                            {
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(state = it)
                                )
                            },
                            "e.g. Punjab"
                        )

                        AddressField(
                            label = "PIN code *",
                            value = deliveryAddress.pinCode,
                            onValueChange = { value ->
                                onDeliveryAddressChange(
                                    deliveryAddress.copy(
                                        pinCode = value
                                            .filter { it.isDigit() }
                                            .take(6)
                                    )
                                )
                            },
                            placeholder = "6-digit PIN code",
                            keyboardType = KeyboardType.Number
                        )

                        Text(
                            "Country: India",
                            color = SecondaryText,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                showMapPicker = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoffeeBrown
                            )
                        ) {
                            Text(
                                if (selectedDeliveryLocation == null) {
                                    "Select delivery location on map"
                                } else {
                                    "Change delivery location on map"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (selectedDeliveryLocation != null) {

                            Spacer(Modifier.height(10.dp))

                            Surface(
                                color = SoftCream,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        "MAP LOCATION CONFIRMED",
                                        color = LeafGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    Spacer(Modifier.height(4.dp))

                                    Text(
                                        selectedDeliveryLocation
                                            .formattedCoordinates(),
                                        color = CoffeeBrown,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Text(
                                        "You can change this location using the map button above.",
                                        color = SecondaryText,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        } else {

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Please select and confirm your delivery point on the map.",
                                color = SecondaryText,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            "Delivery is free up to 3 km. Beyond 3 km, it is ₹5 for each additional kilometre or part thereof.",
                            color = SecondaryText,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(Modifier.height(14.dp))

                        Button(
                            onClick = onCalculateDelivery,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            enabled = !isCalculatingDelivery &&
                                    selectedDeliveryLocation != null,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CoffeeBrown
                            )
                        ) {

                            if (isCalculatingDelivery) {

                                CircularProgressIndicator(
                                    Modifier.size(19.dp),
                                    color = CardWhite,
                                    strokeWidth = 2.dp
                                )

                                Spacer(Modifier.width(10.dp))

                                Text("Calculating driving distance…")

                            } else {

                                Text("Calculate delivery charge")
                            }
                        }

                        if (deliveryError != null) {

                            Spacer(Modifier.height(10.dp))

                            Text(
                                deliveryError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (distanceMeters != null) {

                            Spacer(Modifier.height(12.dp))

                            Surface(
                                color = SoftCream,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {

                                Row(
                                    Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    Column(
                                        Modifier.weight(1f)
                                    ) {

                                        Text(
                                            "Driving distance",
                                            color = SecondaryText,
                                            style = MaterialTheme.typography.bodySmall
                                        )

                                        Text(
                                            DeliveryCalculator.formatDistance(
                                                distanceMeters
                                            ),
                                            color = CoffeeBrown,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.End
                                    ) {

                                        Text(
                                            "Delivery",
                                            color = SecondaryText,
                                            style = MaterialTheme.typography.bodySmall
                                        )

                                        Text(
                                            if (deliveryFee == 0) {
                                                "FREE"
                                            } else {
                                                "₹$deliveryFee"
                                            },
                                            color = LeafGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {

                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardWhite
                    )
                ) {

                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        Text(
                            "ORDER SUMMARY",
                            color = GoldenYellow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        SummaryRow(
                            "Item subtotal",
                            "₹${amount(subtotal)}"
                        )

                        Spacer(Modifier.height(8.dp))

                        SummaryRow(
                            "Delivery charge",
                            if (distanceMeters == null) {
                                "Calculate first"
                            } else if (deliveryFee == 0) {
                                "FREE"
                            } else {
                                "₹$deliveryFee"
                            }
                        )

                        HorizontalDivider(
                            Modifier.padding(vertical = 13.dp),
                            color = SoftCream
                        )

                        SummaryRow(
                            "Grand total",
                            if (distanceMeters == null) {
                                "₹${amount(subtotal)} + delivery"
                            } else {
                                "₹${amount(total)}"
                            },
                            prominent = true
                        )

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = onCheckoutFirstNumber,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            enabled = distanceMeters != null &&
                                    selectedDeliveryLocation != null &&
                                    !isCalculatingDelivery,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LeafGreen
                            )
                        ) {
                            Text(
                                "Place order on WhatsApp",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = onCallFirstNumber,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = !isCalculatingDelivery,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                "Call to Order · $CAFE_PHONE_1",
                                fontWeight = FontWeight.Bold,
                                color = CoffeeBrown
                            )
                        }

                        TextButton(
                            onClick = onCallSecondNumber,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isCalculatingDelivery
                        ) {
                            Text(
                                "Call alternate number · $CAFE_PHONE_2",
                                color = CoffeeBrown
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddressField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        )
    )
}

@Composable
private fun CartItemCard(
    cartItem: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        )
    ) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                Modifier.weight(1f)
            ) {

                Text(
                    cartItem.foodItem.name,
                    color = CoffeeBrown,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    "₹${amount(cartItem.foodItem.price)} ${cartItem.foodItem.unit}",
                    color = SecondaryText,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    "₹${amount(cartItem.totalPrice)}",
                    color = GoldenYellow,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onDecrease,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(34.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("−")
                }

                Text(
                    cartItem.quantity.toString(),
                    modifier = Modifier.padding(horizontal = 10.dp),
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onIncrease) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Increase quantity",
                        tint = CoffeeBrown
                    )
                }

                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remove item",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    prominent: Boolean = false
) {

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            label,
            color = if (prominent) CoffeeBrown else SecondaryText,
            fontWeight = if (prominent) {
                FontWeight.Bold
            } else {
                FontWeight.Normal
            }
        )

        Text(
            value,
            color = if (prominent) CoffeeBrown else PrimaryText,
            fontWeight = FontWeight.Bold,
            style = if (prominent) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.bodyLarge
            }
        )
    }
}

private fun amount(value: Double): String {
    return String.format(Locale.ENGLISH, "%.0f", value)
}
