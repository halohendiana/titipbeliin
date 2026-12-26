package com.halohendiana.titipbeliin

/** Aturannya sama dengan versi iPhone (Shared/PendeteksiTitipan.swift). Ubah keduanya bersamaan. */
class PendeteksiTitipan(private val kataKunci: List<String>) {

    fun adalahTitipan(pesan: String): Boolean {
        val rapi = pesan.trim().lowercase()
        if (awalanReaksi.any(rapi::startsWith)) return false
        val kata = pecah(rapi)
        return kataKunci.map { pecah(it.lowercase()) }.filter { it.isNotEmpty() }.any { kunci ->
            (0..kata.size - kunci.size).any { cocok(kata, kunci, it) && !dibatalkan(kata, it) }
        }
    }

    /** Kata terakhir boleh berimbuhan: "titip" juga mengenali "titipan" dan "titipin". */
    private fun cocok(kata: List<String>, kunci: List<String>, mulai: Int) =
        kunci.withIndex().all { (i, k) ->
            val w = kata[mulai + i]
            if (i == kunci.lastIndex && k.length >= 4) w.startsWith(k) else w == k
        }

    private fun dibatalkan(kata: List<String>, i: Int): Boolean {
        val sebelum = kata.getOrNull(i - 1) ?: return false
        return when (sebelum) {
            in penyangkal, in pembatal -> true
            // "jadi titip" adalah titipan; "ga jadi titip" bukan.
            "jadi" -> kata.getOrNull(i - 2) in penyangkal
            else -> false
        }
    }

    private fun pecah(teks: String) = teks.split(bukanHuruf).filter { it.isNotEmpty() }

    companion object {
        val kataKunciBawaan = listOf(
            "titip", "nitip", "sekalian", "beliin", "beli in", "belikan",
            "tolong beli", "beli juga", "jangan lupa beli",
        )
        private val pembatal = setOf("gausah", "gakusah", "usah", "batal", "jangan")
        private val penyangkal =
            setOf("ga", "gak", "nggak", "ngga", "enggak", "tidak", "tak", "ndak", "teu")
        /** Notifikasi reaksi mengutip pesan lama, jadi bukan titipan baru. */
        private val awalanReaksi =
            listOf("reacted ", "bereaksi ", "memberi reaksi ", "menanggapi ")
        private val bukanHuruf = Regex("[^\\p{L}\\p{N}]+")
    }
}
