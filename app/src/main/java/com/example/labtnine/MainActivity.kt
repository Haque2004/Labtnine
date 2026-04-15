package com.example.labtnine

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import java.util.Collections

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ProductAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyState: View
    private var isGridView = false
    private var currentFilter = "All"
    private var searchQuery = ""
    private var tvCartBadge: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        recyclerView = findViewById(R.id.recyclerViewProducts)
        emptyState = findViewById(R.id.emptyState)
        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupFilter)

        adapter = ProductAdapter { product ->
            product.inCart = true
            updateList()
            updateCartBadge()
            Snackbar.make(recyclerView, "${product.name} added to cart", Snackbar.LENGTH_SHORT).show()
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Simulate initial loading for Skeleton View
        Handler(Looper.getMainLooper()).postDelayed({
            adapter.isLoading = false
            updateList()
        }, 2000)

        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull()
            currentFilter = when (checkedId) {
                R.id.chipElectronics -> "Electronics"
                R.id.chipClothing -> "Clothing"
                R.id.chipBooks -> "Books"
                R.id.chipFood -> "Food"
                R.id.chipToys -> "Toys"
                else -> "All"
            }
            updateList()
        }

        setupItemTouchHelper()
    }

    override fun onResume() {
        super.onResume()
        if (!adapter.isLoading) {
            updateList()
            updateCartBadge()
        }
    }

    private fun updateList() {
        if (adapter.isLoading) return

        var filteredList = if (currentFilter == "All") {
            DataManager.products
        } else {
            DataManager.products.filter { it.category == currentFilter }
        }

        if (searchQuery.isNotEmpty()) {
            filteredList = filteredList.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }

        adapter.submitList(filteredList.toList())
        emptyState.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun updateCartBadge() {
        val cartCount = DataManager.products.count { it.inCart }
        tvCartBadge?.let {
            if (cartCount > 0) {
                it.text = cartCount.toString()
                it.visibility = View.VISIBLE
            } else {
                it.visibility = View.GONE
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)

        val searchItem = menu.findItem(R.id.action_search)
        val searchView = searchItem.actionView as SearchView
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                searchQuery = newText ?: ""
                updateList()
                return true
            }
        })

        val cartItem = menu.findItem(R.id.action_cart)
        val cartView = cartItem.actionView
        tvCartBadge = cartView?.findViewById(R.id.tvCartBadge)
        cartView?.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
        updateCartBadge()

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_toggle_view -> {
                isGridView = !isGridView
                item.setIcon(if (isGridView) android.R.drawable.ic_dialog_email else android.R.drawable.ic_dialog_dialer)
                adapter.isGridView = isGridView
                recyclerView.layoutManager = if (isGridView) GridLayoutManager(this, 2) else LinearLayoutManager(this)
                // When toggling views, we notify adapter to redraw items with new view types
                adapter.notifyDataSetChanged()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupItemTouchHelper() {
        val itemTouchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.START or ItemTouchHelper.END,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                if (adapter.isLoading) return false
                val fromPos = viewHolder.bindingAdapterPosition
                val toPos = target.bindingAdapterPosition
                if (fromPos != RecyclerView.NO_POSITION && toPos != RecyclerView.NO_POSITION) {
                    val currentItems = adapter.getItems()
                    val productFrom = currentItems[fromPos]
                    val productTo = currentItems[toPos]

                    // Swap in DataManager
                    val globalFrom = DataManager.products.indexOf(productFrom)
                    val globalTo = DataManager.products.indexOf(productTo)
                    if (globalFrom != -1 && globalTo != -1) {
                         Collections.swap(DataManager.products, globalFrom, globalTo)
                    }
                    
                    // Notify adapter of local change
                    adapter.moveItem(fromPos, toPos)
                    return true
                }
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                if (adapter.isLoading) return
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val product = adapter.getItems()[position]
                    val globalIndex = DataManager.products.indexOf(product)
                    
                    if (globalIndex != -1) {
                        DataManager.products.removeAt(globalIndex)
                        adapter.removeItem(position)
                        
                        // Check empty state
                        emptyState.visibility = if (DataManager.products.isEmpty()) View.VISIBLE else View.GONE
                        updateCartBadge()

                        Snackbar.make(recyclerView, "Product deleted", Snackbar.LENGTH_LONG)
                            .setAction("UNDO") {
                                DataManager.products.add(globalIndex, product)
                                updateList()
                                updateCartBadge()
                            }.show()
                    }
                }
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}
