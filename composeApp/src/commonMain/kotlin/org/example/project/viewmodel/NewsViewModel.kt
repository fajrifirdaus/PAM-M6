package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.project.data.api.HttpClientFactory
import org.example.project.data.api.NewsApi
import org.example.project.data.cache.CacheInfo
import org.example.project.data.repository.NewsRepository
import org.example.project.model.news.Article
import org.example.project.ui.states.UiState

// ═══════════════════════════════════════════════════
// NEWS VIEWMODEL — Business Logic + UI State
// ═══════════════════════════════════════════════════

data class NewsScreenState(
    val articlesState:    UiState<List<Article>> = UiState.Loading,
    val detailState:      UiState<Article>       = UiState.Loading,
    val isRefreshing:     Boolean                = false,
    val searchQuery:      String                 = "",
    val selectedCategory: String                 = "Semua",
    val cacheInfo:        CacheInfo?             = null,
    val snackbarMessage:  String?                = null,
    val isFromCache:      Boolean                = false
)

class NewsViewModel : ViewModel() {

    private val client     = HttpClientFactory.create()
    private val api        = NewsApi(client)
    private val repository = NewsRepository(api)

    private val _state = MutableStateFlow(NewsScreenState())
    val state: StateFlow<NewsScreenState> = _state.asStateFlow()

    val categories = listOf("Semua", "Teknologi", "Bisnis", "Olahraga", "Kesehatan", "Pendidikan", "Umum")

    init { loadArticles() }

    fun loadArticles(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _state.update { it.copy(articlesState = UiState.Loading, isRefreshing = forceRefresh) }

            repository.getArticles(forceRefresh)
                .onSuccess { articles ->
                    val fromCache = !forceRefresh && repository.getCacheInfo().isValid
                    _state.update {
                        it.copy(
                            articlesState   = UiState.Success(articles),
                            isRefreshing    = false,
                            cacheInfo       = repository.getCacheInfo(),
                            isFromCache     = fromCache,
                            snackbarMessage = if (forceRefresh) "Berita diperbarui!" else null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            articlesState = UiState.Error(
                                error.message ?: "Gagal memuat berita. Periksa koneksi internet."
                            ),
                            isRefreshing  = false
                        )
                    }
                }
        }
    }

    fun refresh() = loadArticles(forceRefresh = true)

    fun loadArticleDetail(id: Int) {
        viewModelScope.launch {
            _state.update { it.copy(detailState = UiState.Loading) }
            repository.getArticleById(id)
                .onSuccess { article ->
                    _state.update { it.copy(detailState = UiState.Success(article)) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            detailState = UiState.Error(
                                error.message ?: "Gagal memuat detail artikel."
                            )
                        )
                    }
                }
        }
    }

    fun updateSearch(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: String) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun getFilteredArticles(articles: List<Article>): List<Article> {
        val query    = _state.value.searchQuery.lowercase().trim()
        val category = _state.value.selectedCategory
        return articles.filter { article ->
            val matchSearch = query.isEmpty() ||
                article.title.lowercase().contains(query) ||
                article.content.lowercase().contains(query) ||
                article.sourceName.lowercase().contains(query)
            val matchCategory = category == "Semua" || article.category == category
            matchSearch && matchCategory
        }
    }

    fun clearCache() {
        repository.clearCache()
        _state.update {
            it.copy(
                cacheInfo       = repository.getCacheInfo(),
                snackbarMessage = "Cache berhasil dihapus"
            )
        }
    }

    fun dismissSnackbar() {
        _state.update { it.copy(snackbarMessage = null) }
    }
    // Tidak override onCleared — client di-manage oleh KMP runtime
}
