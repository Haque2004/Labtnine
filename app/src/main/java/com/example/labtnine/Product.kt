package com.example.labtnine

import androidx.annotation.DrawableRes

data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val rating: Float,
    val category: String,
    @DrawableRes val imageRes: Int,
    var inCart: Boolean = false
)
