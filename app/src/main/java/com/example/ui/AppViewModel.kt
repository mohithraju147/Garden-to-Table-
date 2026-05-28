package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.Order
import com.example.data.OrderItem
import com.example.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(private val repository: AppRepository) : ViewModel() {

    // Active Category Filter for Customers: "All", "Vegetables", "Flowers"
    val selectedCategory = MutableStateFlow("All")

    // Products Flow
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered Products for Customer Storefront
    val filteredProducts: StateFlow<List<Product>> = combine(
        allProducts,
        selectedCategory
    ) { products, category ->
        if (category == "All") products else products.filter { it.category == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart state: Map of Product -> Quantity
    val cart = MutableStateFlow<Map<Product, Int>>(emptyMap())

    // Total cost in ₹
    val cartTotal: StateFlow<Double> = cart.map { cartMap ->
        cartMap.entries.sumOf { it.key.price * it.value }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // User profile state
    val userProfile: StateFlow<com.example.data.UserProfile?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Admin login state
    val isAdminLoggedIn = MutableStateFlow(false)

    // Checkout Fields
    val customerName = MutableStateFlow("")
    val customerPhone = MutableStateFlow("")
    val customerAddress = MutableStateFlow("")
    val deliverySlot = MutableStateFlow("Morning (7:00 AM - 10:00 AM)")
    val paymentMethod = MutableStateFlow("Cash/UPI on Delivery")

    // Orders Flow
    val allOrders: StateFlow<List<Order>> = repository.allOrders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Order Items Flow
    val allOrderItems: StateFlow<List<OrderItem>> = repository.allOrderItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Message showing status output
    val messageText = MutableStateFlow<String?>(null)

    init {
        // Seed database and observe profile to prefill checkout form
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile != null && profile.isLoggedIn) {
                    customerName.value = profile.name
                    customerPhone.value = profile.phone
                    customerAddress.value = profile.address
                }
            }
        }
    }

    // Login & save profile to database
    fun login(name: String, phone: String, address: String) {
        viewModelScope.launch {
            val profile = com.example.data.UserProfile(
                name = name,
                phone = phone,
                address = address,
                isLoggedIn = true
            )
            repository.saveUserProfile(profile)
            messageText.value = "👋 Welcome back, $name!"
        }
    }

    // Logout & clear profile
    fun logout() {
        viewModelScope.launch {
            repository.clearUserProfile()
            isAdminLoggedIn.value = false
            clearCart()
            messageText.value = "🔒 Safe Logout Completed!"
        }
    }

    // Admin Access trigger
    fun enterAdminMode() {
        isAdminLoggedIn.value = true
        messageText.value = "⚙️ Welcome back, Owner!"
    }

    fun exitAdminMode() {
        isAdminLoggedIn.value = false
    }

    // Checkout Form Validation
    fun isCheckoutValid(): Boolean {
        return customerName.value.trim().isNotEmpty() &&
                customerPhone.value.trim().length >= 10 &&
                customerAddress.value.trim().isNotEmpty()
    }

    // Add to cart
    fun addToCart(product: Product) {
        if (!product.inStock) return
        val current = cart.value.toMutableMap()
        val count = current[product] ?: 0
        current[product] = count + 1
        cart.value = current
    }

    // Remove or decrement from cart
    fun removeFromCart(product: Product) {
        val current = cart.value.toMutableMap()
        val count = current[product] ?: 0
        if (count > 1) {
            current[product] = count - 1
        } else {
            current.remove(product)
        }
        cart.value = current
    }

    // Clear whole cart
    fun clearCart() {
        cart.value = emptyMap()
    }

    // Submit Order
    fun checkout(onSuccess: () -> Unit) {
        if (!isCheckoutValid()) {
            messageText.value = "⚠️ Please fill all details correctly!"
            return
        }

        viewModelScope.launch {
            val list = cart.value.map { Pair(it.key, it.value) }
            val success = repository.createOrder(
                customerName = customerName.value,
                customerPhone = customerPhone.value,
                customerAddress = customerAddress.value,
                deliverySlot = deliverySlot.value,
                paymentMethod = paymentMethod.value,
                cartItems = list
            )
            if (success) {
                clearCart()
                // Clear form fields
                customerName.value = ""
                customerPhone.value = ""
                customerAddress.value = ""
                messageText.value = "🎉 Order Placed Successfully!"
                onSuccess()
            } else {
                messageText.value = "⚠️ Failed to place order. Cart has empty fields."
            }
        }
    }

    // Admin Stock Toggle
    fun toggleProductStock(productId: Int, inStock: Boolean) {
        viewModelScope.launch {
            repository.updateProductStock(productId, inStock)
        }
    }

    // Admin Update Price
    fun updateProductPrice(productId: Int, newPrice: Double) {
        viewModelScope.launch {
            repository.updateProductPrice(productId, newPrice)
        }
    }

    // Admin Add New Product
    fun addNewProduct(name: String, category: String, price: Double, unit: String, icon: String) {
        viewModelScope.launch {
            val product = Product(
                name = name,
                category = category,
                price = price,
                unit = unit,
                iconName = icon.ifEmpty { "🌾" }
            )
            repository.insertProduct(product)
            messageText.value = "✅ Restocked/Added: $name"
        }
    }

    // Admin Update Order Status
    fun updateOrderStatus(orderId: Int, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    fun dismissMessage() {
        messageText.value = null
    }
}

class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
