package com.example.labtnine

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var adapter: ProductAdapter
    private lateinit var tvTotalPrice: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarCart)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewCart)

        adapter = ProductAdapter { product ->
            product.inCart = false
            updateCartList()
        }
        adapter.isLoading = false // No skeleton view in cart
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        updateCartList()

        btnCheckout.setOnClickListener {
            if (DataManager.products.any { it.inCart }) {
                Toast.makeText(this, "Checkout successful!", Toast.LENGTH_SHORT).show()
                DataManager.products.forEach { it.inCart = false }
                finish()
            } else {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateCartList() {
        val cartItems = DataManager.products.filter { it.inCart }
        adapter.submitList(cartItems)
        val total = cartItems.sumOf { it.price }
        tvTotalPrice.text = String.format(Locale.getDefault(), "$%.2f", total)
    }
}
