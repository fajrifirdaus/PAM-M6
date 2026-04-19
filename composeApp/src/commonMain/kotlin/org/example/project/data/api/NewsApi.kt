package org.example.project.data.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import org.example.project.model.news.Article

// ═══════════════════════════════════════════════════
// NEWS API — Semua HTTP requests ke JSONPlaceholder
// Base URL: https://jsonplaceholder.typicode.com
//
// Endpoints yang digunakan:
//   GET /posts          → Semua artikel (100 items)
//   GET /posts/{id}     → Detail satu artikel
//   GET /posts?userId=1 → Artikel berdasarkan user (kategori)
//   POST /posts         → Buat artikel baru (simulasi)
// ═══════════════════════════════════════════════════

class NewsApi(private val client: HttpClient) {

    private val baseUrl = "https://jsonplaceholder.typicode.com"

    // GET semua artikel
    suspend fun getAllArticles(): List<Article> =
        client.get("$baseUrl/posts").body()

    // GET artikel by ID
    suspend fun getArticleById(id: Int): Article =
        client.get("$baseUrl/posts/$id").body()

    // GET artikel berdasarkan userId (digunakan sebagai kategori filter)
    suspend fun getArticlesByUser(userId: Int): List<Article> =
        client.get("$baseUrl/posts") {
            parameter("userId", userId)
        }.body()

    // POST - Buat artikel baru (JSONPlaceholder simulasi, tidak benar-benar tersimpan)
    suspend fun createArticle(title: String, content: String): Article =
        client.post("$baseUrl/posts") {
            contentType(ContentType.Application.Json)
            setBody(
                mapOf(
                    "title"  to title,
                    "body"   to content,
                    "userId" to 1
                )
            )
        }.body()
}
