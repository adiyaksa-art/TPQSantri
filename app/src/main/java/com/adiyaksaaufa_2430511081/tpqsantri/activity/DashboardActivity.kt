package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper
import com.adiyaksaaufa_2430511081.tpqsantri.R
import android.widget.LinearLayout

// Activity utama yang menampilkan ringkasan jumlah data TPQ
class DashboardActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    private lateinit var tvCountSantri: TextView
    private lateinit var tvCountKelas: TextView
    private lateinit var tvCountPengajar: TextView
    private lateinit var tvCountHafalan: TextView
    private lateinit var btnLihatSantri: LinearLayout
    private lateinit var btnLihatKelas: LinearLayout
    private lateinit var btnLihatPengajar: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        dbHelper = DatabaseHelper(this)

        tvCountSantri = findViewById(R.id.tvCountSantri)
        tvCountKelas = findViewById(R.id.tvCountKelas)
        tvCountPengajar = findViewById(R.id.tvCountPengajar)
        tvCountHafalan = findViewById(R.id.tvCountHafalan)
        btnLihatSantri = findViewById(R.id.btnLihatSantri)
        btnLihatKelas = findViewById(R.id.btnLihatKelas)
        btnLihatPengajar = findViewById(R.id.btnLihatPengajar)

        btnLihatSantri.setOnClickListener {
            startActivity(Intent(this, SantriListActivity::class.java))
        }
        btnLihatKelas.setOnClickListener {
            startActivity(Intent(this, KelasListActivity::class.java))
        }
        btnLihatPengajar.setOnClickListener {
            startActivity(Intent(this, PengajarListActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh jumlah data setiap kali Activity ini muncul kembali
        tampilkanJumlahData()
    }

    private fun tampilkanJumlahData() {
        tvCountSantri.text = dbHelper.getAllSantri().size.toString()
        tvCountKelas.text = dbHelper.getAllKelas().size.toString()
        tvCountPengajar.text = dbHelper.getAllPengajar().size.toString()
        tvCountHafalan.text = dbHelper.getAllHafalan().size.toString()
    }
}
