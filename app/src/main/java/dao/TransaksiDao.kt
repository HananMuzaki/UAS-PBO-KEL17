package com.bendahara.pondok.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.bendahara.pondok.data.entity.Transaksi

@Dao
interface TransaksiDao {

    @Insert
    suspend fun insert(transaksi: Transaksi)

    @Update
    suspend fun update(transaksi: Transaksi)

    @Query("SELECT * FROM transaksi ORDER BY id DESC")
    suspend fun getAllTransaksi(): List<Transaksi>

    @Query("DELETE FROM transaksi WHERE id = :id")
    suspend fun deleteById(id: Int)

    // 🔹 HITUNG SALDO OTOMATIS
    @Query("""
        SELECT 
        IFNULL(SUM(CASE WHEN jenis = 'MASUK' THEN jumlah ELSE 0 END), 0) -
        IFNULL(SUM(CASE WHEN jenis = 'KELUAR' THEN jumlah ELSE 0 END), 0)
        FROM transaksi
    """)
    suspend fun getSaldo(): Int
}
