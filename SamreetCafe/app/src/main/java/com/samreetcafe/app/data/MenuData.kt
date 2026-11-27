
package com.samreetcafe.app.data

import com.samreetcafe.app.model.FoodItem

object MenuData {

    val menuItems = listOf(

        FoodItem(
            id = 1,
            name = "Tea - Small",
            description = "Freshly brewed hot Indian chai",
            price = 10.0,
            unit = "Per Cup",
            category = "Tea"
        ),

        FoodItem(
            id = 2,
            name = "Tea - Large",
            description = "A larger serving of refreshing chai",
            price = 15.0,
            unit = "Per Cup",
            category = "Tea"
        ),

        FoodItem(
            id = 3,
            name = "Coffee",
            description = "Fresh hot coffee",
            price = 25.0,
            unit = "Per Cup",
            category = "Beverages"
        ),

        FoodItem(
            id = 4,
            name = "Samosa",
            description = "Crispy golden samosa with delicious filling",
            price = 10.0,
            unit = "Per Piece",
            category = "Snacks"
        ),

        FoodItem(
            id = 5,
            name = "Aalu Bread Pakoda",
            description = "Crispy bread pakoda stuffed with spicy potato",
            price = 20.0,
            unit = "Per Piece",
            category = "Bread Pakoda"
        ),

        FoodItem(
            id = 6,
            name = "Paneer Bread Pakoda",
            description = "Delicious bread pakoda stuffed with paneer",
            price = 25.0,
            unit = "Per Piece",
            category = "Bread Pakoda"
        ),

        FoodItem(
            id = 7,
            name = "Aalu Pakode",
            description = "Crispy potato fritters",
            price = 40.0,
            unit = "250 Grams",
            category = "Pakode"
        ),

        FoodItem(
            id = 8,
            name = "Mix Pakode",
            description = "A delicious assortment of crispy pakode",
            price = 50.0,
            unit = "250 Grams",
            category = "Pakode"
        ),

        FoodItem(
            id = 9,
            name = "Cold Coffee",
            description = "Chilled and creamy cold coffee",
            price = 60.0,
            unit = "Per Glass",
            category = "Beverages"
        )
    )
}
