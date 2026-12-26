package com.halohendiana.titipbeliin

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject

data class Titipan(
    /** Dipakai juga sebagai ID notifikasi dan alarm. */
    val id: Int,
    val teks: String,
    val pengirim: String,
    val dibuat: Long,
    val selesai: Long?,
    val jedaMenit: Int,
)

data class Keadaan(
    val semua: List<Titipan> = emptyList(),
    val jedaMenit: Int = 10,
    val kataKunci: List<String> = PendeteksiTitipan.kataKunciBawaan,
) {
    val belumDibeli get() = semua.filter { it.selesai == null }.sortedByDescending { it.dibuat }
    val sudahDibeli get() = semua.filter { it.selesai != null }.sortedByDescending { it.selesai }
}

/** Sumber data tunggal. Setiap perubahan langsung disimpan dan pengingatnya disesuaikan. */
object GudangTitipan {
    const val JEDA_TUNDA = 30
    private const val BATAS_CHAT = 200

    private lateinit var app: Context
    private lateinit var simpanan: SharedPreferences
    private lateinit var chat: SharedPreferences
    private val _keadaan = MutableStateFlow(Keadaan())
    val keadaan: StateFlow<Keadaan> = _keadaan

    fun siapkan(konteks: Context) {
        app = konteks.applicationContext
        simpanan = app.getSharedPreferences("titipan", Context.MODE_PRIVATE)
        chat = app.getSharedPreferences("chat", Context.MODE_PRIVATE)
        _keadaan.value = Keadaan(
            semua = baca(simpanan.getString("semua", null)),
            jedaMenit = simpanan.getInt("jeda", 10),
            kataKunci = simpanan.getString("kata", null)?.split("\n")?.filter { it.isNotEmpty() }
                ?: PendeteksiTitipan.kataKunciBawaan,
        )
    }

    /**
     * WhatsApp mengirim ulang semua pesan yang belum dibaca setiap ada pesan baru,
     * jadi hanya pesan yang lebih baru dari catatan terakhir chat itu yang diperiksa.
     */
    @Synchronized
    fun proses(kunciChat: String, pesan: List<PesanMasuk>) {
        val terakhir = chat.getLong(kunciChat, 0)
        val baru = pesan.filter { it.waktu > terakhir }.ifEmpty { return }
        chat.edit {
            if (chat.all.size > BATAS_CHAT) {
                chat.all.entries.sortedBy { it.value as Long }.take(BATAS_CHAT / 2)
                    .forEach { remove(it.key) }
            }
            putLong(kunciChat, baru.maxOf { it.waktu })
        }
        val pendeteksi = PendeteksiTitipan(_keadaan.value.kataKunci)
        baru.filter { pendeteksi.adalahTitipan(it.teks) }.forEach { tambah(it.teks, it.pengirim) }
    }

    @Synchronized
    fun tambah(teks: String, pengirim: String) {
        val rapi = teks.trim()
        if (rapi.isEmpty()) return
        val id = simpanan.getInt("idTerakhir", Pengingat.ID_MENEMPEL) + 1
        simpanan.edit { putInt("idTerakhir", id) }
        val baru = Titipan(
            id, rapi, pengirim, System.currentTimeMillis(), null, _keadaan.value.jedaMenit)
        ubah { it.copy(semua = it.semua + baru) }
        Pengingat.jadwalkan(app, baru)
        Pengingat.segarkanMenempel(app)
    }

    @Synchronized
    fun tandaiDibeli(id: Int) {
        ubahSatu(id) { it.copy(selesai = System.currentTimeMillis()) }
        Pengingat.batalkan(app, id)
        Pengingat.segarkanMenempel(app)
    }

    /** Mulai sekarang pengingat titipan ini datang lebih jarang. */
    @Synchronized
    fun tunda(id: Int) {
        ubahSatu(id) { it.copy(jedaMenit = JEDA_TUNDA) }
        Pengingat.batalkan(app, id)
        cari(id)?.let { Pengingat.jadwalkan(app, it) }
    }

    @Synchronized
    fun hapus(id: Int) {
        ubah { k -> k.copy(semua = k.semua.filter { it.id != id }) }
        Pengingat.batalkan(app, id)
        Pengingat.segarkanMenempel(app)
    }

    @Synchronized
    fun kosongkanRiwayat() = ubah { k -> k.copy(semua = k.semua.filter { it.selesai == null }) }

    @Synchronized
    fun ubahJeda(menit: Int) {
        ubah { k ->
            k.copy(jedaMenit = menit, semua = k.semua.map {
                if (it.selesai == null) it.copy(jedaMenit = menit) else it
            })
        }
        _keadaan.value.belumDibeli.forEach { Pengingat.jadwalkan(app, it) }
    }

    @Synchronized
    fun ubahKataKunci(baru: List<String>) = ubah { it.copy(kataKunci = baru) }

    /** Alarm hilang saat HP dimatikan atau app dihentikan paksa, jadi dipasang ulang. */
    @Synchronized
    fun pulihkan() {
        _keadaan.value.belumDibeli
            .filterNot { Pengingat.terjadwal(app, it.id) }
            .forEach { Pengingat.jadwalkan(app, it) }
        Pengingat.segarkanMenempel(app)
    }

    fun cari(id: Int) = _keadaan.value.semua.find { it.id == id && it.selesai == null }

    private fun ubahSatu(id: Int, f: (Titipan) -> Titipan) = ubah { k ->
        k.copy(semua = k.semua.map { if (it.id == id && it.selesai == null) f(it) else it })
    }

    private fun ubah(f: (Keadaan) -> Keadaan) {
        val k = f(_keadaan.value)
        _keadaan.value = k
        simpanan.edit {
            putString("semua", tulis(k.semua))
            putInt("jeda", k.jedaMenit)
            putString("kata", k.kataKunci.joinToString("\n"))
        }
    }

    private fun tulis(semua: List<Titipan>) = JSONArray(semua.map {
        JSONObject()
            .put("id", it.id).put("teks", it.teks).put("pengirim", it.pengirim)
            .put("dibuat", it.dibuat).put("selesai", it.selesai).put("jeda", it.jedaMenit)
    }).toString()

    private fun baca(json: String?): List<Titipan> {
        val isi = JSONArray(json ?: return emptyList())
        return (0 until isi.length()).map(isi::getJSONObject).map {
            Titipan(
                it.getInt("id"), it.getString("teks"), it.getString("pengirim"),
                it.getLong("dibuat"), if (it.has("selesai")) it.getLong("selesai") else null,
                it.getInt("jeda"))
        }
    }
}
