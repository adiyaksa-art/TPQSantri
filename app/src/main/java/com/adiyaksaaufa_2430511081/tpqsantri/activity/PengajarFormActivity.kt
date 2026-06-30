package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Pengajar

// Activity untuk menambah atau mengedit pengajar
class PengajarFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PENGAJAR_ID = "extra_pengajar_id"
    }

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var inputNama: EditText
    private lateinit var inputTelepon: EditText
    private lateinit var inputAlamat: EditText
    private lateinit var btnSimpan: Button

    private var pengajarId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengajar_form)

        dbHelper = DatabaseHelper(this)
        inputNama = findViewById(R.id.inputNamaPengajar)
        inputTelepon = findViewById(R.id.inputTeleponPengajar)
        inputAlamat = findViewById(R.id.inputAlamatPengajar)
        btnSimpan = findViewById(R.id.btnSimpanPengajar)

        pengajarId = intent.getIntExtra(EXTRA_PENGAJAR_ID, -1)

        if (pengajarId != -1) {
            title = "Edit Pengajar"
            isiFormDenganDataLama()
        } else {
            title = "Tambah Pengajar"
        }

        btnSimpan.setOnClickListener { simpanPengajar() }
    }

    private fun isiFormDenganDataLama() {
        val pengajar = dbHelper.getPengajarById(pengajarId) ?: return
        inputNama.setText(pengajar.nama)
        inputTelepon.setText(pengajar.telepon)
        inputAlamat.setText(pengajar.alamat)
    }

    private fun simpanPengajar() {
        val nama = inputNama.text.toString().trim()
        val telepon = inputTelepon.text.toString().trim()
        val alamat = inputAlamat.text.toString().trim()

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama pengajar wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (pengajarId == -1) {
            dbHelper.insertPengajar(Pengajar(nama = nama, telepon = telepon, alamat = alamat))
            Toast.makeText(this, "Pengajar berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        } else {
            dbHelper.updatePengajar(Pengajar(id = pengajarId, nama = nama, telepon = telepon, alamat = alamat))
            Toast.makeText(this, "Pengajar berhasil diubah", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}
