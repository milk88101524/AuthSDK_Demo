package com.example.authdemo

import com.example.auth_sdk.model.ApiResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

// 使用已安裝 AuthPlugin 的 client，不需要手動帶 token
class BookApi(private val client: HttpClient) {

    suspend fun getBooks(): ApiResponse<List<BookItem>> =
        client.get("/books/get_books").body()

    suspend fun createBook(request: BookCreate): ApiResponse<BookItem> =
        client.post("/books/create_book") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun updateStatus(id: Int, status: String): ApiResponse<BookItem> =
        client.patch("/books/update_book_status/$id") {
            contentType(ContentType.Application.Json)
            setBody(BookStatusUpdate(status))
        }.body()

    suspend fun deleteBook(id: Int): ApiResponse<String> =
        client.delete("/books/delete_book/$id").body()
}
