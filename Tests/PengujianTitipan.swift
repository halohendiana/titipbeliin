import XCTest
@testable import TitipBeliin

final class PengujianDeteksi: XCTestCase {
    private let d = PendeteksiTitipan(kataKunci: PendeteksiTitipan.kataKunciBawaan)

    func testMengenaliTitipan() {
        for p in [
            "Sekalian beli EFG ya", "titip kopi susu 2", "Nitip rokok dong", "BELIIN telur!",
            "eh tolong beli sabun", "ini titipan mama: gula", "jangan lupa beli galon",
            "jadi titip ya, 2 bungkus", "ga pedes ya, sekalian beliin kerupuk",
        ] { XCTAssertTrue(d.adalahTitipan(p), p) }
    }

    func testMengabaikanYangLain() {
        for p in [
            "", "udah sampe mana?", "udah dibeliin sama kakak", "ga usah beliin telur",
            "gak jadi titip", "gausah nitip deh", "aku beli rumah",
            "Reacted 👍 to: \"titip kopi\"", "Bereaksi 👍 terhadap \"titip kopi\"",
        ] { XCTAssertFalse(d.adalahTitipan(p), p) }
    }
}

@MainActor
final class PengujianGudang: XCTestCase {
    private var berkas: URL!
    private var pengaturan: UserDefaults!

    override func setUp() async throws {
        berkas = FileManager.default.temporaryDirectory.appending(path: "\(UUID()).json")
        pengaturan = UserDefaults(suiteName: UUID().uuidString)
    }

    private func buat() -> GudangTitipan {
        GudangTitipan(berkas: berkas, pengaturan: pengaturan, pakaiSistem: false)
    }

    func testAlurSampaiDibeliDanTersimpan() async {
        let g = buat()
        let masuk = await g.proses(pesan: "titip gula", pengirim: "Ibu")
        let abaikan = await g.proses(pesan: "lagi di mana?", pengirim: "Ibu")
        XCTAssertTrue(masuk)
        XCTAssertFalse(abaikan)
        XCTAssertEqual(g.semua.count, 1)
        XCTAssertEqual(buat().belumDibeli.first?.teks, "titip gula")

        await g.tandaiDibeli(g.semua[0].id)
        XCTAssertTrue(buat().belumDibeli.isEmpty)
        XCTAssertEqual(buat().sudahDibeli.count, 1)
    }

    func testNotifikasiDobelDiabaikan() async {
        let g = buat()
        let t = Date()
        await g.proses(pesan: "titip gula", pengirim: "Ibu", sekarang: t)
        await g.proses(pesan: "titip gula", pengirim: "Ibu", sekarang: t.addingTimeInterval(5))
        XCTAssertEqual(g.semua.count, 1)
        await g.proses(pesan: "titip gula", pengirim: "Ibu", sekarang: t.addingTimeInterval(3600))
        XCTAssertEqual(g.semua.count, 2)
    }

    func testTundaDanUbahJeda() async {
        let g = buat()
        await g.proses(pesan: "titip gula", pengirim: "Ibu")
        XCTAssertEqual(g.semua[0].jedaMenit, 10)
        await g.tunda(g.semua[0].id)
        XCTAssertEqual(g.semua[0].jedaMenit, 30)
        await g.ubahJeda(5)
        XCTAssertEqual(buat().semua[0].jedaMenit, 5)
        XCTAssertEqual(buat().jedaMenit, 5)
    }
}
