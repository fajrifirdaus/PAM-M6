package org.example.project.data.repository

import org.example.project.data.api.NewsApi
import org.example.project.data.cache.ArticleCache
import org.example.project.model.news.Article

// ═══════════════════════════════════════════════════
// NEWS REPOSITORY — Repository Pattern
// ─────────────────────────────────────────────────
// Memisahkan data source (API + Cache) dari ViewModel.
// ViewModel hanya tahu "minta data ke Repository",
// tidak peduli dari mana asalnya.
//
// Flow pengambilan data:
//   1. Cek cache → valid? → return cache
//   2. Fetch dari API → sukses? → simpan ke cache, return
//   3. Fetch gagal + ada cache → return cache lama (offline mode)
//   4. Fetch gagal + no cache → return Error
// ═══════════════════════════════════════════════════

class NewsRepository(
    private val api: NewsApi,
    private val cache: ArticleCache = ArticleCache()
) {

    // ── GET semua artikel ──
    suspend fun getArticles(forceRefresh: Boolean = false): Result<List<Article>> {
        // 1. Cek cache jika tidak dipaksa refresh
        if (!forceRefresh && cache.isListCacheValid()) {
            return Result.success(cache.getArticles())
        }

        // 2. Fetch dari API
        return try {
            val articles = api.getAllArticles()
            cache.saveArticles(articles)
            Result.success(articles)
        } catch (e: Exception) {
            // 3. Fallback ke cache lama jika ada
            if (cache.hasArticles()) {
                Result.success(cache.getArticles())
            } else {
                Result.failure(e)
            }
        }
    }

    // ── GET detail artikel by ID ──
    suspend fun getArticleById(id: Int, forceRefresh: Boolean = false): Result<Article> {
        // 1. Cek cache detail
        if (!forceRefresh && cache.isDetailCacheValid(id)) {
            cache.getArticle(id)?.let { return Result.success(it) }
        }

        // 2. Cek cache list (mungkin sudah ada)
        if (!forceRefresh) {
            cache.getArticles().find { it.id == id }?.let {
                cache.saveArticle(it)
                return Result.success(it)
            }
        }

        // 3. Fetch dari API
        return try {
            val article = api.getArticleById(id)
            cache.saveArticle(article)
            Result.success(article)
        } catch (e: Exception) {
            cache.getArticle(id)?.let { Result.success(it) }
                ?: Result.failure(e)
        }
    }

    // ── POST artikel baru (simulasi) ──
    suspend fun createArticle(title: String, content: String): Result<Article> =
        try {
            val article = api.createArticle(title, content)
            Result.success(article)
        } catch (e: Exception) {
            Result.failure(e)
        }

    // ── Cache info untuk debugging / Settings screen ──
    fun getCacheInfo() = cache.getCacheInfo()

    fun clearCache() = cache.clearAll()
}
