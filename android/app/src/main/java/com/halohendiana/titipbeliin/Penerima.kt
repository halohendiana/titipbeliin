package com.halohendiana.titipbeliin

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TitipBeliinApp : Application() {
    override fun onCreate() {
        super.onCreate()
        GudangTitipan.siapkan(this)
        Pengingat.buatSaluran(this)
    }
}

/** Alarm pengingat dan tombol-tombol di notifikasi. */
class PenerimaAksi : BroadcastReceiver() {
    override fun onReceive(k: Context, i: Intent) {
        val id = i.getIntExtra("id", -1)
        when (i.action) {
            INGATKAN -> GudangTitipan.cari(id)?.let {
                Pengingat.bunyikan(k, it)
                Pengingat.jadwalkan(k, it)
                // Notifikasi menempel bisa tergeser pengguna; munculkan lagi.
                Pengingat.segarkanMenempel(k)
            }
            SELESAI -> GudangTitipan.tandaiDibeli(id)
            TUNDA -> GudangTitipan.tunda(id)
            HAPUS -> GudangTitipan.hapus(id)
        }
    }

    companion object {
        const val INGATKAN = "INGATKAN"
        const val SELESAI = "SELESAI"
        const val TUNDA = "TUNDA"
        const val HAPUS = "HAPUS"
    }
}

class PenerimaNyala : BroadcastReceiver() {
    override fun onReceive(k: Context, i: Intent) {
        if (i.action == Intent.ACTION_BOOT_COMPLETED || i.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            GudangTitipan.pulihkan()
        }
    }
}
