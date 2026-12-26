import SwiftUI
import UserNotifications

struct LayarUtama: View {
    @EnvironmentObject private var gudang: GudangTitipan
    @Environment(\.scenePhase) private var fase
    @AppStorage("panduanSelesai") private var panduanSelesai = false
    @State private var izin: UNAuthorizationStatus = .authorized
    @State private var bukaPengaturan = false
    @State private var teksBaru = ""

    var body: some View {
        NavigationStack {
            List {
                if izin == .notDetermined || izin == .denied { bagianIzin }
                if !panduanSelesai { bagianPanduan }
                bagianTitipan
                if !gudang.sudahDibeli.isEmpty { bagianRiwayat }
            }
            .navigationTitle("Titipan")
            .toolbar {
                Button("Pengaturan", systemImage: "gearshape") { bukaPengaturan = true }
            }
            .sheet(isPresented: $bukaPengaturan) { LayarPengaturan() }
            .task(id: fase) { await cekIzin() }
        }
    }

    private var bagianIzin: some View {
        Section {
            Button(izin == .denied ? "Buka Settings untuk menyalakan notifikasi" : "Izinkan notifikasi") {
                Task {
                    if izin == .denied {
                        if let url = URL(string: UIApplication.openNotificationSettingsURLString) {
                            await UIApplication.shared.open(url)
                        }
                    } else {
                        _ = try? await UNUserNotificationCenter.current()
                            .requestAuthorization(options: [.alert, .sound])
                        await cekIzin()
                        await gudang.pulihkan()
                    }
                }
            }
        } footer: {
            Text("Tanpa izin ini, pengingat tidak bisa muncul.")
        }
    }

    private var bagianPanduan: some View {
        Section {
            NavigationLink("Sambungkan ke WhatsApp") { LayarPanduan() }
        } footer: {
            Text("Cukup sekali. Setelah itu titipan dari WhatsApp tercatat sendiri.")
        }
    }

    private var bagianTitipan: some View {
        Section {
            if gudang.belumDibeli.isEmpty {
                Text("Belum ada titipan.").foregroundStyle(.secondary)
            }
            ForEach(gudang.belumDibeli) { t in
                HStack(alignment: .top, spacing: 12) {
                    Button {
                        Task { await gudang.tandaiDibeli(t.id) }
                    } label: {
                        Image(systemName: "circle").font(.title2)
                    }
                    .buttonStyle(.borderless)
                    .accessibilityLabel("Tandai sudah dibeli")
                    VStack(alignment: .leading, spacing: 4) {
                        Text(t.teks)
                        Text(keterangan(t)).font(.footnote).foregroundStyle(.secondary)
                    }
                }
                .swipeActions {
                    Button("Hapus", role: .destructive) { Task { await gudang.hapus(t.id) } }
                }
            }
            TextField("Tambah sendiri", text: $teksBaru)
                .submitLabel(.done)
                .onSubmit {
                    let teks = teksBaru
                    teksBaru = ""
                    Task { await gudang.tambah(teks: teks, pengirim: "") }
                }
        } header: {
            Text("Belum dibeli")
        }
    }

    private var bagianRiwayat: some View {
        Section("Sudah dibeli") {
            ForEach(gudang.sudahDibeli.prefix(20)) { t in
                Text(t.teks).strikethrough().foregroundStyle(.secondary)
            }
            Button("Kosongkan riwayat", role: .destructive) { gudang.kosongkanRiwayat() }
        }
    }

    private func keterangan(_ t: Titipan) -> String {
        let jeda = "diingatkan tiap \(t.jedaMenit) menit"
        return t.pengirim.isEmpty ? jeda.prefix(1).uppercased() + jeda.dropFirst() : "\(t.pengirim), \(jeda)"
    }

    private func cekIzin() async {
        izin = await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
    }
}

struct LayarPengaturan: View {
    @EnvironmentObject private var gudang: GudangTitipan
    @Environment(\.dismiss) private var tutup
    @State private var kataBaru = ""

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    Picker("Ingatkan tiap", selection: Binding(
                        get: { gudang.jedaMenit },
                        set: { baru in Task { await gudang.ubahJeda(baru) } }
                    )) {
                        ForEach([5, 10, 15, 30], id: \.self) { Text("\($0) menit").tag($0) }
                    }
                    NavigationLink("Sambungkan ke WhatsApp") { LayarPanduan() }
                }
                Section {
                    ForEach(gudang.kataKunci, id: \.self) { Text($0) }
                        .onDelete { posisi in
                            var k = gudang.kataKunci
                            k.remove(atOffsets: posisi)
                            gudang.ubahKataKunci(k)
                        }
                    TextField("Tambah kata", text: $kataBaru)
                        .textInputAutocapitalization(.never)
                        .submitLabel(.done)
                        .onSubmit {
                            let k = kataBaru.trimmingCharacters(in: .whitespaces).lowercased()
                            kataBaru = ""
                            if !k.isEmpty, !gudang.kataKunci.contains(k) {
                                gudang.ubahKataKunci(gudang.kataKunci + [k])
                            }
                        }
                    Button("Kembalikan kata bawaan") {
                        gudang.ubahKataKunci(PendeteksiTitipan.kataKunciBawaan)
                    }
                } header: {
                    Text("Kata kunci")
                } footer: {
                    Text("Pesan yang memuat salah satu kata ini dianggap titipan. Pesan lain tidak disimpan.")
                }
            }
            .navigationTitle("Pengaturan")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { Button("Selesai") { tutup() } }
        }
    }
}

struct LayarPanduan: View {
    @EnvironmentObject private var gudang: GudangTitipan
    @AppStorage("panduanSelesai") private var panduanSelesai = false
    @Environment(\.openURL) private var bukaURL

    private let langkah = [
        "Di Shortcuts, buat automation baru dan pilih Notification.",
        "Di bagian App, pilih WhatsApp. Filter lainnya biarkan kosong.",
        "Pilih supaya automation langsung jalan tanpa konfirmasi.",
        "Tambahkan aksi “Periksa Pesan Titipan” dari TitipBeliin.",
        "Isi pesan: pilih Body dari notifikasi. Pengirim: pilih Title.",
        "Pastikan automation-nya menyala.",
    ]

    var body: some View {
        List {
            Section {
                ForEach(Array(langkah.enumerated()), id: \.offset) { i, teks in
                    Label { Text(teks) } icon: { Text("\(i + 1)").bold().foregroundStyle(.oranye) }
                }
                Button("Buka Shortcuts") {
                    if let url = URL(string: "shortcuts://") { bukaURL(url) }
                }
            } footer: {
                Text("Butuh iOS 27 atau lebih baru.")
            }
            Section("Pesan tidak tercatat kalau") {
                Text("Chat-nya sedang terbuka saat pesan masuk.")
                Text("Preview notifikasi WhatsApp disembunyikan, atau chat-nya di-mute.")
                Text("WhatsApp dikunci dengan Require Face ID dari iPhone. App Lock di dalam WhatsApp tidak masalah.")
                Text("Isinya voice note atau foto.")
            }
            Section {
                Button("Coba dengan contoh pesan") {
                    Task { await gudang.proses(pesan: "Sekalian beliin telur ya", pengirim: "Contoh") }
                }
                Button("Sudah tersambung") { panduanSelesai = true }
            }
        }
        .navigationTitle("Sambungkan")
        .navigationBarTitleDisplayMode(.inline)
    }
}
