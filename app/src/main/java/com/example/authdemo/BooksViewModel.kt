package com.example.authdemo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BooksViewModel(
    private val bookApi: BookApi,
) : ViewModel() {

    private val _books = MutableStateFlow<List<BookItem>>(emptyList())
    val books: StateFlow<List<BookItem>> = _books.asStateFlow()

    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status.asStateFlow()

    fun loadBooks() {
        viewModelScope.launch {
            try {
                val response = bookApi.getBooks()
                if (response.success && response.data != null) {
                    _books.value = response.data!!
                } else {
                    _status.value = "Error: ${response.error?.message}"
                }
            } catch (e: Exception) {
                _status.value = "Error: ${e.message}"
            }
        }
    }

    fun addBook(title: String) {
        viewModelScope.launch {
            try {
                val response = bookApi.createBook(BookCreate(title))
                if (response.success) {
                    _status.value = "Added: $title"
                    loadBooks()
                } else {
                    _status.value = "Error: ${response.error?.message}"
                }
            } catch (e: Exception) {
                _status.value = "Error: ${e.message}"
            }
        }
    }

    fun updateStatus(id: Int, status: String) {
        viewModelScope.launch {
            try {
                val response = bookApi.updateStatus(id, status)
                if (response.success) {
                    loadBooks()
                } else {
                    _status.value = "Error: ${response.error?.message}"
                }
            } catch (e: Exception) {
                _status.value = "Error: ${e.message}"
            }
        }
    }

    fun deleteBook(id: Int) {
        viewModelScope.launch {
            try {
                val response = bookApi.deleteBook(id)
                if (response.success) {
                    loadBooks()
                } else {
                    _status.value = "Error: ${response.error?.message}"
                }
            } catch (e: Exception) {
                _status.value = "Error: ${e.message}"
            }
        }
    }
}
