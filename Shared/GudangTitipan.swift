import ActivityKit
import Foundation
import UserNotifications

/// Sumber data tunggal. Hanya dijalankan di proses app: App Intent biasa dan
/// LiveActivityIntent sama-sama dieksekusi di sana, jadi tidak perlu App Group.
@MainActor
final class GudangTitipan: ObservableObject {
    static let bersama = GudangTitipan()

    static let jedaTunda = 30
    static let kategori = "TITIPAN"
    enum Aksi {
        static let selesai = "SELESAI"
        static let tunda = "TUNDA"
        static let hapus = "HAPUS"
    }

    @Published private(set) var semua: [Titipan] = []
    @Published private(set) var jedaMenit: Int
    @Published private(set) var kataKunci: [String]

    private let berkas: URL
    private let pengaturan: UserDefaults
    private let pakaiSistem: Bool

    var belumDibeli: [Titipan] {
        semua.filter { $0.selesai == nil }.sorted { $0.dibuat > $1.dibuat }
    }
    var sudahDibeli: [Titipan] {
        semua.filter { $0.selesai != nil }.sorted { $0.selesai! > $1.selesai! }
    }

    /// `pakaiSistem: false` mematikan notifikasi dan Live Activity untuk pengujian.
    init(berkas: URL? = nil, pengaturan: UserDefaults = .standard, pakaiSistem: Bool = true) {
        self.berkas = berkas ?? URL.applicationSupportDirectory.appending(path: "titipan.json")
        self.pengaturan = pengaturan
        self.pakaiSistem = pakaiSistem
        let jeda = pengaturan.integer(forKey: "jedaMenit")
        jedaMenit = jeda > 0 ? jeda : 10
        kataKunci = pengaturan.stringArray(forKey: "kataKunci") ?? PendeteksiTitipan.kataKunciBawaan
        if let data = try? Data(contentsOf: self.berkas),
           let isi = try? JSONDecoder().decode([Titipan].self, from: data) {
            semua = isi
        }
    }

    // MARK: Perubahan data

    /// Pintu masuk dari Shortcuts. Pesan yang bukan titipan langsung dilupakan.
    @discardableResult
    func proses(pesan: String, pengirim: String, sekarang: Date = Date()) async -> Bool {
        guard PendeteksiTitipan(kataKunci: kataKunci).adalahTitipan(pesan) else { return false }
        return await tambah(teks: pesan, pengirim: pengirim, sekarang: sekarang)
    }

    @discardableResult
    func tambah(teks: String, pengirim: String, sekarang: Date = Date()) async -> Bool {
        let teks = teks.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !teks.isEmpty else { return false }
        // Notifikasi yang sama kadang datang dua kali.
        let dobel = semua.contains {
            $0.teks == teks && $0.pengirim == pengirim && sekarang.timeIntervalSince($0.dibuat) < 120
        }
        guard !dobel else { return false }

        let baru = Titipan(teks: teks, pengirim: pengirim, dibuat: sekarang, jedaMenit: jedaMenit)
        semua.append(baru)
        simpan()
        await jadwalkan(baru)
        await segarkanIsland()
        return true
    }

    func tandaiDibeli(_ id: UUID) async {
        guard let i = semua.firstIndex(where: { $0.id == id }), semua[i].selesai == nil else { return }
        semua[i].selesai = Date()
        simpan()
        batalkan([id])
        await segarkanIsland()
    }

    /// Mulai sekarang pengingat titipan ini datang lebih jarang.
    func tunda(_ id: UUID) async {
        guard let i = semua.firstIndex(where: { $0.id == id }), semua[i].selesai == nil else { return }
        semua[i].jedaMenit = Self.jedaTunda
        simpan()
        await jadwalkan(semua[i])
    }

    func hapus(_ id: UUID) async {
        semua.removeAll { $0.id == id }
        simpan()
        batalkan([id])
        await segarkanIsland()
    }

    func kosongkanRiwayat() {
        semua.removeAll { $0.selesai != nil }
        simpan()
    }

