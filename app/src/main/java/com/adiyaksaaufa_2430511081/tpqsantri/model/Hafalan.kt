package com.adiyaksaaufa_2430511081.tpqsantri.model

// Model untuk tabel hafalan
data class Hafalan(
    val id: Int = 0,
    val santriId: Int,
    val surah: String,
    val ayatDari: Int,
    val ayatKe: Int,
    val nilai: Int,
    val tgl: String
)
