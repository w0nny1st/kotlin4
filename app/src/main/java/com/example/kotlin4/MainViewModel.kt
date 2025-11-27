package com.example.kotlin4

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.kotlin4.data.AppDatabase
import com.example.kotlin4.data.BookEntity
import com.example.kotlin4.repository.BookRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val bookRepository: BookRepository

    init {
        val database = AppDatabase.getInstance(application.applicationContext)
        bookRepository = BookRepository(database.bookDao())
    }

    private val _books = MutableLiveData<List<BookEntity>>()
    val books: LiveData<List<BookEntity>> = _books

    private val _roomStatus = MutableLiveData<String>("Room не инициализирован")
    val roomStatus: LiveData<String> = _roomStatus

    fun initializeDemoBooks() {
        viewModelScope.launch {
            try {
                // Сначала очистим старые данные
                bookRepository.deleteAllBooks()

                val demoBooks = listOf(
                    BookEntity("1", "Война и мир", "Лев Толстой"),
                    BookEntity("2", "Преступление и наказание", "Фёдор Достоевский"),
                    BookEntity("3", "Мастер и Маргарита", "Михаил Булгаков")
                )

                demoBooks.forEach { bookRepository.insertBook(it) }
                _roomStatus.postValue("✅ Демо-данные Room загружены!")
            } catch (e: Exception) {
                _roomStatus.postValue("❌ Ошибка Room: ${e.message}")
            }
        }
    }

    fun loadBooks() {
        viewModelScope.launch {
            try {
                bookRepository.getAllBooks().collect { booksList ->
                    _books.postValue(booksList)
                    _roomStatus.postValue("✅ Данные из Room: ${booksList.size} книг")
                }
            } catch (e: Exception) {
                _roomStatus.postValue("❌ Ошибка загрузки: ${e.message}")
            }
        }
    }

    fun addBook(title: String, author: String) {
        viewModelScope.launch {
            try {
                val newBook = BookEntity(
                    id = System.currentTimeMillis().toString(),
                    title = title,
                    author = author
                )
                bookRepository.insertBook(newBook)
                _roomStatus.postValue("✅ Книга '$title' добавлена!")
            } catch (e: Exception) {
                _roomStatus.postValue("❌ Ошибка добавления: ${e.message}")
            }
        }
    }

    fun clearBooks() {
        viewModelScope.launch {
            try {
                bookRepository.deleteAllBooks()
                _roomStatus.postValue("✅ Все книги удалены!")
            } catch (e: Exception) {
                _roomStatus.postValue("❌ Ошибка удаления: ${e.message}")
            }
        }
    }
    fun insertBook(book: BookEntity) {
        viewModelScope.launch {
            try {
                bookRepository.insertBook(book)
                _roomStatus.postValue("✅ Книга '${book.title}' добавлена!")
            } catch (e: Exception) {
                _roomStatus.postValue("❌ Ошибка добавления: ${e.message}")
            }
        }
    }
}