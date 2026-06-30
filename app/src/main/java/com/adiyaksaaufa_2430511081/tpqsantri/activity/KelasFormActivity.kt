package com.adiyaksaaufa_2430511081.tpqsantri.activity

import com.adiyaksaaufa_2430511081.tpqsantri.R
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Kelas
import com.adiyaksaaufa_2430511081.tpqsantri.model.Pengajar

// Activity untuk menambah atau mengedit kelas
class KelasFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_KELAS_ID = "extra_kelas_id"
    }

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var inputNamaKelas: EditText
    private lateinit var spinnerPengajar: Spinner
    private lateinit var btnSimpan: Button

    private var listPengajar: MutableList<Pengajar> = mutableListOf()
    private var kelasId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelas_form)

        dbHelper = DatabaseHelper(this)
        inputNamaKelas = findViewById(R.id.inputNamaKelas)
        spinnerPengajar = findViewById(R.id.spinnerPengajarKelas)
        btnSimpan = findViewById(R.id.btnSimpanKelas)

        kelasId = intent.getIntExtra(EXTRA_KELAS_ID, -1)

        muatSpinnerPengajar()

        if (kelasId != -1) {
            title = "Edit Kelas"
            isiFormDenganDataLama()
        } else {
            title = "Tambah Kelas"
        }

        btnSimpan.setOnClickListener { simpanKelas() }
    }

    private fun muatSpinnerPengajar() {
        listPengajar = dbHelper.getAllPengajar()
        val namaPengajarList = listPengajar.map { it.nama }

        // --- INI PERBAIKANNYA (Menambahkan kata 'android.' di depan R.layout) ---
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, namaPengajarList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerPengajar.adapter = adapter
    }

    private fun isiFormDenganDataLama() {
        val kelas = dbHelper.getKelasById(kelasId) ?: return
        inputNamaKelas.setText(kelas.namaKelas)
        val index = listPengajar.indexOfFirst { it.id == kelas.pengajarId }
        if (index >= 0) spinnerPengajar.setSelection(index)
    }

    private fun simpanKelas() {
        val namaKelas = inputNamaKelas.text.toString().trim()

        if (namaKelas.isEmpty()) {
            Toast.makeText(this, "Nama kelas wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }
        if (listPengajar.isEmpty()) {
            Toast.makeText(this, "Belum ada pengajar, tambahkan pengajar terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val pengajarTerpilih = listPengajar[spinnerPengajar.selectedItemPosition]

        if (kelasId == -1) {
            dbHelper.insertKelas(Kelas(namaKelas = namaKelas, pengajarId = pengajarTerpilih.id))
            Toast.makeText(this, "Kelas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        } else {
            dbHelper.updateKelas(Kelas(id = kelasId, namaKelas = namaKelas, pengajarId = pengajarTerpilih.id))
            Toast.makeText(this, "Kelas berhasil diubah", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}