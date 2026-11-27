
package com.samreetcafe.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samreetcafe.app.R
import com.samreetcafe.app.data.MenuData
import com.samreetcafe.app.model.FoodItem
import com.samreetcafe.app.ui.theme.*

private const val CAFE_ADDRESS =
    "Pind Tonsa, 144, Chandigarh-Jalandhar Expressway, Balachaur, SBS Nagar, Punjab, India"

private const val CAFE_LANDMARK =
    "Tonsa Sewa Kendra (directly in front of the café)"

@Composable
fun HomeScreen(
    onExploreMenu: () -> Unit
) {
    var selectedCategory by remember {
        mutableStateOf("All")
    }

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

    Scaffold(
        containerColor = CreamBackground
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                horizontal = 18.dp,
                vertical = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "☀️ SATSHRIAKAL JI",
                            color = GoldenYellow,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = "SamreetCafe",
                            color = CoffeeBrown,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "Freshness Every Day",
                            color = SecondaryText,
                            fontSize = 13.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                GoldenYellow.copy(alpha = 0.16f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☕", fontSize = 35.sp)
                    }
                }
            }

            // Café opening hours
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            LeafGreen.copy(alpha = 0.10f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(
                                Color.White.copy(alpha = 0.8f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🕔", fontSize = 23.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Freshness starts early!",
                            color = LeafGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )

                        Text(
                            text = "Open daily: 5:00 AM – 9:00 PM",
                            color = PrimaryText,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Promotional banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CoffeeBrown
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(21.dp)
                    ) {
                        Text(
                            text = "A PERFECT MORNING BEGINS HERE",
                            color = LightGolden,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Hot Chai.\nCrispy Snacks.\nHappy Day.",
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 34.sp
                        )

                        Spacer(modifier = Modifier.height(9.dp))

                        Text(
                            text = "Freshly prepared favourites, made to brighten your day.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )

                        Spacer(modifier = Modifier.height(19.dp))

                        Surface(
                            onClick = onExploreMenu,
                            color = GoldenYellow,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 19.dp,
                                    vertical = 11.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Explore Our Menu",
                                    color = CoffeeBrown,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = "→",
                                    color = CoffeeBrown,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Café details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(19.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardWhite
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(17.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(43.dp)
                                    .background(
                                        GoldenYellow.copy(alpha = 0.15f),
                                        RoundedCornerShape(13.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📍", fontSize = 23.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "Visit Our Café",
                                    color = CoffeeBrown,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "We'd love to serve you!",
                                    color = SecondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "OUR ADDRESS",
                            color = LeafGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = CAFE_ADDRESS,
                            color = PrimaryText,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(color = SoftCream)

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "NEARBY LANDMARK",
                            color = LeafGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = CAFE_LANDMARK,
                            color = CoffeeBrown,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 19.sp
                        )
                    }
                }
            }

            // Craving section
            item {
                Column {
                    Text(
                        text = "What are you craving?",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = CoffeeBrown
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Discover your freshly prepared favourites",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }
            }

            // Categories
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategory == category

                        Surface(
                            onClick = {
                                selectedCategory = category
                            },
                            color = if (isSelected) {
                                CoffeeBrown
                            } else {
                                CardWhite
                            },
                            shape = RoundedCornerShape(50.dp),
                            border = if (isSelected) {
                                null
                            } else {
                                BorderStroke(1.dp, SoftCream)
                            }
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(
                                    horizontal = 17.dp,
                                    vertical = 10.dp
                                ),
                                color = if (isSelected) {
                                    Color.White
                                } else {
                                    CoffeeBrown
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Menu heading
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == "All") {
                            "Popular Menu"
                        } else {
                            selectedCategory
                        },
                        color = CoffeeBrown,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${filteredItems.size} items",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }
            }

            // Food items
            items(
                items = filteredItems,
                key = { it.id }
            ) { foodItem ->
                FoodMenuCard(
                    foodItem = foodItem,
                    onClick = onExploreMenu
                )
            }

            // Full menu button
            item {
                Button(
                    onClick = onExploreMenu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoffeeBrown
                    )
                ) {
                    Text(
                        text = "View Full Menu  →",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Made with ❤️ at SamreetCafe",
                        color = SecondaryText,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Freshness Every Morning ☕",
                        color = GoldenYellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodMenuCard(
    foodItem: FoodItem,
    onClick: () -> Unit
) {
    val imageRes = when (foodItem.id) {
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

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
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
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = foodItem.name,
                modifier = Modifier
                    .size(82.dp)
                    .background(
                        SoftCream,
                        RoundedCornerShape(15.dp)
                    ),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = foodItem.name,
                    color = CoffeeBrown,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = foodItem.description,
                    color = SecondaryText,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = foodItem.unit,
                    color = LeafGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "₹${foodItem.price.toInt()}",
                    color = CoffeeBrown,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(7.dp))

                Surface(
                    color = GoldenYellow,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "VIEW",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
                        ),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
