package com.example.labtnine

object DataManager {
    val products = mutableListOf(
        Product(1, "Smartphone", 699.99, 4.5f, "Electronics", android.R.drawable.ic_menu_call),
        Product(2, "Laptop", 1299.99, 4.8f, "Electronics", android.R.drawable.ic_menu_save),
        Product(3, "T-Shirt", 19.99, 4.0f, "Clothing", android.R.drawable.ic_menu_gallery),
        Product(4, "Jeans", 49.99, 4.2f, "Clothing", android.R.drawable.ic_menu_slideshow),
        Product(5, "Kotlin Programming", 35.00, 4.9f, "Books", android.R.drawable.ic_menu_agenda),
        Product(6, "Android Development", 45.00, 4.7f, "Books", android.R.drawable.ic_menu_help),
        Product(7, "Pizza", 12.50, 4.6f, "Food", android.R.drawable.ic_menu_view),
        Product(8, "Burger", 8.99, 4.3f, "Food", android.R.drawable.ic_menu_view),
        Product(9, "Action Figure", 25.00, 4.1f, "Toys", android.R.drawable.ic_menu_directions),
        Product(10, "Board Game", 30.00, 4.4f, "Toys", android.R.drawable.ic_menu_sort_by_size)
    )
}
