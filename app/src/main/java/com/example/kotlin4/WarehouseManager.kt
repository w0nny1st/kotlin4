package com.example.kotlin4.warehouse

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val quantity: Int,
    val category: String
)

class CategoryLoader {
    private val categoryData = mapOf(
        "fruits" to listOf(
            Product("f1", "Яблоки", 50.0, 100, "fruits"),
            Product("f2", "Бананы", 70.0, 80, "fruits"),
            Product("f3", "Апельсины", 60.0, 60, "fruits"),
            Product("f4", "Груши", 55.0, 70, "fruits")
        ),
        "vegetables" to listOf(
            Product("v1", "Морковь", 30.0, 150, "vegetables"),
            Product("v2", "Картофель", 25.0, 200, "vegetables"),
            Product("v3", "Помидоры", 80.0, 90, "vegetables"),
            Product("v4", "Огурцы", 45.0, 120, "vegetables")
        ),
        "drinks" to listOf(
            Product("d1", "Сок", 45.0, 120, "drinks"),
            Product("d2", "Вода", 20.0, 300, "drinks"),
            Product("d3", "Газировка", 35.0, 150, "drinks"),
            Product("d4", "Чай", 40.0, 180, "drinks")
        )
    )

    fun loadCategory(categoryName: String): List<Product> {
        Thread.sleep(1000)
        return categoryData[categoryName] ?: emptyList()
    }
}

class WarehouseManager {
    private val categoryLoader = CategoryLoader()

    val fruits: List<Product> by lazy {
        println("⏳ Первый доступ к категории 'fruits' - начинаем загрузку...")
        categoryLoader.loadCategory("fruits")
    }

    val vegetables: List<Product> by lazy {
        println("⏳ Первый доступ к категории 'vegetables' - начинаем загрузку...")
        categoryLoader.loadCategory("vegetables")
    }

    val drinks: List<Product> by lazy {
        println("⏳ Первый доступ к категории 'drinks' - начинаем загрузку...")
        categoryLoader.loadCategory("drinks")
    }

    fun getAllProducts(): List<Product> {
        return fruits + vegetables + drinks
    }

    fun getProductInfo(productId: String): Product? {
        return getAllProducts().find { it.id == productId }
    }

    fun getCategoryStats(): Map<String, Int> {
        return mapOf(
            "fruits" to fruits.size,
            "vegetables" to vegetables.size,
            "drinks" to drinks.size
        )
    }
}