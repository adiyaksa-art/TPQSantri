package com.adiyaksaaufa_2430511081.tpqsantri.model

// Model untuk tabel pengajar
data class Pengajar(
    val id: Int = 0,
    val nama: String,
    val telepon: String,
    val alamat: String,
    val username: String = "", // <-- Tambahan baru
    val password: String = ""  // <-- Tambahan baru
)
