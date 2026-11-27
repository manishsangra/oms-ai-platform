
package com.samreetcafe.app.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.samreetcafe.app.model.CartItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WhatsAppHelper {

    fun createOrderMessage(
        cartItems: List<CartItem>,
        deliveryAddress: String,
        distanceMeters: Int,
        deliveryFee: Int,
        subtotal: Double
    ): String {

        require(cartItems.isNotEmpty()) {
            "Your cart is empty."
        }

        require(
            distanceMeters >= 0 &&
                    deliveryFee >= 0 &&
                    subtotal >= 0
        ) {
            "Invalid order amount or delivery details."
        }

        require(deliveryAddress.isNotBlank()) {
            "Delivery address is required."
        }

        val orderDateTime = Date()

        val orderReference = SimpleDateFormat(
            "yyMMdd-HHmmss",
            Locale.ENGLISH
        ).format(orderDateTime)

        val orderDate = SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.ENGLISH
        ).format(orderDateTime)

        val grandTotal = subtotal + deliveryFee

        return buildString {

            appendLine("*☕ SAMREETCAFE*")
            appendLine("_Freshness Every Morning_")
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("*NEW ORDER*")
            appendLine("Order ID: SC-$orderReference")
            appendLine("Date: $orderDate")

            appendLine()
            appendLine("*🛒 ORDER ITEMS*")
            appendLine("━━━━━━━━━━━━━━━━━━━━")

            appendLine("```")
            appendLine(
                "ITEM                 QTY   RATE   AMOUNT"
            )
            appendLine("----------------------------------------")

            cartItems.forEachIndexed { index, item ->

                val itemName = item.foodItem.name
                val quantity = item.quantity
                val rate = formatAmount(item.foodItem.price)
                val amount = formatAmount(item.totalPrice)

                appendLine("${index + 1}. $itemName")
                appendLine(
                    "   $quantity x Rs.$rate = Rs.$amount"
                )
            }

            appendLine("----------------------------------------")
            appendLine("```")

            appendLine()
            appendLine("*💰 BILL SUMMARY*")
            appendLine("━━━━━━━━━━━━━━━━━━━━")

            appendLine(
                "Item Subtotal: ₹${formatAmount(subtotal)}"
            )

            appendLine(
                "Driving Distance: ${
                    DeliveryCalculator.formatDistance(distanceMeters)
                }"
            )

            appendLine(
                "Delivery Charge: ${
                    if (deliveryFee == 0) {
                        "FREE"
                    } else {
                        "₹${formatAmount(deliveryFee.toDouble())}"
                    }
                }"
            )

            appendLine("--------------------------------")
            appendLine(
                "*GRAND TOTAL: ₹${formatAmount(grandTotal)}*"
            )
            appendLine("━━━━━━━━━━━━━━━━━━━━")

            appendLine()
            appendLine("*📍 DELIVERY ADDRESS*")
            appendLine(deliveryAddress.trim())

            appendLine()
            appendLine("━━━━━━━━━━━━━━━━━━━━")
            appendLine("Please confirm this order.")
            appendLine()
            appendLine("Thank you for choosing *SamreetCafe*! ❤️")
        }
    }

    fun openWhatsAppOrder(
        context: Context,
        phoneNumber: String,
        message: String
    ) {

        val normalizedNumber = phoneNumber.filter {
            it.isDigit()
        }

        require(normalizedNumber.length in 10..15) {
            "Invalid WhatsApp phone number."
        }

        val url =
            "https://wa.me/$normalizedNumber?text=${Uri.encode(message)}"

        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(url)
        )

        context.startActivity(intent)
    }

    private fun formatAmount(amount: Double): String {
        return String.format(
            Locale.ENGLISH,
            "%.0f",
            amount
        )
    }
}
