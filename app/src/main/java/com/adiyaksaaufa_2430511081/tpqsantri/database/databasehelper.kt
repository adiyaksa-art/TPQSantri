package com.adiyaksaaufa_2430511081.tpqsantri.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.adiyaksaaufa_2430511081.tpqsantri.model.Hafalan
import com.adiyaksaaufa_2430511081.tpqsantri.model.Kelas
import com.adiyaksaaufa_2430511081.tpqsantri.model.Pengajar
import com.adiyaksaaufa_2430511081.tpqsantri.model.Santri

// DatabaseHelper untuk aplikasi Manajemen Santri TPQ
// Menggunakan SQLite native (tanpa Room)
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "tpq_santri.db"
        // Kita naikkan jadi Versi 3 supaya HP/Emulator otomatis mereset tabel yang rusak tadi
        private const val DATABASE_VERSION = 3

        // Nama tabel
        const val TABLE_PENGAJAR = "pengajar"
        const val TABLE_KELAS = "kelas"
        const val TABLE_SANTRI = "santri"
        const val TABLE_HAFALAN = "hafalan"
        const val COL_PENGAJAR_USERNAME = "username"
        const val COL_PENGAJAR_PASSWORD = "password"

        // Kolom tabel pengajar
        const val COL_PENGAJAR_ID = "id"
        const val COL_PENGAJAR_NAMA = "nama"
        const val COL_PENGAJAR_TELEPON = "telepon"
        const val COL_PENGAJAR_ALAMAT = "alamat"

        // Kolom tabel kelas
        const val COL_KELAS_ID = "id"
        const val COL_KELAS_NAMA = "nama_kelas"
        const val COL_KELAS_PENGAJAR_ID = "pengajar_id"

        // Kolom tabel santri
        const val COL_SANTRI_ID = "id"
        const val COL_SANTRI_NAMA = "nama"
        const val COL_SANTRI_TTL = "ttl"
        const val COL_SANTRI_WALI = "wali"
        const val COL_SANTRI_KONTAK = "kontak"
        const val COL_SANTRI_KELAS_ID = "kelas_id"

        // Kolom tabel hafalan
        const val COL_HAFALAN_ID = "id"
        const val COL_HAFALAN_SANTRI_ID = "santri_id"
        const val COL_HAFALAN_SURAH = "surah"
        const val COL_HAFALAN_AYAT_DARI = "ayat_dari"
        const val COL_HAFALAN_AYAT_KE = "ayat_ke"
        const val COL_HAFALAN_NILAI = "nilai"
        const val COL_HAFALAN_TGL = "tgl"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createPengajar = """
            CREATE TABLE $TABLE_PENGAJAR (
                $COL_PENGAJAR_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PENGAJAR_NAMA TEXT NOT NULL,
                $COL_PENGAJAR_TELEPON TEXT,
                $COL_PENGAJAR_ALAMAT TEXT,
                $COL_PENGAJAR_USERNAME TEXT,
                $COL_PENGAJAR_PASSWORD TEXT
            )
        """.trimIndent()

        val createKelas = """
            CREATE TABLE $TABLE_KELAS (
                $COL_KELAS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_KELAS_NAMA TEXT NOT NULL,
                $COL_KELAS_PENGAJAR_ID INTEGER,
                FOREIGN KEY ($COL_KELAS_PENGAJAR_ID) REFERENCES $TABLE_PENGAJAR($COL_PENGAJAR_ID)
            )
        """.trimIndent()

        val createSantri = """
            CREATE TABLE $TABLE_SANTRI (
                $COL_SANTRI_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SANTRI_NAMA TEXT NOT NULL,
                $COL_SANTRI_TTL TEXT,
                $COL_SANTRI_WALI TEXT,
                $COL_SANTRI_KONTAK TEXT,
                $COL_SANTRI_KELAS_ID INTEGER,
                FOREIGN KEY ($COL_SANTRI_KELAS_ID) REFERENCES $TABLE_KELAS($COL_KELAS_ID)
            )
        """.trimIndent()

        val createHafalan = """
            CREATE TABLE $TABLE_HAFALAN (
                $COL_HAFALAN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HAFALAN_SANTRI_ID INTEGER,
                $COL_HAFALAN_SURAH TEXT,
                $COL_HAFALAN_AYAT_DARI INTEGER,
                $COL_HAFALAN_AYAT_KE INTEGER,
                $COL_HAFALAN_NILAI INTEGER,
                $COL_HAFALAN_TGL TEXT,
                FOREIGN KEY ($COL_HAFALAN_SANTRI_ID) REFERENCES $TABLE_SANTRI($COL_SANTRI_ID)
            )
        """.trimIndent()

        db.execSQL(createPengajar)
        db.execSQL(createKelas)
        db.execSQL(createSantri)
        db.execSQL(createHafalan)

        // Data Akun Pengajar otomatis agar menu Kelas bisa langsung dites
        db.execSQL("INSERT INTO $TABLE_PENGAJAR ($COL_PENGAJAR_NAMA, $COL_PENGAJAR_TELEPON, $COL_PENGAJAR_ALAMAT, $COL_PENGAJAR_USERNAME, $COL_PENGAJAR_PASSWORD) VALUES ('Ustaz Admin', '08123456789', 'Kantor TPQ', 'admin', 'admin123')")
        db.execSQL("INSERT INTO $TABLE_PENGAJAR ($COL_PENGAJAR_NAMA, $COL_PENGAJAR_TELEPON, $COL_PENGAJAR_ALAMAT, $COL_PENGAJAR_USERNAME, $COL_PENGAJAR_PASSWORD) VALUES ('Ustaz Ahmad', '0811223344', 'Jl. Sukabumi No. 1', 'ahmad', '123')")
        db.execSQL("INSERT INTO $TABLE_PENGAJAR ($COL_PENGAJAR_NAMA, $COL_PENGAJAR_TELEPON, $COL_PENGAJAR_ALAMAT, $COL_PENGAJAR_USERNAME, $COL_PENGAJAR_PASSWORD) VALUES ('Ustazah Siti', '0855667788', 'Jl. Cisaat No. 4', 'siti', '123')")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HAFALAN")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SANTRI")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_KELAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PENGAJAR")
        onCreate(db)
    }

    // ============================================
    // CRUD PENGAJAR
    // ============================================

    fun insertPengajar(pengajar: Pengajar): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_PENGAJAR_NAMA, pengajar.nama)
        values.put(COL_PENGAJAR_TELEPON, pengajar.telepon)
        values.put(COL_PENGAJAR_ALAMAT, pengajar.alamat)
        values.put(COL_PENGAJAR_USERNAME, pengajar.username)
        values.put(COL_PENGAJAR_PASSWORD, pengajar.password)
        return db.insert(TABLE_PENGAJAR, null, values)
    }

    fun getAllPengajar(): MutableList<Pengajar> {
        val list = mutableListOf<Pengajar>()
        val db = this.readableDatabase
        val cursor: Cursor = db.query(TABLE_PENGAJAR, null, null, null, null, null, null)
        if (cursor.moveToFirst()) {
            do {
                val pengajar = Pengajar(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PENGAJAR_ID)),
                    nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_NAMA)),
                    telepon = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_TELEPON)) ?: "",
                    alamat = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_ALAMAT)) ?: "",
                    username = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_USERNAME)) ?: "",
                    password = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_PASSWORD)) ?: ""
                )
                list.add(pengajar)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getPengajarById(id: Int): Pengajar? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_PENGAJAR, null, "$COL_PENGAJAR_ID = ?",
            arrayOf(id.toString()), null, null, null
        )
        var pengajar: Pengajar? = null
        if (cursor.moveToFirst()) {
            pengajar = Pengajar(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PENGAJAR_ID)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_NAMA)),
                telepon = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_TELEPON)) ?: "",
                alamat = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_ALAMAT)) ?: "",
                username = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_USERNAME)) ?: "",
                password = cursor.getString(cursor.getColumnIndexOrThrow(COL_PENGAJAR_PASSWORD)) ?: ""
            )
        }
        cursor.close()
        return pengajar
    }

    fun updatePengajar(pengajar: Pengajar): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_PENGAJAR_NAMA, pengajar.nama)
        values.put(COL_PENGAJAR_TELEPON, pengajar.telepon)
        values.put(COL_PENGAJAR_ALAMAT, pengajar.alamat)
        values.put(COL_PENGAJAR_USERNAME, pengajar.username)
        values.put(COL_PENGAJAR_PASSWORD, pengajar.password)
        return db.update(TABLE_PENGAJAR, values, "$COL_PENGAJAR_ID = ?", arrayOf(pengajar.id.toString()))
    }

    fun deletePengajar(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_PENGAJAR, "$COL_PENGAJAR_ID = ?", arrayOf(id.toString()))
    }

    // ============================================
    // CRUD KELAS (SUDAH DIPERBAIKI SINTAKS NAMA KOLOMNYA)
    // ============================================

    fun insertKelas(kelas: Kelas): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_KELAS_NAMA, kelas.namaKelas)
        values.put(COL_KELAS_PENGAJAR_ID, kelas.pengajarId)
        return db.insert(TABLE_KELAS, null, values)
    }

    fun getAllKelas(): MutableList<Kelas> {
        val list = mutableListOf<Kelas>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_KELAS, null, null, null, null, null, null)
        if (cursor.moveToFirst()) {
            do {
                val kelas = Kelas(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KELAS_ID)),
                    namaKelas = cursor.getString(cursor.getColumnIndexOrThrow(COL_KELAS_NAMA)),
                    pengajarId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KELAS_PENGAJAR_ID))
                )
                list.add(kelas)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getKelasById(id: Int): Kelas? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_KELAS, null, "$COL_KELAS_ID = ?",
            arrayOf(id.toString()), null, null, null
        )
        var kelas: Kelas? = null
        if (cursor.moveToFirst()) {
            kelas = Kelas(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KELAS_ID)),
                namaKelas = cursor.getString(cursor.getColumnIndexOrThrow(COL_KELAS_NAMA)),
                pengajarId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_KELAS_PENGAJAR_ID))
            )
        }
        cursor.close()
        return kelas
    }

    fun updateKelas(kelas: Kelas): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_KELAS_NAMA, kelas.namaKelas)
        values.put(COL_KELAS_PENGAJAR_ID, kelas.pengajarId)
        return db.update(TABLE_KELAS, values, "$COL_KELAS_ID = ?", arrayOf(kelas.id.toString()))
    }

    fun deleteKelas(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_KELAS, "$COL_KELAS_ID = ?", arrayOf(id.toString()))
    }

    // ============================================
    // CRUD SANTRI
    // ============================================

    fun insertSantri(santri: Santri): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_SANTRI_NAMA, santri.nama)
        values.put(COL_SANTRI_TTL, santri.ttl)
        values.put(COL_SANTRI_WALI, santri.wali)
        values.put(COL_SANTRI_KONTAK, santri.kontak)
        values.put(COL_SANTRI_KELAS_ID, santri.kelasId)
        return db.insert(TABLE_SANTRI, null, values)
    }

    fun getAllSantri(): MutableList<Santri> {
        val list = mutableListOf<Santri>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_SANTRI, null, null, null, null, null, null)
        if (cursor.moveToFirst()) {
            do {
                val santri = Santri(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SANTRI_ID)),
                    nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_NAMA)),
                    ttl = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_TTL)),
                    wali = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_WALI)),
                    kontak = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_KONTAK)),
                    kelasId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SANTRI_KELAS_ID))
                )
                list.add(santri)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getSantriById(id: Int): Santri? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_SANTRI, null, "$COL_SANTRI_ID = ?",
            arrayOf(id.toString()), null, null, null
        )
        var santri: Santri? = null
        if (cursor.moveToFirst()) {
            santri = Santri(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SANTRI_ID)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_NAMA)),
                ttl = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_TTL)),
                wali = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_WALI)),
                kontak = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_KONTAK)),
                kelasId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SANTRI_KELAS_ID))
            )
        }
        cursor.close()
        return santri
    }

    fun getSantriByKelasId(kelasId: Int): MutableList<Santri> {
        val list = mutableListOf<Santri>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_SANTRI, null, "$COL_SANTRI_KELAS_ID = ?",
            arrayOf(kelasId.toString()), null, null, null
        )
        if (cursor.moveToFirst()) {
            do {
                val santri = Santri(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SANTRI_ID)),
                    nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_NAMA)),
                    ttl = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_TTL)),
                    wali = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_WALI)),
                    kontak = cursor.getString(cursor.getColumnIndexOrThrow(COL_SANTRI_KONTAK)),
                    kelasId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SANTRI_KELAS_ID))
                )
                list.add(santri)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateSantri(santri: Santri): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_SANTRI_NAMA, santri.nama)
        values.put(COL_SANTRI_TTL, santri.ttl)
        values.put(COL_SANTRI_WALI, santri.wali)
        values.put(COL_SANTRI_KONTAK, santri.kontak)
        values.put(COL_SANTRI_KELAS_ID, santri.kelasId)
        return db.update(TABLE_SANTRI, values, "$COL_SANTRI_ID = ?", arrayOf(santri.id.toString()))
    }

    fun deleteSantri(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_SANTRI, "$COL_SANTRI_ID = ?", arrayOf(id.toString()))
    }

    // ============================================
    // CRUD HAFALAN
    // ============================================

    fun insertHafalan(hafalan: Hafalan): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_HAFALAN_SANTRI_ID, hafalan.santriId)
        values.put(COL_HAFALAN_SURAH, hafalan.surah)
        values.put(COL_HAFALAN_AYAT_DARI, hafalan.ayatDari)
        values.put(COL_HAFALAN_AYAT_KE, hafalan.ayatKe)
        values.put(COL_HAFALAN_NILAI, hafalan.nilai)
        values.put(COL_HAFALAN_TGL, hafalan.tgl)
        return db.insert(TABLE_HAFALAN, null, values)
    }

    fun getAllHafalan(): MutableList<Hafalan> {
        val list = mutableListOf<Hafalan>()
        val db = this.readableDatabase
        val cursor = db.query(TABLE_HAFALAN, null, null, null, null, null, null)
        if (cursor.moveToFirst()) {
            do {
                val hafalan = Hafalan(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_ID)),
                    santriId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_SANTRI_ID)),
                    surah = cursor.getString(cursor.getColumnIndexOrThrow(COL_HAFALAN_SURAH)),
                    ayatDari = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_AYAT_DARI)),
                    ayatKe = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_AYAT_KE)),
                    nilai = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_NILAI)),
                    tgl = cursor.getString(cursor.getColumnIndexOrThrow(COL_HAFALAN_TGL))
                )
                list.add(hafalan)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getHafalanById(id: Int): Hafalan? {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_HAFALAN, null, "$COL_HAFALAN_ID = ?",
            arrayOf(id.toString()), null, null, null
        )
        var hafalan: Hafalan? = null
        if (cursor.moveToFirst()) {
            hafalan = Hafalan(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_ID)),
                santriId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_SANTRI_ID)),
                surah = cursor.getString(cursor.getColumnIndexOrThrow(COL_HAFALAN_SURAH)),
                ayatDari = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_AYAT_DARI)),
                ayatKe = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_AYAT_KE)),
                nilai = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_NILAI)),
                tgl = cursor.getString(cursor.getColumnIndexOrThrow(COL_HAFALAN_TGL))
            )
        }
        cursor.close()
        return hafalan
    }

    fun getHafalanBySantriId(santriId: Int): MutableList<Hafalan> {
        val list = mutableListOf<Hafalan>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_HAFALAN, null, "$COL_HAFALAN_SANTRI_ID = ?",
            arrayOf(santriId.toString()), null, null, null
        )
        if (cursor.moveToFirst()) {
            do {
                val hafalan = Hafalan(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_ID)),
                    santriId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_SANTRI_ID)),
                    surah = cursor.getString(cursor.getColumnIndexOrThrow(COL_HAFALAN_SURAH)),
                    ayatDari = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_AYAT_DARI)),
                    ayatKe = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_AYAT_KE)),
                    nilai = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HAFALAN_NILAI)),
                    tgl = cursor.getString(cursor.getColumnIndexOrThrow(COL_HAFALAN_TGL))
                )
                list.add(hafalan)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun updateHafalan(hafalan: Hafalan): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_HAFALAN_SANTRI_ID, hafalan.santriId)
        values.put(COL_HAFALAN_SURAH, hafalan.surah)
        values.put(COL_HAFALAN_AYAT_DARI, hafalan.ayatDari)
        values.put(COL_HAFALAN_AYAT_KE, hafalan.ayatKe)
        values.put(COL_HAFALAN_NILAI, hafalan.nilai)
        values.put(COL_HAFALAN_TGL, hafalan.tgl)
        return db.update(TABLE_HAFALAN, values, "$COL_HAFALAN_ID = ?", arrayOf(hafalan.id.toString()))
    }

    fun deleteHafalan(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_HAFALAN, "$COL_HAFALAN_ID = ?", arrayOf(id.toString()))
    }

    fun deleteHafalanBySantriId(santriId: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_HAFALAN, "$COL_HAFALAN_SANTRI_ID = ?", arrayOf(santriId.toString()))
    }

    fun cekLoginPengajar(user: String, pass: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_PENGAJAR WHERE $COL_PENGAJAR_USERNAME = ? AND $COL_PENGAJAR_PASSWORD = ?",
            arrayOf(user, pass)
        )
        val ada = cursor.count > 0
        cursor.close()
        return ada
    }
}