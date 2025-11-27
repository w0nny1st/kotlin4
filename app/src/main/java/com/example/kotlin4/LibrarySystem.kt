package com.example.kotlin4.library

interface BookOperations {
    fun addBook(book: Book)
    fun removeBook(bookId: String)
    fun findBook(bookId: String): Book?
}

interface UserOperations {
    fun borrowBook(bookId: String, userId: String)
    fun returnBook(bookId: String)
    fun getBorrowedBooks(userId: String): List<Book>
}

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val isAvailable: Boolean = true,
    val borrowedBy: String? = null
)

class BookManager : BookOperations {
    private val books = mutableMapOf<String, Book>()

    override fun addBook(book: Book) {
        books[book.id] = book
    }

    override fun removeBook(bookId: String) {
        books.remove(bookId)
    }

    override fun findBook(bookId: String): Book? {
        return books[bookId]
    }

    fun getAllBooks(): List<Book> {
        return books.values.toList()
    }

    fun getAvailableBooks(): List<Book> {
        return books.values.filter { it.isAvailable }
    }
}

class UserManager(private val bookManager: BookManager) : UserOperations {
    private val borrowedBooks = mutableMapOf<String, MutableList<Book>>()

    override fun borrowBook(bookId: String, userId: String) {
        val book = bookManager.findBook(bookId)
        book?.let {
            if (it.isAvailable) {
                val updatedBook = it.copy(isAvailable = false, borrowedBy = userId)
                bookManager.addBook(updatedBook)
                borrowedBooks.getOrPut(userId) { mutableListOf() }.add(updatedBook)
            }
        }
    }

    override fun returnBook(bookId: String) {
        val book = bookManager.findBook(bookId)
        book?.let {
            val updatedBook = it.copy(isAvailable = true, borrowedBy = null)
            bookManager.addBook(updatedBook)
            borrowedBooks[it.borrowedBy]?.remove(it)
        }
    }

    override fun getBorrowedBooks(userId: String): List<Book> {
        return borrowedBooks[userId] ?: emptyList()
    }
}

class Reader(
    private val userId: String,
    private val userName: String,
    userOperations: UserOperations
) : UserOperations by userOperations {

    fun getReaderInfo(): String {
        return "Читатель: $userName (ID: $userId)"
    }
}

class Administrator(
    private val adminId: String,
    private val adminName: String,
    bookOperations: BookOperations,
    userOperations: UserOperations
) : BookOperations by bookOperations, UserOperations by userOperations {

    fun getAdminInfo(): String {
        return "Администратор: $adminName (ID: $adminId)"
    }
}

class LibraryManager {
    private val bookManager = BookManager()
    private val userManager = UserManager(bookManager)

    fun createReader(userId: String, userName: String): Reader {
        return Reader(userId, userName, userManager)
    }

    fun createAdmin(adminId: String, adminName: String): Administrator {
        return Administrator(adminId, adminName, bookManager, userManager)
    }

    fun getAllBooks(): List<Book> {
        return bookManager.getAllBooks()
    }

    fun getAvailableBooks(): List<Book> {
        return bookManager.getAvailableBooks()
    }

    fun addBook(book: Book) {
        bookManager.addBook(book)
    }
}