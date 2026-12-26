package com.halohendiana.titipbeliin

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlurTest {
    private val instr = InstrumentationRegistry.getInstrumentation()
    private val k: Context = instr.targetContext
    private val nm = k.getSystemService(NotificationManager::class.java)
    private val g = GudangTitipan

    @Before fun bersihkan() {
        // Izin ini baru ada sejak Android 13.
        if (Build.VERSION.SDK_INT >= 33) instr.uiAutomation.grantRuntimePermission(k.packageName, "android.permission.POST_NOTIFICATIONS")
        g.keadaan.value.semua.forEach { g.hapus(it.id) }
        g.ubahJeda(10)
        k.getSharedPreferences("chat", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun wa(vararg pesan: Triple<String?, String, Long>, grup: String? = null): Notification {
        val aku = Person.Builder().setName("Aku").build()
        val gaya = NotificationCompat.MessagingStyle(aku)
            .setConversationTitle(grup).setGroupConversation(grup != null)
        pesan.forEach { (siapa, teks, waktu) ->
            gaya.addMessage(teks, waktu, siapa?.let { Person.Builder().setName(it).build() })
        }
        return NotificationCompat.Builder(k, "x").setSmallIcon(R.drawable.ic_tas).setStyle(gaya).build()
    }

    private fun kirim(n: Notification) = g.proses("chat-ibu", PendengarNotifikasi.ambilPesan(n, 1))
    private fun tampil(id: Int) = nm.activeNotifications.any { it.id == id }
    private fun tunggu(detik: Int, syarat: () -> Boolean): Boolean {
        val batas = SystemClock.elapsedRealtime() + detik * 1000L
        while (SystemClock.elapsedRealtime() < batas) { if (syarat()) return true; Thread.sleep(200) }
        return syarat()
    }

    @Test fun pesanUlangTidakTercatatDuaKali() {
        val satu = Triple("Ibu", "titip gula", 100L)
        kirim(wa(satu))
        kirim(wa(satu, Triple("Ibu", "lagi di mana?", 200L)))
        assertEquals(listOf("titip gula"), g.keadaan.value.semua.map { it.teks })
        // Yang sudah dihapus tidak boleh hidup lagi.
        g.hapus(g.keadaan.value.semua[0].id)
        kirim(wa(satu, Triple("Ibu", "nitip kopi", 300L)))
        assertEquals(listOf("nitip kopi"), g.keadaan.value.semua.map { it.teks })
    }

    @Test fun balasanSendiriDiabaikanDanGrupDisebut() {
        kirim(wa(Triple(null, "titip apa?", 100L), Triple("Raka", "titip rokok", 200L), grup = "Kantor"))
        assertEquals(listOf("Raka di Kantor"), g.keadaan.value.semua.map { it.pengirim })
    }

    @Test fun tersimpanSetelahAppDimulaiUlang() {
        g.tambah("titip gula", "Ibu")
        g.tandaiDibeli(g.keadaan.value.semua[0].id)
        g.tambah("nitip teh", "Ibu")
        val sebelum = g.keadaan.value
        g.siapkan(k)
        assertEquals(sebelum, g.keadaan.value)
    }

    @Test fun berulangSampaiDibeli() {
        g.ubahJeda(1)
        g.tambah("sekalian beli EFG ya", "Ibu")
        val id = g.keadaan.value.semua[0].id
        assertTrue("menempel", tunggu(5) { tampil(Pengingat.ID_MENEMPEL) })
        repeat(2) {
            assertTrue("pengingat ke-${it + 1}", tunggu(120) { tampil(id) })
            nm.cancel(id)
            assertTrue(tunggu(5) { !tampil(id) })
        }
        g.tandaiDibeli(id)
        assertFalse(Pengingat.terjadwal(k, id))
        assertTrue(tunggu(5) { !tampil(Pengingat.ID_MENEMPEL) })
    }
}
