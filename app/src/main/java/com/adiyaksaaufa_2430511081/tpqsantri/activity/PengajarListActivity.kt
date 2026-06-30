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
import com.adiyaksaaufa_2430511081.tpqsantri.adapter.PengajarAdapter
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Pengajar

// Activity untuk menampilkan dan mengelola daftar pengajar
class PengajarListActivity : AppCompatActivity(), PengajarAdapter.OnPengajarActionListener {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvPengajar: RecyclerView
    private lateinit var fabTambah: FloatingActionButton
    private lateinit var adapter: PengajarAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengajar_list)

        title = "Daftar Pengajar"

        dbHelper = DatabaseHelper(this)
        rvPengajar = findViewById(R.id.rvPengajar)
        fabTambah = findViewById(R.id.fabTambahPengajar)

        rvPengajar.layoutManager = LinearLayoutManager(this)

        adapter = PengajarAdapter(dbHelper.getAllPengajar(), this)
        rvPengajar.adapter = adapter

        fabTambah.setOnClickListener {
            startActivity(Intent(this, PengajarFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateData(dbHelper.getAllPengajar())
    }

    override fun onEditPengajar(pengajar: Pengajar) {
        val intent = Intent(this, PengajarFormActivity::class.java)
        intent.putExtra(PengajarFormActivity.EXTRA_PENGAJAR_ID, pengajar.id)
        startActivity(intent)
    }

    override fun onHapusPengajar(pengajar: Pengajar) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Pengajar")
            .setMessage("Hapus pengajar \"${pengajar.nama}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deletePengajar(pengajar.id)
                Toast.makeText(this, "Pengajar berhasil dihapus", Toast.LENGTH_SHORT).show()
                adapter.updateData(dbHelper.getAllPengajar())
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
