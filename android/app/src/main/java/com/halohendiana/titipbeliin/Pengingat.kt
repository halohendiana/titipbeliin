package com.halohendiana.titipbeliin

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.AlarmManagerCompat
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Dua jenis notifikasi: satu yang menempel di atas layar, dan satu pengingat berbunyi per titipan. */
object Pengingat {
    const val ID_MENEMPEL = 1
    private const val SALURAN_BUNYI = "pengingat"
    private const val SALURAN_MENEMPEL = "menempel"

    fun buatSaluran(k: Context) {
        NotificationManagerCompat.from(k).createNotificationChannelsCompat(listOf(
            NotificationChannelCompat.Builder(SALURAN_BUNYI, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName("Pengingat titipan")
                .setDescription("Bunyi berulang sampai titipan ditandai sudah dibeli")
                .setVibrationEnabled(true).build(),
            NotificationChannelCompat.Builder(SALURAN_MENEMPEL, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName("Titipan di atas layar")
                .setDescription("Menempel tanpa bunyi selama ada titipan").build(),
        ))
    }

    // Alarm

    fun jadwalkan(k: Context, t: Titipan) {
        val alarm = k.getSystemService(AlarmManager::class.java)
        val kapan = System.currentTimeMillis() + t.jedaMenit * 60_000L
        val aksi = aksi(k, PenerimaAksi.INGATKAN, t.id)!!
        if (AlarmManagerCompat.canScheduleExactAlarms(alarm)) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, kapan, aksi)
        } else {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, kapan, aksi)
        }
    }

    fun terjadwal(k: Context, id: Int) =
        aksi(k, PenerimaAksi.INGATKAN, id, PendingIntent.FLAG_NO_CREATE) != null

    fun batalkan(k: Context, id: Int) {
        aksi(k, PenerimaAksi.INGATKAN, id, PendingIntent.FLAG_NO_CREATE)?.let {
            k.getSystemService(AlarmManager::class.java).cancel(it)
            it.cancel()
        }
        NotificationManagerCompat.from(k).cancel(id)
    }

    // Notifikasi

    fun bunyikan(k: Context, t: Titipan) {
        val judul = if (t.pengirim.isEmpty()) "Jangan lupa titipan" else "Titipan ${t.pengirim}"
        tampilkan(k, t.id, NotificationCompat.Builder(k, SALURAN_BUNYI)
            .setSmallIcon(R.drawable.ic_tas)
            .setColor(ContextCompat.getColor(k, R.color.oranye))
            .setContentTitle(judul)
            .setContentText(t.teks)
            .setStyle(NotificationCompat.BigTextStyle().bigText(t.teks))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(bukaApp(k))
            .setAutoCancel(true)
            .addAction(0, "Sudah dibeli", aksi(k, PenerimaAksi.SELESAI, t.id))
            .addAction(0, "Tiap ${GudangTitipan.JEDA_TUNDA} menit", aksi(k, PenerimaAksi.TUNDA, t.id))
            .addAction(0, "Bukan titipan", aksi(k, PenerimaAksi.HAPUS, t.id)))
    }

    fun segarkanMenempel(k: Context) {
        val daftar = GudangTitipan.keadaan.value.belumDibeli
        val t = daftar.firstOrNull()
            ?: return NotificationManagerCompat.from(k).cancel(ID_MENEMPEL)
        val siapa = if (t.pengirim.isEmpty()) "Titipan" else "Dari ${t.pengirim}"
        val lain = if (daftar.size > 1) ", +${daftar.size - 1} titipan lain" else ""
        val lengkap = if (daftar.size == 1) siapa else
            siapa + "\n\nJuga belum dibeli:\n" + daftar.drop(1).take(5).joinToString("\n") { "• ${it.teks}" }
        tampilkan(k, ID_MENEMPEL, NotificationCompat.Builder(k, SALURAN_MENEMPEL)
            .setSmallIcon(R.drawable.ic_tas)
            .setContentTitle(t.teks)
            .setContentText(siapa + lain)
            .setStyle(NotificationCompat.BigTextStyle().bigText(lengkap))
            .setContentIntent(bukaApp(k))
            .setOngoing(true)
            .setShowWhen(false)
            // Android 16+: tampil sebagai Live Update, termasuk chip di status bar.
            .setRequestPromotedOngoing(true)
            .setShortCriticalText(if (daftar.size > 1) "${daftar.size} titip" else "Titipan")
            .addAction(0, "Sudah dibeli", aksi(k, PenerimaAksi.SELESAI, t.id)))
    }

    private fun tampilkan(k: Context, id: Int, n: NotificationCompat.Builder) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                k, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        NotificationManagerCompat.from(k).notify(id, n.build())
    }

    private fun bukaApp(k: Context) = PendingIntent.getActivity(
        k, 0, Intent(k, LayarUtama::class.java), PendingIntent.FLAG_IMMUTABLE)

    private fun aksi(
        k: Context, nama: String, id: Int, bendera: Int = PendingIntent.FLAG_UPDATE_CURRENT,
    ): PendingIntent? = PendingIntent.getBroadcast(
        k, id, Intent(k, PenerimaAksi::class.java).setAction(nama).putExtra("id", id),
        bendera or PendingIntent.FLAG_IMMUTABLE)
}
