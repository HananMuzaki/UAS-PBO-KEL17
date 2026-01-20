package com.bendahara.pondok

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bendahara.pondok.data.database.AppDatabase
import com.bendahara.pondok.data.entity.Transaksi
import kotlinx.coroutines.launch

class TambahTransaksiActivity : AppCompatActivity() {

    private var transaksiId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_transaksi)

        val etTanggal = findViewById<EditText>(R.id.etTanggal)
        val etKeterangan = findViewById<EditText>(R.id.etKeterangan)
        val etJumlah = findViewById<EditText>(R.id.etJumlah)
        val rgJenis = findViewById<RadioGroup>(R.id.rgJenis)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)

        val db = AppDatabase.getDatabase(this)

        // AMBIL DATA JIKA MODE EDIT
        transaksiId = intent.getIntExtra("id", 0)
        if (transaksiId != 0) {
            etTanggal.setText(intent.getStringExtra("tanggal"))
            etKeterangan.setText(intent.getStringExtra("keterangan"))
            etJumlah.setText(intent.getIntExtra("jumlah", 0).toString())

            when (intent.getStringExtra("jenis")) {
                "MASUK" -> rgJenis.check(R.id.rbMasuk)
                "KELUAR" -> rgJenis.check(R.id.rbKeluar)
            }
        }

        btnSimpan.setOnClickListener {
            val tanggal = etTanggal.text.toString()
            val keterangan = etKeterangan.text.toString()
            val jumlah = etJumlah.text.toString().toIntOrNull() ?: 0

            val jenis = when (rgJenis.checkedRadioButtonId) {
                R.id.rbMasuk -> "MASUK"
                R.id.rbKeluar -> "KELUAR"
                else -> ""
            }

            if (tanggal.isEmpty() || keterangan.isEmpty() || jenis.isEmpty()) {
                Toast.makeText(this, "Data belum lengkap", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val transaksi = Transaksi(
                id = transaksiId,
                tanggal = tanggal,
                keterangan = keterangan,
                jumlah = jumlah,
                jenis = jenis
            )

            lifecycleScope.launch {
                if (transaksiId == 0) {
                    db.transaksiDao().insert(transaksi)
                } else {
                    db.transaksiDao().update(transaksi)
                }

                runOnUiThread {
                    Toast.makeText(this@TambahTransaksiActivity, "Data tersimpan", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
