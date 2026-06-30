package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.adapter.HafalanAdapter
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Hafalan

// Activity untuk menampilkan detail data satu santri beserta daftar hafalannya
class DetailSantriActivity : AppCompatActivity(), HafalanAdapter.OnHafalanActionListener {

    companion object {
        const val EXTRA_SANTRI_ID = "extra_santri_id"
    }

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var tvNama: TextView
    private lateinit var tvTtl: TextView
    private lateinit var tvWali: TextView
    private lateinit var tvKontak: TextView
    private lateinit var tvKelas: TextView
    private lateinit var rvHafalan: RecyclerView
    private lateinit var btnTambahHafalan: Button
    private lateinit var adapter: HafalanAdapter

    private var santriId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_santri)

        dbHelper = DatabaseHelper(this)

        tvNama = findViewById(R.id.tvDetailNama)
        tvTtl = findViewById(R.id.tvDetailTtl)
        tvWali = findViewById(R.id.tvDetailWali)
        tvKontak = findViewById(R.id.tvDetailKontak)
        tvKelas = findViewById(R.id.tvDetailKelas)
        rvHafalan = findViewById(R.id.rvHafalan)
        btnTambahHafalan = findViewById(R.id.btnTambahHafalan)

        santriId = intent.getIntExtra(EXTRA_SANTRI_ID, -1)

        rvHafalan.layoutManager = LinearLayoutManager(this)
        adapter = HafalanAdapter(dbHelper.getHafalanBySantriId(santriId), this)
        rvHafalan.adapter = adapter

        tampilkanDataSantri()

        btnTambahHafalan.setOnClickListener {
            val intent = Intent(this, FormHafalanActivity::class.java)
            intent.putExtra(FormHafalanActivity.EXTRA_SANTRI_ID, santriId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.updateData(dbHelper.getHafalanBySantriId(santriId))
    }

    private fun tampilkanDataSantri() {
        val santri = dbHelper.getSantriById(santriId)
        if (santri == null) {
            Toast.makeText(this, "Data santri tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val kelas = dbHelper.getKelasById(santri.kelasId)

        tvNama.text = santri.nama
        tvTtl.text = "TTL: " + santri.ttl
        tvWali.text = "Wali: " + santri.wali
        tvKontak.text = "Kontak: " + santri.kontak
        tvKelas.text = "Kelas: " + (kelas?.namaKelas ?: "-")
    }

    override fun onEditHafalan(hafalan: Hafalan) {
        val intent = Intent(this, FormHafalanActivity::class.java)
        intent.putExtra(FormHafalanActivity.EXTRA_SANTRI_ID, santriId)
        intent.putExtra(FormHafalanActivity.EXTRA_HAFALAN_ID, hafalan.id)
        startActivity(intent)
    }

    override fun onHapusHafalan(hafalan: Hafalan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Hafalan")
            .setMessage("Hapus hafalan \"${hafalan.surah}\"?")
            .setPositiveButton("Hapus") { _, _ ->
                dbHelper.deleteHafalan(hafalan.id)
                Toast.makeText(this, "Hafalan berhasil dihapus", Toast.LENGTH_SHORT).show()
                adapter.updateData(dbHelper.getHafalanBySantriId(santriId))
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
