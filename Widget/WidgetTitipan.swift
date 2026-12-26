import ActivityKit
import AppIntents
import SwiftUI
import WidgetKit

@main
struct KumpulanWidget: WidgetBundle {
    var body: some Widget { IslandTitipan() }
}

struct IslandTitipan: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: AtributTitipan.self) { konteks in
            HStack(alignment: .center, spacing: 12) {
                IsiTitipan(isi: konteks.state)
                Spacer(minLength: 0)
                TombolDibeli(id: konteks.state.id)
            }
            .padding()
        } dynamicIsland: { konteks in
            DynamicIsland {
                DynamicIslandExpandedRegion(.bottom) {
                    VStack(alignment: .leading, spacing: 10) {
                        IsiTitipan(isi: konteks.state)
                        TombolDibeli(id: konteks.state.id).frame(maxWidth: .infinity)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
            } compactLeading: {
                Image(systemName: "bag.fill").foregroundStyle(.oranye)
            } compactTrailing: {
                Text(konteks.state.jumlah > 1 ? "\(konteks.state.jumlah) titipan" : "Titipan")
                    .font(.caption2.weight(.semibold))
            } minimal: {
                Text("\(konteks.state.jumlah)").bold().foregroundStyle(.oranye)
            }
            .keylineTint(.oranye)
        }
    }
}

private struct IsiTitipan: View {
    let isi: AtributTitipan.ContentState

    var body: some View {
        VStack(alignment: .leading, spacing: 3) {
            Text(isi.teks).font(.headline).lineLimit(2)
            Text(keterangan).font(.footnote).foregroundStyle(.secondary).lineLimit(1)
        }
    }

    private var keterangan: String {
        let siapa = isi.pengirim.isEmpty ? "Titipan" : "Dari \(isi.pengirim)"
        return isi.jumlah > 1 ? "\(siapa), +\(isi.jumlah - 1) titipan lain" : siapa
    }
}

private struct TombolDibeli: View {
    let id: String

    var body: some View {
        Button(intent: SudahDibeliIntent(id: id)) {
            Text("Sudah dibeli").font(.subheadline.weight(.semibold))
        }
        .buttonStyle(.borderedProminent)
        .tint(.oranye)
    }
}
