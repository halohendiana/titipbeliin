import AppIntents
import Foundation

/// Tombol "Sudah dibeli" di Dynamic Island dan layar kunci.
struct SudahDibeliIntent: LiveActivityIntent {
    static var title: LocalizedStringResource = "Sudah dibeli"
    static var isDiscoverable = false

    @Parameter(title: "ID") var idTitipan: String

    init() {}
    init(id: String) { idTitipan = id }

    func perform() async throws -> some IntentResult {
        if let id = UUID(uuidString: idTitipan) {
            await GudangTitipan.bersama.tandaiDibeli(id)
        }
        return .result()
    }
}
