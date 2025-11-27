package com.example.kotlin4

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.kotlin4.data.BookEntity
import com.example.kotlin4.databinding.ActivityMainBinding
import com.example.kotlin4.library.Book
import com.example.kotlin4.library.LibraryManager
import com.example.kotlin4.warehouse.WarehouseManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val libraryManager = LibraryManager()
    private val warehouseManager = WarehouseManager()
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeData()
        initializeDemoData()

        viewModel.initializeDemoBooks()
    }

    private fun setupClickListeners() {
        binding.btnTask1.setOnClickListener {
            showTask1Demo()
        }

        binding.btnTask2.setOnClickListener {
            showTask2Demo()
        }

        binding.btnTask3.setOnClickListener {
            showTask3Demo()
        }

        binding.btnAddBook.setOnClickListener {
            addDemoBookToRoom()
        }

        binding.btnShowBooks.setOnClickListener {
            viewModel.loadBooks()
        }

        binding.btnClearBooks.setOnClickListener {
            viewModel.clearBooks()
        }
    }

    private fun observeData() {
        viewModel.books.observe(this) { books ->
            val booksText = if (books.isEmpty()) {
                "Нет книг в базе данных"
            } else {
                books.joinToString("\n") {
                    "- ${it.title} by ${it.author} ${if (it.isAvailable) "✅" else "📖"}"
                }
            }
            binding.tvRoomOutput.text = "Книги в Room:\n$booksText"
        }

        viewModel.roomStatus.observe(this) { status ->
            binding.tvRoomStatus.text = "Статус Room: $status"
        }
    }

    private fun initializeDemoData() {
        libraryManager.addBook(Book("1", "Война и мир", "Лев Толстой"))
        libraryManager.addBook(Book("2", "Преступление и наказание", "Фёдор Достоевский"))
        libraryManager.addBook(Book("3", "Мастер и Маргарита", "Михаил Булгаков"))
        libraryManager.addBook(Book("4", "Анна Каренина", "Лев Толстой"))
    }

    private fun showTask1Demo() {
        val reader = libraryManager.createReader("user1", "Иван Иванов")
        val admin = libraryManager.createAdmin("admin1", "Петр Петров")

        admin.addBook(Book("5", "Евгений Онегин", "Александр Пушкин"))

        reader.borrowBook("1", "user1")
        reader.borrowBook("2", "user1")

        reader.returnBook("1")

        val demoText = """
            📚 ЗАДАНИЕ 1: Библиотека с делегированием
            
            Созданы пользователи:
            ${reader.getReaderInfo()}
            ${admin.getAdminInfo()}
            
            Статистика библиотеки:
            📖 Всего книг: ${libraryManager.getAllBooks().size}
            ✅ Доступно: ${libraryManager.getAvailableBooks().size}
            📚 На руках: ${reader.getBorrowedBooks("user1").size}
            
            Действия:
            • Админ добавил новую книгу
            • Читатель взял 2 книги
            • Читатель вернул 1 книгу
            
            ✅ Делегирование работает:
            - Reader делегирует UserOperations
            - Admin делегирует BookOperations и UserOperations
        """.trimIndent()

        binding.tvTask1Output.text = demoText
        Toast.makeText(this, "Делегирование продемонстрировано!", Toast.LENGTH_SHORT).show()
    }

    private fun showTask2Demo() {
        lifecycleScope.launch {
            binding.tvTask2Output.text = "🔄 Загружаем данные склада..."
            delay(500)

            val stats = warehouseManager.getCategoryStats()
            val allProducts = warehouseManager.getAllProducts()

            val demoText = """
                🏭 ЗАДАНИЕ 2: Склад с ленивой загрузкой
                
                Статистика категорий (ленивая загрузка):
                🍎 Фрукты: ${stats["fruits"]} товаров
                🥦 Овощи: ${stats["vegetables"]} товаров  
                🥤 Напитки: ${stats["drinks"]} товаров
                
                Всего продуктов: ${allProducts.size}
                
                Примеры товаров:
                ${warehouseManager.fruits.take(3).joinToString("\n") { "  - ${it.name} (${it.price} руб.)" }}
                
                Особенности реализации:
                • Категории загружаются только при первом обращении
                • Используется делегированное свойство 'by lazy'
                • Данные кэшируются для повторного использования
                
                ✅ Ленивая загрузка работает корректно!
            """.trimIndent()

            binding.tvTask2Output.text = demoText
            Toast.makeText(this@MainActivity, "Ленивая загрузка выполнена!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showTask3Demo() {
        val demoText = """
            🗄️ ЗАДАНИЕ 3: Room + KSP
            
            Реализованные компоненты:
            
            ✅ BookEntity - класс сущности с аннотациями Room
            ✅ BookDao - интерфейс с запросами к базе данных  
            ✅ AppDatabase - абстрактный класс базы данных
            ✅ BookRepository - репозиторий для работы с данными
            ✅ MainViewModel - ViewModel с LiveData
            
            Используемые технологии:
            • Room Database
            • Kotlin Annotation Processing (kapt)
            • Coroutines Flow
            • MVVM архитектура
            • LiveData для наблюдения за изменениями
            
            Нажмите кнопки ниже для демонстрации работы Room!
        """.trimIndent()

        binding.tvTask3Output.text = demoText
    }

    private fun addDemoBookToRoom() {
        val newBook = BookEntity(
            id = "room_${System.currentTimeMillis()}",
            title = "Новая книга ${(System.currentTimeMillis() % 1000)}",
            author = "Автор"
        )

        viewModel.addBook(newBook.title, newBook.author)
    }
}