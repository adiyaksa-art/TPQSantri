package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Hafalan
import java.util.Calendar

// Activity untuk menambah atau mengedit hafalan santri
class FormHafalanActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SANTRI_ID = "extra_santri_id"
        const val EXTRA_HAFALAN_ID = "extra_hafalan_id"
    }

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var spinnerSurah: Spinner // <--- Sudah diganti jadi Spinner
    private lateinit var inputAyatDari: EditText
    private lateinit var inputAyatKe: EditText
    private lateinit var inputNilai: EditText
    private lateinit var inputTgl: EditText
    private lateinit var btnSimpan: Button

    private var santriId: Int = -1
    private var hafalanId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_hafalan)

        dbHelper = DatabaseHelper(this)
        spinnerSurah = findViewById(R.id.spinnerSurah) // <--- Cocokkan dengan ID di XML kamu
        inputAyatDari = findViewById(R.id.inputAyatDari)
        inputAyatKe = findViewById(R.id.inputAyatKe)
        inputNilai = findViewById(R.id.inputNilai)
        inputTgl = findViewById(R.id.inputTgl)
        btnSimpan = findViewById(R.id.btnSimpanHafalan)

        santriId = intent.getIntExtra(EXTRA_SANTRI_ID, -1)
        hafalanId = intent.getIntExtra(EXTRA_HAFALAN_ID, -1)

        // Muat daftar 114 Surah ke dalam Spinner
        muatSpinnerSurah()

        // Klik field tanggal -> tampilkan DatePickerDialog
        inputTgl.isFocusable = false
        inputTgl.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                inputTgl.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        if (hafalanId != -1) {
            title = "Edit Hafalan"
            isiFormDenganDataLama()
        } else {
            title = "Tambah Hafalan"
        }

        btnSimpan.setOnClickListener { simpanHafalan() }
    }

    private fun muatSpinnerSurah() {
        val daftarSurah = listOf(
            "1. Al-Fatihah", "2. Al-Baqarah", "3. Ali 'Imran", "4. An-Nisa'", "5. Al-Ma'idah",
            "6. Al-An'am", "7. Al-A'raf", "8. Al-Anfal", "9. At-Taubah", "10. Yunus",
            "11. Hud", "12. Yusuf", "13. Ar-Ra'd", "14. Ibrahim", "15. Al-Hijr",
            "16. An-Nahl", "17. Al-Isra'", "18. Al-Kahfi", "19. Maryam", "20. Taha",
            "21. Al-Anbiya'", "22. Al-Hajj", "23. Al-Mu'minun", "24. An-Nur", "25. Al-Furqan",
            "26. Asy-Syu'ara'", "27. An-Naml", "28. Al-Qasas", "29. Al-Ankabut", "30. Ar-Rum",
            "31. Luqman", "32. As-Sajdah", "33. Al-Ahzab", "34. Saba'", "35. Fatir",
            "36. Ya Sin", "37. As-Saffat", "38. Sad", "39. Az-Zumar", "40. Ghafir",
            "41. Fussilat", "42. Asy-Syura", "43. Az-Zukhruf", "44. Ad-Dukhan", "45. Al-Jasiyah",
            "46. Al-Ahqaf", "47. Muhammad", "48. Al-Fath", "49. Al-Hujurat", "50. Qaf",
            "51. Az-Zariyat", "52. At-Tur", "53. An-Najm", "54. Al-Qamar", "55. Ar-Rahman",
            "56. Al-Waqi'ah", "57. Al-Hadid", "58. Al-Mujadilah", "59. Al-Hasyr", "60. Al-Mumtahanah",
            "61. As-Saff", "62. Al-Jumu'ah", "63. Al-Munafiqun", "64. At-Tagabun", "65. At-Talaq",
            "66. At-Tahrim", "67. Al-Mulk", "68. Al-Qalam", "69. Al-Haqqah", "70. Al-Ma'arij",
            "71. Nuh", "72. Al-Jinn", "73. Al-Muzzammil", "74. Al-Muddassir", "75. Al-Qiyamah",
            "76. Al-Insan", "77. Al-Mursalat", "78. An-Naba'", "79. An-Nazi'at", "80. 'Abasa",
            "81. At-Takwir", "82. Al-Infitar", "83. Al-Mutaffifin", "84. Al-Insyiqaq", "85. Al-Buruj",
            "86. At-Tariq", "87. Al-A'la", "88. Al-Gasyiyah", "89. Al-Fajr", "90. Al-Balad",
            "91. Asy-Syams", "92. Al-Lail", "93. Ad-Duha", "94. Asy-Syarh", "95. At-Tin",
            "96. Al-'Alaq", "97. Al-Qadr", "98. Al-Bayyinah", "99. Az-Zalzalah", "100. Al-'Adiyat",
            "101. Al-Qari'ah", "102. At-Takasur", "103. Al-'Asr", "104. Al-Humazah", "105. Al-Fil",
            "106. Quraisy", "107. Al-Ma'un", "108. Al-Kausar", "109. Al-Kafirun", "110. An-Nasr",
            "111. Al-Lahab", "112. Al-Ikhlas", "113. Al-Falaq", "114. An-Nas"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, daftarSurah)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSurah.adapter = adapter
    }

    private fun isiFormDenganDataLama() {
        val hafalan = dbHelper.getHafalanById(hafalanId) ?: return

        // Logika mencocokkan Surah lama di dalam Spinner
        val adapter = spinnerSurah.adapter
        for (i in 0 until adapter.count) {
            if (adapter.getItem(i).toString() == hafalan.surah) {
                spinnerSurah.setSelection(i)
                break
            }
        }

        inputAyatDari.setText(hafalan.ayatDari.toString())
        inputAyatKe.setText(hafalan.ayatKe.toString())
        inputNilai.setText(hafalan.nilai.toString())
        inputTgl.setText(hafalan.tgl)
    }

    private fun simpanHafalan() {
        // Ambil teks dari Spinner yang sedang dipilih
        val surah = spinnerSurah.selectedItem.toString()
        val ayatDariTeks = inputAyatDari.text.toString().trim()
        val ayatKeTeks = inputAyatKe.text.toString().trim()
        val nilaiTeks = inputNilai.text.toString().trim()
        val tgl = inputTgl.text.toString().trim()

        if (surah.isEmpty() || ayatDariTeks.isEmpty() || ayatKeTeks.isEmpty() ||
            nilaiTeks.isEmpty() || tgl.isEmpty()
        ) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (hafalanId == -1) {
            dbHelper.insertHafalan(
                Hafalan(
                    santriId = santriId,
                    surah = surah,
                    ayatDari = ayatDariTeks.toInt(),
                    ayatKe = ayatKeTeks.toInt(),
                    nilai = nilaiTeks.toInt(),
                    tgl = tgl
                )
            )
            Toast.makeText(this, "Hafalan berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        } else {
            dbHelper.updateHafalan(
                Hafalan(
                    id = hafalanId,
                    santriId = santriId,
                    surah = surah,
                    ayatDari = ayatDariTeks.toInt(),
                    ayatKe = ayatKeTeks.toInt(),
                    nilai = nilaiTeks.toInt(),
                    tgl = tgl
                )
            )
            Toast.makeText(this, "Hafalan berhasil diubah", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}