package org.example.project.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.ui.states.UiState
import org.example.project.viewmodel.NewsViewModel

// ═══════════════════════════════════════════════════
// NEWS DETAIL SCREEN — Detail artikel
// Menerima articleId sebagai NavType.IntType argument
// ═══════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    articleId: Int,        // ← Argument dari NavHost
    viewModel: NewsViewModel,
    isDarkMode: Boolean,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(articleId) {
        viewModel.loadArticleDetail(articleId)
    }

    val chipBg   = if (isDarkMode) Color(0xFF60A5FA) else Color(0x220061FF)
    val chipText = if (isDarkMode) Color(0xFF0D1B2A) else Color(0xFF003D99)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Berita", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBackIosNew, "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            when (val detail = state.detailState) {

                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(16.dp))
                            Text("Memuat artikel...",
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                        }
                    }
                }

                is UiState.Success -> {
                    val article = detail.data

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // ── Hero image placeholder ──
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(heroColor(article.id, isDarkMode)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (article.category) {
                                    "Teknologi"  -> Icons.Rounded.Devices
                                    "Bisnis"     -> Icons.Rounded.ShowChart
                                    "Olahraga"   -> Icons.Rounded.EmojiEvents
                                    "Kesehatan"  -> Icons.Rounded.Favorite
                                    "Pendidikan" -> Icons.Rounded.School
                                    else         -> Icons.Rounded.Article
                                },
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(72.dp)
                            )
                            // ID badge
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
                                shape = RoundedCornerShape(50.dp),
                                color = Color.Black.copy(alpha = 0.35f)
                            ) {
                                Text(
                                    "ID: $articleId",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(20.dp)) {
                            // ── Kategori + waktu baca ──
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(50.dp), color = chipBg) {
                                    Text(
                                        article.category,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = chipText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Schedule, null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                                    Spacer(Modifier.width(4.dp))
                                    Text(article.readTime,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // ── Judul ──
                            Text(
                                text = article.title.replaceFirstChar { it.uppercase() },
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 30.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            // ── Sumber ──
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Article, null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    article.sourceName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 16.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            )

                            // ── Konten ──
                            Text(
                                text = article.content,
                                fontSize = 16.sp,
                                lineHeight = 26.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                            )

                            Spacer(Modifier.height(32.dp))
                        }
                    }
                }

                is UiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                Icons.Rounded.ErrorOutline, null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(detail.message,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Spacer(Modifier.height(24.dp))
                            Button(onClick = { viewModel.loadArticleDetail(articleId) },
                                shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Coba Lagi", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun heroColor(id: Int, isDark: Boolean): Color {
    val dark  = listOf(Color(0xFF1A3A5C), Color(0xFF1A3D2E), Color(0xFF3D1A1A),
                       Color(0xFF2E1A3D), Color(0xFF3D2E1A), Color(0xFF1A2E3D))
    val light = listOf(Color(0xFF4A90D9), Color(0xFF27AE60), Color(0xFFE74C3C),
                       Color(0xFF8E44AD), Color(0xFFE67E22), Color(0xFF16A085))
    return (if (isDark) dark else light)[id % 6]
}
