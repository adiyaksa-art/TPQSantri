package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Kelas
import com.adiyaksaaufa_2430511081.tpqsantri.model.Santri
import com.adiyaksaaufa_2430511081.tpqsantri.R

// Activity untuk menambah santri baru ATAU mengedit santri yang sudah ada.
// Mode ditentukan dari ada/tidaknya EXTRA_SANTRI_ID yang dikirim lewat Intent.
class FormSantriActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SANTRI_ID = "extra_santri_id"
    }

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var inputNama: EditText
    private lateinit var inputTtl: EditText
    private lateinit var inputWali: EditText
    private lateinit var inputKontak: EditText
    private lateinit var spinnerKelas: Spinner
    private lateinit var btnSimpan: Button

    private var listKelas: MutableList<Kelas> = mutableListOf()
    private var santriId: Int = -1 // -1 berarti mode tambah santri baru

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_santri)

        dbHelper = DatabaseHelper(this)

        inputNama = findViewById(R.id.inputNamaSantri)
        inputTtl = findViewById(R.id.inputTtlSantri)
        inputWali = findViewById(R.id.inputWaliSantri)
        inputKontak = findViewById(R.id.inputKontakSantri)
        spinnerKelas = findViewById(R.id.spinnerKelasForm)
        btnSimpan = findViewById(R.id.btnSimpanSantri)

        // Ambil id santri dari Intent (sederhana, hanya kirim satu nilai Int)
        santriId = intent.getIntExtra(EXTRA_SANTRI_ID, -1)

        muatSpinnerKelas()

        if (santriId != -1) {
            title = "Edit Santri"
            isiFormDenganDataLama()
        } else {
            title = "Tambah Santri"
        }

        btnSimpan.setOnClickListener {
            simpanSantri()
        }
    }

    private fun muatSpinnerKelas() {
        listKelas = dbHelper.getAllKelas()
        val namaKelasList = listKelas.map { it.namaKelas }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, namaKelasList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerKelas.adapter = adapter
    }

    private fun isiFormDenganDataLama() {
        val santri = dbHelper.getSantriById(santriId) ?: return
        inputNama.setText(santri.nama)
        inputTtl.setText(santri.ttl)
        inputWali.setText(santri.wali)
        inputKontak.setText(santri.kontak)

        val indexKelas = listKelas.indexOfFirst { it.id == santri.kelasId }
        if (indexKelas >= 0) {
            spinnerKelas.setSelection(indexKelas)
        }
    }

    private fun simpanSantri() {
        val nama = inputNama.text.toString().trim()
        val ttl = inputTtl.text.toString().trim()
        val wali = inputWali.text.toString().trim()
        val kontak = inputKontak.text.toString().trim()

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama santri wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }
        if (listKelas.isEmpty()) {
            Toast.makeText(this, "Belum ada data kelas, tambahkan kelas terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val kelasTerpilih = listKelas[spinnerKelas.selectedItemPosition]

        if (santriId == -1) {
            // Mode tambah santri baru
            val santriBaru = Santri(
                nama = nama,
                ttl = ttl,
                wali = wali,
                kontak = kontak,
                kelasId = kelasTerpilih.id
            )
            dbHelper.insertSantri(santriBaru)
            Toast.makeText(this, "Santri berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        } else {
            // Mode edit data santri
            val santriUpdate = Santri(
                id = santriId,
                nama = nama,
                ttl = ttl,
                wali = wali,
                kontak = kontak,
                kelasId = kelasTerpilih.id
            )
            dbHelper.updateSantri(santriUpdate)
            Toast.makeText(this, "Data santri berhasil diubah", Toast.LENGTH_SHORT).show()
        }

        finish() // kembali ke SantriListActivity
    }
}
