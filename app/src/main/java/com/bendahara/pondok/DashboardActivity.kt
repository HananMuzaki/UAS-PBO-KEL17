package com.bendahara.pondok

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bendahara.pondok.data.database.AppDatabase
import kotlinx.coroutines.launch
import java.util.Calendar

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvSaldo: TextView
    private lateinit var rvTransaksi: RecyclerView
    private lateinit var adapter: TransaksiAdapter
    private lateinit var db: AppDatabaseq

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // 🔔 Notifikasi
        setReminder()

        tvSaldo = findViewById(R.id.tvSaldo)
        rvTransaksi = findViewById(R.id.rvTransaksi)
        val btnTambah = findViewById<Button>(R.id.btnTambah)

        rvTransaksi.layoutManager = LinearLayoutManager(this)
        rvTransaksi.setHasFixedSize(true)

        db = AppDatabase.getDatabase(this)

        adapter = TransaksiAdapter(this, mutableListOf())
        rvTransaksi.adapter = adapter

        btnTambah.setOnClickListener {
            startActivity(Intent(this, TambahTransaksiActivity::class.java))
        }
    }

    // 🔄 AKAN DIPANGGIL SETIAP KEMBALI KE DASHBOARD
    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        lifecycleScope.launch {
            val saldo = db.transaksiDao().getSaldo() ?: 0
            tvSaldo.text = "Saldo: Rp $saldo"

            val data = db.transaksiDao().getAllTransaksi()
            adapter.updateData(data)
        }
    }

    // ==============================
    // 🔔 PENGINGAT NOTIFIKASI
    // ==============================
    private fun setReminder() {
        NotificationHelper.createChannel(this)

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 30)
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.MONTH, 1)
            }
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY * 30,
            pendingIntent
        )
    }
}
