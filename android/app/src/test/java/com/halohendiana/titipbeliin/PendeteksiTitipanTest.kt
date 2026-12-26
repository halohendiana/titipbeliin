package com.halohendiana.titipbeliin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendeteksiTitipanTest {
    private val d = PendeteksiTitipan(PendeteksiTitipan.kataKunciBawaan)

    @Test fun mengenaliTitipan() = listOf(
        "Sekalian beli EFG ya", "titip kopi susu 2", "Nitip rokok dong", "BELIIN telur!",
        "eh tolong beli sabun", "ini titipan mama: gula", "jangan lupa beli galon",
        "jadi titip ya, 2 bungkus", "ga pedes ya, sekalian beliin kerupuk",
    ).forEach { assertTrue(it, d.adalahTitipan(it)) }

    @Test fun mengabaikanYangLain() = listOf(
        "", "udah sampe mana?", "udah dibeliin sama kakak", "ga usah beliin telur",
        "gak jadi titip", "gausah nitip deh", "aku beli rumah",
        "Reacted 👍 to: \"titip kopi\"", "Bereaksi 👍 terhadap \"titip kopi\"",
    ).forEach { assertFalse(it, d.adalahTitipan(it)) }
}
