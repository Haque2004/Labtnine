package com.example.labtnine

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import java.util.Collections
import java.util.Locale

class ProductAdapter(
    private val onAddToCartClick: (Product) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var productList: MutableList<Product> = mutableListOf()
    var isGridView: Boolean = false
    var isLoading: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                notifyDataSetChanged()
            }
        }

    companion object {
        const val VIEW_TYPE_LIST = 0
        const val VIEW_TYPE_GRID = 1
        const val VIEW_TYPE_SKELETON = 2
    }

    fun submitList(newList: List<Product>) {
        if (isLoading) {
            productList = newList.toMutableList()
            return
        }
        val diffCallback = ProductDiffCallback(productList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        productList = newList.toMutableList()
        diffResult.dispatchUpdatesTo(this)
    }

    fun moveItem(fromPos: Int, toPos: Int) {
        if (fromPos in productList.indices && toPos in productList.indices) {
            Collections.swap(productList, fromPos, toPos)
            notifyItemMoved(fromPos, toPos)
        }
    }

    fun removeItem(position: Int) {
        if (position in productList.indices) {
            productList.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun getItem(position: Int): Product? {
        return if (position in productList.indices) productList[position] else null
    }

    fun getItems(): List<Product> = productList

    override fun getItemViewType(position: Int): Int {
        if (isLoading) return VIEW_TYPE_SKELETON
        return if (isGridView) VIEW_TYPE_GRID else VIEW_TYPE_LIST
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_SKELETON -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_skeleton, parent, false)
                SkeletonViewHolder(view)
            }
            VIEW_TYPE_GRID -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_grid, parent, false)
                ProductViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product_list, parent, false)
                ProductViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ProductViewHolder && !isLoading && position < productList.size) {
            holder.bind(productList[position], onAddToCartClick)
        }
    }

    override fun getItemCount(): Int {
        return if (isLoading) 3 else productList.size
    }

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productImage: ImageView = itemView.findViewById(R.id.productImage)
        private val productName: TextView = itemView.findViewById(R.id.productName)
        private val productPrice: TextView = itemView.findViewById(R.id.productPrice)
        private val btnAddToCart: View = itemView.findViewById(R.id.btnAddToCart)
        private val productCategory: TextView? = itemView.findViewById(R.id.productCategory)
        private val productRating: RatingBar? = itemView.findViewById(R.id.productRating)

        fun bind(product: Product, onAddToCartClick: (Product) -> Unit) {
            productImage.setImageResource(product.imageRes)
            productName.text = product.name
            productPrice.text = String.format(Locale.getDefault(), "$%.2f", product.price)
            productCategory?.text = product.category
            productRating?.rating = product.rating

            if (btnAddToCart is Button) {
                btnAddToCart.text = if (product.inCart) "In Cart" else "Add to Cart"
                btnAddToCart.isEnabled = !product.inCart
            } else if (btnAddToCart is ImageButton) {
                btnAddToCart.setImageResource(if (product.inCart) android.R.drawable.checkbox_on_background else android.R.drawable.ic_input_add)
                btnAddToCart.isEnabled = !product.inCart
            }

            btnAddToCart.setOnClickListener { onAddToCartClick(product) }
        }
    }

    class SkeletonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    class ProductDiffCallback(
        private val oldList: List<Product>,
        private val newList: List<Product>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].id == newList[newItemPosition].id
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }
}
