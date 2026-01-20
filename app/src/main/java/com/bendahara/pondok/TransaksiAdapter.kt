package com.bendahara.pondok

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bendahara.pondok.data.database.AppDatabase
import com.bendahara.pondok.data.entity.Transaksi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TransaksiAdapter(
    private val context: Context,
    private val list: MutableList<Transaksi>
) : RecyclerView.Adapter<TransaksiAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggal)
        val tvKeterangan: TextView = view.findViewById(R.id.tvKeterangan)
        val tvJumlah: TextView = view.findViewById(R.id.tvJumlah)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaksi, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]

        holder.tvTanggal.text = data.tanggal
        holder.tvKeterangan.text = data.keterangan
        holder.tvJumlah.text = "${data.jenis} : Rp ${data.jumlah}"

        // 🟢 TAP = EDIT TRANSAKSI
        holder.itemView.setOnClickListener {
            val intent = Intent(context, TambahTransaksiActivity::class.java)
            intent.putExtra("id", data.id)
            intent.putExtra("tanggal", data.tanggal)
            intent.putExtra("keterangan", data.keterangan)
            intent.putExtra("jumlah", data.jumlah)
            intent.putExtra("jenis", data.jenis)
            context.startActivity(intent)
        }

        // 🔴 LONG CLICK = HAPUS TRANSAKSI
        holder.itemView.setOnLongClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    CoroutineScope(Dispatchers.IO).launch {
                        AppDatabase.getDatabase(context)
                            .transaksiDao()
                            .deleteById(data.id)

                        list.removeAt(position)

                        CoroutineScope(Dispatchers.Main).launch {
                            notifyItemRemoved(position)
                        }
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
            true
        }
    }

    override fun getItemCount(): Int = list.size

    // =================================
    // 🔄 FUNGSI UPDATE DATA (PENTING)
    // =================================
    fun updateData(newData: List<Transaksi>) {
        list.clear()
        list.addAll(newData)
        notifyDataSetChanged()
    }
}
