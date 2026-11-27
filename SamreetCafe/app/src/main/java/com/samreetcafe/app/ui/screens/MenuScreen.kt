
package com.samreetcafe.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samreetcafe.app.R
import com.samreetcafe.app.data.MenuData
import com.samreetcafe.app.model.FoodItem
import com.samreetcafe.app.ui.theme.*

@Composable
fun MenuScreen(
    onAddToCart: (FoodItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }

    val categories = listOf(
        "All",
        "Tea",
        "Beverages",
        "Snacks",
        "Bread Pakoda",
        "Pakode"
    )

    val filteredItems = remember(selectedCategory) {
        if (selectedCategory == "All") {
            MenuData.menuItems
        } else {
            MenuData.menuItems.filter {
                it.category == selectedCategory
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 18.dp,
                vertical = 18.dp
            )
        ) {
            Text(
                text = "Our Menu 🍽️",
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                color = CoffeeBrown
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Discover your morning favourites",
                color = SecondaryText,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.horizontalScroll(
                    rememberScrollState()
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                        },
                        label = {
                            Text(category)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CoffeeBrown,
                            selectedLabelColor = Color.White,
                            containerColor = CardWhite,
                            labelColor = CoffeeBrown
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            item {
                Text(
                    text = "${filteredItems.size} delicious options",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            items(
                items = filteredItems,
                key = { it.id }
            ) { food ->
                MenuProductCard(
                    food = food,
                    onClick = {
                        selectedFood = food
                    },
                    onAddToCart = {
                        onAddToCart(food)
                    }
                )
            }
        }
    }

    selectedFood?.let { food ->
        MenuProductDetailDialog(
            food = food,
            onDismiss = {
                selectedFood = null
            },
            onAddToCart = {
                onAddToCart(food)
                selectedFood = null
            }
        )
    }
}

@Composable
private fun MenuProductCard(
    food: FoodItem,
    onClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                foodId = food.id,
                foodName = food.name,
                modifier = Modifier.size(82.dp)
            )

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = food.name,
                    color = CoffeeBrown,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = food.description,
                    color = SecondaryText,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = food.unit,
                    color = LeafGreen,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = "₹${food.price.toInt()}",
                    color = GoldenYellow,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Button(
                onClick = onAddToCart,
                enabled = food.isAvailable,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeBrown
                )
            ) {
                Text(
                    text = if (food.isAvailable) {
                        "ADD +"
                    } else {
                        "SOLD OUT"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MenuProductDetailDialog(
    food: FoodItem,
    onDismiss: () -> Unit,
    onAddToCart: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = food.name,
                color = CoffeeBrown,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                ProductImage(
                    foodId = food.id,
                    foodName = food.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = food.description,
                    color = SecondaryText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = food.unit,
                    color = LeafGreen,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "₹${food.price.toInt()}",
                    color = GoldenYellow,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                if (!food.isAvailable) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Currently unavailable",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAddToCart,
                enabled = food.isAvailable,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoffeeBrown
                )
            ) {
                Text("ADD TO CART")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "CLOSE",
                    color = CoffeeBrown
                )
            }
        }
    )
}

@Composable
private fun ProductImage(
    foodId: Int,
    foodName: String,
    modifier: Modifier = Modifier
) {
    val imageRes = when (foodId) {
        1 -> R.drawable.tea_small
        2 -> R.drawable.tea_large
        3 -> R.drawable.hot_coffee
        4 -> R.drawable.samosa
        5 -> R.drawable.aalu_bread_pakoda
        6 -> R.drawable.paneer_bread_pakoda
        7 -> R.drawable.aalu_pakode
        8 -> R.drawable.mix_pakode
        9 -> R.drawable.cold_coffee
        else -> R.drawable.tea_small
    }

    Image(
        painter = painterResource(id = imageRes),
        contentDescription = foodName,
        modifier = modifier,
        contentScale = ContentScale.Crop
    )
}
