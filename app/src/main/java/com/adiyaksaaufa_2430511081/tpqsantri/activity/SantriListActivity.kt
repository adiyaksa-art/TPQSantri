package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.adiyaksaaufa_2430511081.tpqsantri.adapter.SantriAdapter
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Kelas
import com.adiyaksaaufa_2430511081.tpqsantri.model.Santri
import com.adiyaksaaufa_2430511081.tpqsantri.R

// Activity untuk menampilkan, mencari, memfilter, dan menghapus data santri.
// Tambah & edit santri dilempar ke FormSantriActivity, lihat detail ke DetailSantriActivity.
class SantriListActivity : AppCompatActivity(), SantriAdapter.OnSantriActionListener {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var rvSantri: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var spinnerFilterKelas: Spinner
    private lateinit var fabTambah: FloatingActionButton

    private lateinit var adapter: SantriAdapter

    private var listKelas: MutableList<Kelas> = mutableListOf()
    private var kelasMap: MutableMap<Int, String> = mutableMapOf()
    private var listSantriSemua: MutableList<Santri> = mutableListOf()

    private var kataPencarian: String = ""
    private var kelasIdTerpilih: Int = -1 // -1 artinya semua kelas

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_santri_list)

        dbHelper = DatabaseHelper(this)

        rvSantri = findViewById(R.id.rvSantri)
        searchView = findViewById(R.id.searchViewSantri)
        spinnerFilterKelas = findViewById(R.id.spinnerFilterKelas)
        fabTambah = findViewById(R.id.fabTambahSantri)

        rvSantri.layoutManager = LinearLayoutManager(this)

        muatDataKelas()
        muatDataSantri()

        adapter = SantriAdapter(listSantriSemua, kelasMap, this)
        rvSantri.adapter = adapter

        setupSpinnerKelas()
        setupSearchView()
        tampilkanFilteredList()

        // Tombol tambah -> buka FormSantriActivity tanpa extra id (mode tambah)
        fabTambah.setOnClickListener {
            val intent = Intent(this, FormSantriActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        muatDataKelas()
        muatDataSantri()
        setupSpinnerKelas()
        tampilkanFilteredList()
    }

    private fun muatDataKelas() {
        listKelas = dbHelper.getAllKelas()
        kelasMap.clear()
        for (kelas in listKelas) {
            kelasMap[kelas.id] = kelas.namaKelas
        }
    }

    private fun muatDataSantri() {
        listSantriSemua = dbHelper.getAllSantri()
    }

    // Mengisi Spinner filter kelas dengan opsi "Semua Kelas" + daftar kelas dari database
    private fun setupSpinnerKelas() {
        val namaKelasList = mutableListOf("Semua Kelas")
        for (kelas in listKelas) {
            namaKelasList.add(kelas.namaKelas)
        }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, namaKelasList)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilterKelas.adapter = spinnerAdapter

        spinnerFilterKelas.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                kelasIdTerpilih = if (position == 0) -1 else listKelas[position - 1].id
                tampilkanFilteredList()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                kelasIdTerpilih = -1
            }
        }
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                kataPencarian = query ?: ""
                tampilkanFilteredList()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                kataPencarian = newText ?: ""
                tampilkanFilteredList()
                return true
            }
        })
    }

    // Menggabungkan filter pencarian nama dan filter kelas, lalu menampilkan ke adapter
    private fun tampilkanFilteredList() {
        val hasil = mutableListOf<Santri>()
        for (santri in listSantriSemua) {
            val cocokNama = santri.nama.lowercase().contains(kataPencarian.lowercase())
            val cocokKelas = (kelasIdTerpilih == -1) || (santri.kelasId == kelasIdTerpilih)
            if (cocokNama && cocokKelas) {
                hasil.add(santri)
            }
        }
        adapter.updateData(hasil)
    }

    // Dialog konfirmasi sebelum menghapus data santri
    private fun tampilkanDialogHapus(santri: Santri) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Santri")
            .setMessage("Apakah Anda yakin ingin menghapus data santri \"${santri.nama}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deleteHafalanBySantriId(santri.id)
                dbHelper.deleteSantri(santri.id)
                Toast.makeText(this, "Santri berhasil dihapus", Toast.LENGTH_SHORT).show()
                muatDataSantri()
                tampilkanFilteredList()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // Klik item -> buka DetailSantriActivity, kirim id santri lewat Intent
    override fun onClickSantri(santri: Santri) {
        val intent = Intent(this, DetailSantriActivity::class.java)
        intent.putExtra(DetailSantriActivity.EXTRA_SANTRI_ID, santri.id)
        startActivity(intent)
    }

    // Tombol edit -> buka FormSantriActivity, kirim id santri lewat Intent (mode edit)
    override fun onEditSantri(santri: Santri) {
        val intent = Intent(this, FormSantriActivity::class.java)
        intent.putExtra(FormSantriActivity.EXTRA_SANTRI_ID, santri.id)
        startActivity(intent)
    }

    override fun onHapusSantri(santri: Santri) {
        tampilkanDialogHapus(santri)
    }
}
