package com.example.authdemo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomePage(
    modifier: Modifier = Modifier,
    authVM: AuthViewModel,
    booksVM: BooksViewModel,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var bookTitle by remember { mutableStateOf("") }
    val authStatus by authVM.status.collectAsState()
    val booksStatus by booksVM.status.collectAsState()
    val books by booksVM.books.collectAsState()

    val authBtns = listOf("Login", "Register", "Logout", "Get User", "Clear Token")

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ---------- Auth section ----------
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Email") },
                            value = email,
                            onValueChange = { email = it }
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Password") },
                            value = password,
                            onValueChange = { password = it }
                        )
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(authBtns.size) {
                                Button(
                                    onClick = {
                                        when (authBtns[it]) {
                                            "Login" -> authVM.login(email, password)
                                            "Register" -> authVM.register(email, password)
                                            "Logout" -> authVM.logout()
                                            "Get User" -> authVM.getCurrentUser()
                                            "Clear Token" -> authVM.clearAccessTokenForTest()
                                        }
                                    }
                                ) {
                                    Text(authBtns[it])
                                }
                            }
                        }
                        Text(authStatus, modifier = Modifier.fillMaxWidth().padding(8.dp))
                    }
                }
            }

            // ---------- Books section ----------
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("書單", fontSize = 18.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                modifier = Modifier.weight(1f),
                                label = { Text("書名") },
                                value = bookTitle,
                                onValueChange = { bookTitle = it }
                            )
                            Button(onClick = {
                                if (bookTitle.isNotBlank()) {
                                    booksVM.addBook(bookTitle)
                                    bookTitle = ""
                                }
                            }) {
                                Text("新增")
                            }
                        }
                        Button(modifier = Modifier.fillMaxWidth(), onClick = { booksVM.loadBooks() }) {
                            Text("載入書單")
                        }
                        if (booksStatus.isNotEmpty()) {
                            Text(booksStatus, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            items(books) { book ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(book.title, fontSize = 16.sp)
                        if (book.author != null) Text(book.author, fontSize = 14.sp)
                        Text("狀態：${book.status}", fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("unread", "reading", "read").forEach { s ->
                                Button(onClick = { booksVM.updateStatus(book.id, s) }) {
                                    Text(s, fontSize = 10.sp)
                                }
                            }
                            Button(onClick = { booksVM.deleteBook(book.id) }) {
                                Text("刪除", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
