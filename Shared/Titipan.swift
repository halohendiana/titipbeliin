import ActivityKit
import Foundation

struct Titipan: Codable, Identifiable, Equatable {
    var id = UUID()
    var teks: String
    var pengirim: String
    var dibuat = Date()
    var selesai: Date?
    var jedaMenit: Int
}

struct AtributTitipan: ActivityAttributes {
    struct ContentState: Codable, Hashable {
        var id: String
        var teks: String
        var pengirim: String
        /// Jumlah semua titipan yang belum dibeli.
        var jumlah: Int
    }
}
