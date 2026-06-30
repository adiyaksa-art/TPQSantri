package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.adapter.KelasAdapter
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Kelas

// Activity untuk menampilkan dan mengelola daftar kelas
class KelasListActivity : AppCompatActivity(), KelasAdapter.OnKelasActionListener {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvKelas: RecyclerView
    private lateinit var fabTambah: FloatingActionButton
    private lateinit var adapter: KelasAdapter

    private var pengajarMap: MutableMap<Int, String> = mutableMapOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kelas_list)

        title = "Daftar Kelas"

        dbHelper = DatabaseHelper(this)
        rvKelas = findViewById(R.id.rvKelas)
        fabTambah = findViewById(R.id.fabTambahKelas)

        rvKelas.layoutManager = LinearLayoutManager(this)

        muatPengajarMap()
        adapter = KelasAdapter(dbHelper.getAllKelas(), pengajarMap, this)
        rvKelas.adapter = adapter

        fabTambah.setOnClickListener {
            startActivity(Intent(this, KelasFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        muatPengajarMap()
        adapter.updateData(dbHelper.getAllKelas())
    }

    private fun muatPengajarMap() {
        pengajarMap.clear()
        for (p in dbHelper.getAllPengajar()) {
            pengajarMap[p.id] = p.nama
        }
    }

    override fun onEditKelas(kelas: Kelas) {
        val intent = Intent(this, KelasFormActivity::class.java)
        intent.putExtra(KelasFormActivity.EXTRA_KELAS_ID, kelas.id)
        startActivity(intent)
    }

    override fun onHapusKelas(kelas: Kelas) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kelas")
            .setMessage("Hapus kelas \"${kelas.namaKelas}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deleteKelas(kelas.id)
                Toast.makeText(this, "Kelas berhasil dihapus", Toast.LENGTH_SHORT).show()
                adapter.updateData(dbHelper.getAllKelas())
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
