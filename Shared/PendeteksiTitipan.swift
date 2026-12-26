import Foundation

/// Menentukan apakah sebuah pesan berisi titipan belanja.
/// Semua pemeriksaan terjadi di HP; tidak ada yang dikirim ke mana pun.
struct PendeteksiTitipan {
    static let kataKunciBawaan = [
        "titip", "nitip", "sekalian", "beliin", "beli in", "belikan",
        "tolong beli", "beli juga", "jangan lupa beli",
    ]

    /// Kalau salah satu ini muncul tepat sebelum kata kunci, pesannya pembatalan.
    private static let pembatal: Set<String> = [
        "gausah", "gakusah", "usah", "jadi", "batal", "jangan",
    ]
    private static let penyangkal: Set<String> = [
        "ga", "gak", "nggak", "ngga", "enggak", "tidak", "tak", "ndak", "teu",
    ]
    /// Notifikasi reaksi mengutip pesan lama, jadi bukan titipan baru.
    private static let awalanReaksi = ["reacted ", "bereaksi ", "memberi reaksi ", "menanggapi "]

    var kataKunci: [String]

    func adalahTitipan(_ pesan: String) -> Bool {
        let rapi = pesan.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if Self.awalanReaksi.contains(where: rapi.hasPrefix) { return false }

        let kata = Self.pecah(rapi)
        for kunci in kataKunci.map({ Self.pecah($0.lowercased()) }) where !kunci.isEmpty {
            guard kata.count >= kunci.count else { continue }
            for awal in 0...(kata.count - kunci.count)
            where Self.cocok(kata, kunci, mulai: awal) && !Self.dibatalkan(kata, sebelum: awal) {
                return true
            }
        }
        return false
    }

    /// Kata terakhir boleh berimbuhan: "titip" juga mengenali "titipan" dan "titipin".
    private static func cocok(_ kata: [String], _ kunci: [String], mulai: Int) -> Bool {
        for (i, k) in kunci.enumerated() {
            let w = kata[mulai + i]
            let sama = i == kunci.count - 1 && k.count >= 4 ? w.hasPrefix(k) : w == k
            if !sama { return false }
        }
        return true
    }

    private static func dibatalkan(_ kata: [String], sebelum i: Int) -> Bool {
        guard i > 0 else { return false }
        let satu = kata[i - 1]
        if penyangkal.contains(satu) { return true }
        guard pembatal.contains(satu) else { return false }
        // "jadi titip" adalah titipan; "ga jadi titip" bukan.
        if satu == "jadi" { return i > 1 && penyangkal.contains(kata[i - 2]) }
        return true
    }

    private static func pecah(_ teks: String) -> [String] {
        teks.components(separatedBy: CharacterSet.alphanumerics.inverted).filter { !$0.isEmpty }
    }
}