    func ubahJeda(_ menit: Int) async {
        jedaMenit = menit
        pengaturan.set(menit, forKey: "jedaMenit")
        for i in semua.indices where semua[i].selesai == nil {
            semua[i].jedaMenit = menit
            await jadwalkan(semua[i])
        }
        simpan()
    }

    func ubahKataKunci(_ baru: [String]) {
        kataKunci = baru
        pengaturan.set(baru, forKey: "kataKunci")
    }

    /// Dipanggil tiap app dibuka: pasang lagi pengingat atau Live Activity yang hilang.
    func pulihkan() async {
        guard pakaiSistem else { return }
        let terpasang = Set(
            await UNUserNotificationCenter.current().pendingNotificationRequests().map(\.identifier))
        for t in belumDibeli where !terpasang.contains(t.id.uuidString) { await jadwalkan(t) }
        await segarkanIsland()
    }

    private func simpan() {
        do {
            try FileManager.default.createDirectory(
                at: berkas.deletingLastPathComponent(), withIntermediateDirectories: true)
            // Tetap bisa dibaca dan ditulis saat HP terkunci (setelah dibuka sekali sejak menyala).
            try JSONEncoder().encode(semua).write(
                to: berkas, options: [.atomic, .completeFileProtectionUntilFirstUserAuthentication])
        } catch {
            print("Gagal menyimpan titipan: \(error)")
        }
    }

    // MARK: Notifikasi berulang

    static func daftarkanKategori() {
        let selesai = UNNotificationAction(identifier: Aksi.selesai, title: "Sudah dibeli")
        let tunda = UNNotificationAction(identifier: Aksi.tunda, title: "Ingatkan tiap \(jedaTunda) menit saja")
        let hapus = UNNotificationAction(
            identifier: Aksi.hapus, title: "Bukan titipan", options: .destructive)
        UNUserNotificationCenter.current().setNotificationCategories([
            UNNotificationCategory(
                identifier: kategori, actions: [selesai, tunda, hapus], intentIdentifiers: [])
        ])
    }

    private func jadwalkan(_ t: Titipan) async {
        guard pakaiSistem else { return }
        let isi = UNMutableNotificationContent()
        isi.title = t.pengirim.isEmpty ? "Jangan lupa titipan" : "Titipan \(t.pengirim)"
        isi.body = t.teks
        isi.sound = .default
        isi.categoryIdentifier = Self.kategori
        isi.threadIdentifier = Self.kategori
        // Berulang terus oleh iOS, walaupun app ditutup, sampai dibatalkan.
        let pemicu = UNTimeIntervalNotificationTrigger(
            timeInterval: TimeInterval(max(1, t.jedaMenit) * 60), repeats: true)
        try? await UNUserNotificationCenter.current().add(
            UNNotificationRequest(identifier: t.id.uuidString, content: isi, trigger: pemicu))
    }

    private func batalkan(_ id: [UUID]) {
        guard pakaiSistem else { return }
        let kunci = id.map(\.uuidString)
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: kunci)
        UNUserNotificationCenter.current().removeDeliveredNotifications(withIdentifiers: kunci)
    }

    // MARK: Dynamic Island

    private func segarkanIsland() async {
        guard pakaiSistem else { return }
        let aktif = Activity<AtributTitipan>.activities.filter {
            $0.activityState == .active || $0.activityState == .stale
        }
        guard let t = belumDibeli.first else {
            for a in aktif { await a.end(nil, dismissalPolicy: .immediate) }
            return
        }
        // Batas data Live Activity 4 KB, jadi teks panjang dipotong.
        let isi = ActivityContent(
            state: AtributTitipan.ContentState(
                id: t.id.uuidString, teks: String(t.teks.prefix(160)),
                pengirim: String(t.pengirim.prefix(60)), jumlah: belumDibeli.count),
            staleDate: nil)
        if let a = aktif.first {
            await a.update(isi)
        } else {
            do {
                _ = try Activity.request(attributes: AtributTitipan(), content: isi)
            } catch {
                // Notifikasi tetap jalan walaupun Live Activity dimatikan pengguna.
                print("Live Activity tidak bisa dimulai: \(error)")
            }
        }
    }
}
