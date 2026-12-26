package com.halohendiana.titipbeliin

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class LayarUtama : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val warna = if (isSystemInDarkTheme())
                darkColorScheme(primary = Color(0xFFFFB68F), onPrimary = Color(0xFF532200))
            else lightColorScheme(primary = Color(0xFFA84300), onPrimary = Color.White)
            MaterialTheme(warna) { Aplikasi() }
        }
    }

    override fun onResume() {
        super.onResume()
        GudangTitipan.pulihkan()
    }
}

private data class Izin(val notifikasi: Boolean, val baca: Boolean, val baterai: Boolean)

private fun cekIzin(k: Context) = Izin(
    notifikasi = NotificationManagerCompat.from(k).areNotificationsEnabled(),
    baca = k.packageName in NotificationManagerCompat.getEnabledListenerPackages(k),
    baterai = k.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(k.packageName),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Aplikasi() {
    val keadaan by GudangTitipan.keadaan.collectAsStateWithLifecycle()
    var pengaturan by rememberSaveable { mutableStateOf(false) }
    BackHandler(pengaturan) { pengaturan = false }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text(if (pengaturan) "Pengaturan" else "Titipan") },
            actions = {
                TextButton({ pengaturan = !pengaturan }) {
                    Text(if (pengaturan) "Selesai" else "Pengaturan")
                }
            })
    }) { ruang ->
        LazyColumn(
            Modifier.fillMaxSize().padding(ruang).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (pengaturan) isiPengaturan(keadaan) else isiTitipan(keadaan)
        }
    }
}

private fun LazyListScope.isiTitipan(k: Keadaan) {
    item { KartuIzin() }
    item { Judul("Belum dibeli") }
    if (k.belumDibeli.isEmpty()) item {
        Text("Belum ada titipan.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    items(k.belumDibeli, key = { it.id }) { t ->
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(t.teks, style = MaterialTheme.typography.titleMedium)
                val jeda = "Diingatkan tiap ${t.jedaMenit} menit"
                Text(
                    if (t.pengirim.isEmpty()) jeda else "Dari ${t.pengirim}. $jeda",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button({ GudangTitipan.tandaiDibeli(t.id) }) { Text("Sudah dibeli") }
                    TextButton({ GudangTitipan.hapus(t.id) }) { Text("Hapus") }
                }
            }
        }
    }
    item { KolomTambah("Tambah sendiri") { GudangTitipan.tambah(it, "") } }
    if (k.sudahDibeli.isNotEmpty()) {
        item { Judul("Sudah dibeli") }
        items(k.sudahDibeli.take(20), key = { it.id }) {
            Text(it.teks, textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { TextButton(GudangTitipan::kosongkanRiwayat) { Text("Kosongkan riwayat") } }
    }
}

@OptIn(ExperimentalLayoutApi::class)
private fun LazyListScope.isiPengaturan(k: Keadaan) {
    item { Judul("Ingatkan tiap") }
    item {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 15, 30).forEach { m ->
                FilterChip(k.jedaMenit == m, { GudangTitipan.ubahJeda(m) }, { Text("$m menit") })
            }
        }
    }
    item { Judul("Kata kunci") }
    item {
        Text("Pesan yang memuat salah satu kata ini dianggap titipan. Pesan lain tidak disimpan.",
            style = MaterialTheme.typography.bodyMedium)
    }
    items(k.kataKunci, key = { it }) { kata ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(kata, Modifier.weight(1f))
            TextButton({ GudangTitipan.ubahKataKunci(k.kataKunci - kata) }) { Text("Hapus") }
        }
    }
    item {
        KolomTambah("Tambah kata") {
            GudangTitipan.ubahKataKunci((k.kataKunci + it.lowercase()).distinct())
        }
    }
    item {
        TextButton({ GudangTitipan.ubahKataKunci(PendeteksiTitipan.kataKunciBawaan) }) {
            Text("Kembalikan kata bawaan")
        }
    }
}

@Composable
private fun Judul(teks: String) =
    Text(teks, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary)

@Composable
private fun KolomTambah(label: String, simpan: (String) -> Unit) {
    var teks by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(
        teks, { teks = it }, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            if (teks.isNotBlank()) simpan(teks.trim())
            teks = ""
        }))
}

/** Hilang sendiri setelah semua izin beres. */
@Composable
private fun KartuIzin() {
    val k = LocalContext.current
    var izin by remember { mutableStateOf(cekIzin(k)) }
    LifecycleResumeEffect(Unit) {
        izin = cekIzin(k)
        onPauseOrDispose { }
    }
    val minta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { boleh ->
        izin = cekIzin(k)
        if (boleh) GudangTitipan.pulihkan()
        // Setelah ditolak dua kali Android tidak bertanya lagi, jadi arahkan ke Setelan.
        else k.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, k.packageName))
    }
    if (izin.notifikasi && izin.baca && izin.baterai) return

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Siapkan sekali saja", style = MaterialTheme.typography.titleMedium)
            if (!izin.notifikasi) Langkah("Supaya pengingat bisa muncul.", "Izinkan notifikasi") {
                if (Build.VERSION.SDK_INT >= 33) minta.launch(Manifest.permission.POST_NOTIFICATIONS)
                else k.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, k.packageName))
            }
            if (!izin.baca) {
                Langkah("Supaya titipan dari WhatsApp tercatat sendiri. Notifikasi app lain diabaikan.",
                    "Izinkan baca notifikasi") { bukaIzinBaca(k) }
                if (Build.VERSION.SDK_INT >= 33) Langkah(
                    "Kalau tombolnya abu-abu: buka Info aplikasi, tekan titik tiga di kanan atas, " +
                        "lalu pilih “Izinkan setelan terbatas”.", "Buka Info aplikasi") {
                    k.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", k.packageName, null)))
                }
            }
            if (!izin.baterai) Langkah(
                "Supaya HP tidak mematikan pengingat. Cari TitipBeliin, lalu pilih “Jangan optimalkan”.",
                "Atur baterai") {
                k.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            }
        }
    }
}

private fun bukaIzinBaca(k: Context) {
    val langsung = if (Build.VERSION.SDK_INT >= 30)
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
            Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
            ComponentName(k, PendengarNotifikasi::class.java).flattenToString())
    else Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    // Sebagian merek HP tidak punya halaman langsungnya.
    runCatching { k.startActivity(langsung) }
        .onFailure { k.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }
}

@Composable
private fun Langkah(alasan: String, tombol: String, tekan: () -> Unit) = Column {
    Text(alasan, style = MaterialTheme.typography.bodyMedium)
    FilledTonalButton(tekan) { Text(tombol) }
}
