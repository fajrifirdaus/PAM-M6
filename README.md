# 📰 News Reader App - Tugas 6 PAM  

**Nama:** Muhammad Fajri Firdaus  
**NIM:** 123140050  
**Mata Kuliah:** IF25-22017 Pengembangan Aplikasi Mobile  

---

## 📋 Deskripsi  

News Reader merupakan aplikasi pembaca data berbasis **Kotlin Multiplatform (KMP)** dan **Compose Multiplatform**. Pada Tugas 6 ini, fokus utama adalah implementasi **Networking dan REST API** menggunakan **Ktor Client** untuk mengambil data dari **JSONPlaceholder**.  

Aplikasi ini menerapkan **Repository Pattern**, pengelolaan **UI State (Loading, Success, Error)**, serta fitur pencarian dan filter data.

---

## 🎬 Demo Aplikasi

<p align="center">
  <a href="https://drive.google.com/file/d/1O2W4PgA7j56NlFGBq89d7Q8samDO_i51/view?usp=sharing">
    <img src="https://img.shields.io/badge/▶%20Tonton%20Demo-Google%20Drive-4285F4?style=for-the-badge&logo=googledrive&logoColor=white" alt="Demo Google Drive"/>
  </a>
</p>

---

## 🗂️ Struktur Folder 

```composeApp/src/commonMain/kotlin/org/example/project/
├── App.kt
├── model/
│ ├── Post.kt
│ └── UiState.kt
├── network/
│ ├── ApiConfig.kt
│ ├── HttpClientFactory.kt
│ └── ApiService.kt
├── repository/
│ └── PostRepository.kt
├── viewmodel/
│ └── PostViewModel.kt
├── components/
│ └── SharedComponents.kt
├── screens/
│ ├── PostListScreen.kt
│ ├── PostDetailScreen.kt
│ └── FavoritesScreen.kt
└── navigation/
├── Screen.kt
└── AppNavigation.kt
```

---

## ✅ Fitur yang Diimplementasikan  

### 1. API Integration (Ktor Client)  
- Menggunakan **Ktor Client** dengan konfigurasi JSON, Logging, dan Timeout  
- Base URL mengarah ke JSONPlaceholder  
- Request menggunakan HTTP GET  
- Implementasi di `HttpClientFactory.kt` dan `ApiService.kt`  

---

### 2. Data Parsing (Kotlinx Serialization)  
- Data class menggunakan `@Serializable`  
- Struktur sesuai dengan response JSON API  
- Konfigurasi:
  - `ignoreUnknownKeys = true`  
  - `coerceInputValues = true`  
- Implementasi di `Post.kt`  

---

### 3. UI States  

| State | Tampilan | Kondisi |
|------|---------|--------|
| **Loading** | Progress Indicator | Saat data sedang diambil |
| **Success** | LazyColumn daftar data | Data berhasil dimuat |
| **Error** | Pesan error + Retry | Gagal mengambil data |

---

### 4. Repository Pattern  
- `PostRepository` sebagai penghubung antara API dan ViewModel  
- Response dibungkus dalam `Result<T>`  
- Error handling lebih terstruktur  
- Implementasi di `PostRepository.kt`  

---

### 5. Fitur Tambahan  

| Fitur | Implementasi |
|------|-------------|
| 🔍 Search | Pencarian dengan debounce |
| 🏷️ Filter | Berdasarkan userId |
| ⭐ Favorit | Menyimpan data pilihan |
| 🔄 Refresh | Reload data |
| 🌙 Dark Mode | Tema gelap/terang |

---

## 🌐 API yang Digunakan  

Menggunakan JSONPlaceholder:  

https://jsonplaceholder.typicode.com  

| Endpoint | Method | Fungsi |
|---------|--------|-------|
| `/posts` | GET | Mengambil semua data |
| `/posts/{id}` | GET | Detail data |
| `/posts?userId={id}` | GET | Filter berdasarkan user |

---

## 🛠️ Tech Stack  

| Komponen | Teknologi |
|----------|----------|
| Language | Kotlin Multiplatform |
| UI | Compose Multiplatform |
| HTTP Client | Ktor Client |
| JSON Parsing | Kotlinx Serialization |
| Navigation | Navigation Compose |
| Architecture | MVVM + Repository Pattern |
| API | JSONPlaceholder |

---

## 📦 Dependencies  

```toml
[versions]
ktor = "3.1.3"
kotlinxSerialization = "1.8.1"
navigationCompose = "2.9.0-beta01"

[libraries]
ktor-client-core = { module = "io.ktor:ktor-client-core", version.ref = "ktor" }
ktor-client-android = { module = "io.ktor:ktor-client-android", version.ref = "ktor" }
ktor-client-content-negotiation = { module = "io.ktor:ktor-client-content-negotiation", version.ref = "ktor" }
ktor-client-logging = { module = "io.ktor:ktor-client-logging", version.ref = "ktor" }
ktor-serialization-json = { module = "io.ktor:ktor-serialization-kotlinx-json", version.ref = "ktor" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinxSerialization" }
androidx-navigation-compose = { module = "androidx.navigation:navigation-compose", version.ref = "navigationCompose" }
```

📊 Implementasi Komponen

| Komponen | Implementasi |
|----------|----------|
| API Integration | Ktor Client dengan JSON, Logging, Timeout |
| Data Parsing | Data class sesuai JSON |
| UI States | Sealed class (Loading, Success, Error) |
| Architecture |	MVVM + Repository Pattern |
| Code Quality	| Modular dan clean code |
| Bonus	| Favorit menggunakan StateFlow |

📌 Catatan

Aplikasi ini masih dapat dikembangkan lebih lanjut, seperti:

Penyimpanan lokal (DataStore / SQLDelight)
Pagination
Offline caching

© 2026 · IF25-22017 · Institut Teknologi Sumatera
