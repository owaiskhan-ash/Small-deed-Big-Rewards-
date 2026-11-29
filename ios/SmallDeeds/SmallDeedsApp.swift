import SwiftUI

@main
struct SmallDeedsApp: App {
    @StateObject private var progress = ReadingProgress()
    @AppStorage("appearance") private var appearance = "System"
    private let library = Bundle.main.url(forResource: "Catalog", withExtension: "json")
        .flatMap { try? Library.load(from: $0) }

    var body: some Scene {
        WindowGroup {
            Group {
                if let library {
                    LibraryTabs(library: library)
                        .environmentObject(progress)
                } else {
                    Label("The bundled reading library could not be opened.", systemImage: "book.closed")
                        .padding()
                }
            }
            .tint(.accentColor)
            .preferredColorScheme(appearance == "Dark" ? .dark : appearance == "Light" ? .light : nil)
        }
    }
}
