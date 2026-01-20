package com.bendahara.pondok.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transaksi")
data class Transaksi(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val tanggal: String,
    val keterangan: String,
    val jumlah: Int,

    // "MASUK" atau "KELUAR"
    val jenis: String
)
