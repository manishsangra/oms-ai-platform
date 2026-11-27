
package com.samreetcafe.app.model

data class CartItem(
    val foodItem: FoodItem,
    val quantity: Int
) {
    val totalPrice: Double
        get() = foodItem.price * quantity
}
