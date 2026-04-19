package org.example.project.model.news

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ═══════════════════════════════════════════════════
// ARTICLE MODEL — JSON dari JSONPlaceholder /posts
// Mapped dari endpoint: jsonplaceholder.typicode.com/posts
// ═══════════════════════════════════════════════════

@Serializable
data class Article(
    val id: Int,
    @SerialName("userId")
    val userId: Int,
    val title: String,
    @SerialName("body")
    val content: String
) {
    // Helper: URL gambar dinamis via picsum.photos berdasarkan id
    val imageUrl: String
        get() = "https://picsum.photos/seed/$id/600/300"

    // Helper: nama sumber berita pseudo
    val sourceName: String
        get() = when (userId % 5) {
            0 -> "Kompas Digital"
            1 -> "Detik News"
            2 -> "CNN Indonesia"
            3 -> "Tribun Network"
            else -> "Antara News"
        }

    // Helper: kategori berdasarkan id
    val category: String
        get() = when (id % 6) {
            0 -> "Teknologi"
            1 -> "Bisnis"
            2 -> "Olahraga"
            3 -> "Kesehatan"
            4 -> "Pendidikan"
            else -> "Umum"
        }

    // Helper: estimasi waktu baca
    val readTime: String
        get() = "${(content.split(" ").size / 200).coerceAtLeast(1)} menit"
}
