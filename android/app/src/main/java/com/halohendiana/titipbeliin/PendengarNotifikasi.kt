package com.halohendiana.titipbeliin

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat

data class PesanMasuk(val teks: String, val pengirim: String, val waktu: Long)

/** Membaca notifikasi WhatsApp. Notifikasi dari app lain langsung diabaikan. */
class PendengarNotifikasi : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName !in sumber) return
        if (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        GudangTitipan.proses(sbn.key, ambilPesan(sbn.notification, sbn.postTime))
    }

    companion object {
        /** Versi debug juga menerima notifikasi buatan `adb shell cmd notification post`. */
        private val sumber = setOf("com.whatsapp", "com.whatsapp.w4b") +
            if (BuildConfig.DEBUG) setOf("com.android.shell") else emptySet()

        fun ambilPesan(n: Notification, waktuTampil: Long): List<PesanMasuk> {
            val gaya = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(n)
            if (gaya != null && gaya.messages.isNotEmpty()) {
                val grup = gaya.conversationTitle?.toString()?.takeIf { gaya.isGroupConversation }
                return gaya.messages.mapNotNull { m ->
                    // Tanpa person berarti balasan kita sendiri.
                    val siapa = m.person?.name?.toString() ?: return@mapNotNull null
                    val teks = m.text?.toString() ?: return@mapNotNull null
                    PesanMasuk(teks, if (grup == null) siapa else "$siapa di $grup", m.timestamp)
                }
            }
            val teks = n.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                ?: return emptyList()
            val judul = n.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            return listOf(PesanMasuk(teks, judul, waktuTampil))
        }
    }
}
