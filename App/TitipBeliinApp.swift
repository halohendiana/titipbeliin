import SwiftUI
import UserNotifications

@main
struct TitipBeliinApp: App {
    @UIApplicationDelegateAdaptor(Delegasi.self) private var delegasi
    @Environment(\.scenePhase) private var fase

    var body: some Scene {
        WindowGroup {
            LayarUtama()
                .environmentObject(GudangTitipan.bersama)
                .tint(.oranye)
        }
        .onChange(of: fase) { _, baru in
            if baru == .active { Task { await GudangTitipan.bersama.pulihkan() } }
        }
    }
}

final class Delegasi: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions opsi: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        UNUserNotificationCenter.current().delegate = self
        GudangTitipan.daftarkanKategori()
        #if DEBUG
        if ProcessInfo.processInfo.arguments.contains("--demo") {
            Task { @MainActor in
                let g = GudangTitipan.bersama
                await g.proses(pesan: "Sekalian beliin telur sekilo sama kecap ya", pengirim: "Ibu")
                await g.proses(pesan: "titip kopi susu 2", pengirim: "Raka")
            }
        }
        #endif
        return true
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter, willPresent notification: UNNotification
    ) async -> UNNotificationPresentationOptions {
        [.banner, .list, .sound]
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse
    ) async {
        guard let id = UUID(uuidString: response.notification.request.identifier) else { return }
        let gudang = await GudangTitipan.bersama
        switch response.actionIdentifier {
        case GudangTitipan.Aksi.selesai: await gudang.tandaiDibeli(id)
        case GudangTitipan.Aksi.tunda: await gudang.tunda(id)
        case GudangTitipan.Aksi.hapus: await gudang.hapus(id)
        default: break
        }
    }
}
