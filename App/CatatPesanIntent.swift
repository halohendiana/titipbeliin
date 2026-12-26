import AppIntents

/// Aksi yang dipanggil automation Shortcuts setiap ada notifikasi WhatsApp.
/// LiveActivityIntent membuat iOS mengizinkan Dynamic Island dimulai dari latar belakang.
struct CatatPesanIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Periksa Pesan Titipan"
    static var description = IntentDescription(
        "Memeriksa isi pesan. Kalau isinya titipan, pengingat berulang langsung dipasang. Pesan lain diabaikan dan tidak disimpan.")
    static var openAppWhenRun = false
    static var authenticationPolicy: IntentAuthenticationPolicy = .alwaysAllowed

    @Parameter(title: "Isi pesan", description: "Pilih Body dari notifikasi")
    var pesan: String?

    @Parameter(title: "Pengirim", description: "Pilih Title dari notifikasi")
    var pengirim: String?

    static var parameterSummary: some ParameterSummary {
        Summary("Periksa titipan di \(\.$pesan) dari \(\.$pengirim)")
    }

    func perform() async throws -> some IntentResult {
        // Kosong (misalnya foto tanpa teks) bukan error, supaya automation tidak protes.
        await GudangTitipan.bersama.proses(pesan: pesan ?? "", pengirim: pengirim ?? "")
        return .result()
    }
}
