package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AppRepository(private val db: AppDatabase) {

    val allProducts: Flow<List<Product>> = db.productDao().getAllProducts()
    val allOrders: Flow<List<Order>> = db.orderDao().getAllOrders()
    val allOrderItems: Flow<List<OrderItem>> = db.orderItemDao().getAllOrderItems()
    val userProfile: Flow<UserProfile?> = db.userProfileDao().getUserProfile()

    suspend fun saveUserProfile(profile: UserProfile) {
        db.userProfileDao().saveUserProfile(profile)
    }

    suspend fun clearUserProfile() {
        db.userProfileDao().clearUserProfile()
    }

    suspend fun checkAndSeedDatabase() {
        val currentProducts = allProducts.first()
        if (currentProducts.isEmpty()) {
            val defaultProducts = listOf(
                Product(name = "Cauliflower (Phool Gobi)", category = "Vegetables", price = 40.0, unit = "piece", iconName = "🥦"),
                Product(name = "Ladies Finger (Bhindi)", category = "Vegetables", price = 50.0, unit = "kg", iconName = "🥒"),
                Product(name = "Spinach (Palak)", category = "Vegetables", price = 30.0, unit = "bundle", iconName = "🌿"),
                Product(name = "Marigold (Genda Phool)", category = "Flowers", price = 120.0, unit = "kg", iconName = "🌼"),
                Product(name = "Jasmine (Chameli)", category = "Flowers", price = 80.0, unit = "packet", iconName = "🌸"),
                Product(name = "Red Roses", category = "Flowers", price = 150.0, unit = "bundle", iconName = "🌹")
            )
            db.productDao().insertProducts(defaultProducts)
        }
    }

    suspend fun updateProductStock(productId: Int, inStock: Boolean) {
        db.productDao().updateStock(productId, inStock)
    }

    suspend fun updateProductPrice(productId: Int, price: Double) {
        db.productDao().updatePrice(productId, price)
    }

    suspend fun insertProduct(product: Product) {
        db.productDao().insertProduct(product)
    }

    /**
     * Submits an order and returns whether successful.
     * Takes a list of Pair<Product, Int> (Product and selected quantity).
     */
    suspend fun createOrder(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        deliverySlot: String,
        paymentMethod: String,
        cartItems: List<Pair<Product, Int>>
    ): Boolean {
        if (cartItems.isEmpty()) return false

        val order = Order(
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            deliverySlot = deliverySlot,
            paymentMethod = paymentMethod
        )

        val orderId = db.orderDao().insertOrder(order).toInt()

        val orderItems = cartItems.map { (product, qty) ->
            OrderItem(
                orderId = orderId,
                productId = product.id,
                productName = product.name,
                quantity = qty,
                priceAtOrder = product.price
            )
        }

        db.orderItemDao().insertOrderItems(orderItems)
        return true
    }

    suspend fun updateOrderStatus(orderId: Int, status: String) {
        db.orderDao().updateOrderStatus(orderId, status)
    }

    fun getItemsForOrder(orderId: Int): Flow<List<OrderItem>> {
        return db.orderItemDao().getItemsForOrder(orderId)
    }
}
