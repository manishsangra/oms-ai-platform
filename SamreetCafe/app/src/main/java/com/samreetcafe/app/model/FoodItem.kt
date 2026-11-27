
package com.samreetcafe.app.model

data class FoodItem(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val unit: String,
    val category: String,
    val image: Int = 0,
    val isAvailable: Boolean = true
)
