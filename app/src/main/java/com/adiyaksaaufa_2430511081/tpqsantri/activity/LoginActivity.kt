package com.adiyaksaaufa_2430511081.tpqsantri.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.adiyaksaaufa_2430511081.tpqsantri.R
import com.adiyaksaaufa_2430511081.tpqsantri.database.DatabaseHelper

class LoginActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        dbHelper = DatabaseHelper(this)
        val inputUser = findViewById<EditText>(R.id.inputUserLogin)
        val inputPass = findViewById<EditText>(R.id.inputPassLogin)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val u = inputUser.text.toString().trim()
            val p = inputPass.text.toString().trim()

            if (u.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Username & Password wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (dbHelper.cekLoginPengajar(u, p)) {
                Toast.makeText(this, "Ahlan wa Sahlan!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, DashboardActivity::class.java))
                finish() // Ditutup supaya pas di-Back gak balik ke halaman login
            } else {
                Toast.makeText(this, "Username atau Password salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}