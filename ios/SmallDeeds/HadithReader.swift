import SwiftUI

struct HadithReader: View {
    let entries: [Hadith]
    @State private var index: Int
    @State private var settings = false
    @EnvironmentObject private var progress: ReadingProgress
    @AppStorage("showArabic") private var showArabic = true
    @AppStorage("serifTranslation") private var serifTranslation = true
    @AppStorage("autoRead") private var autoRead = true
    @ScaledMetric(relativeTo: .title2) private var arabicSize: CGFloat = 26

    init(entries: [Hadith], startIndex: Int) {
        self.entries = entries
        _index = State(initialValue: startIndex)
    }

    private var entry: Hadith { entries[index] }

    var body: some View {
        ScrollViewReader { scroll in
            ScrollView {
                VStack(alignment: .leading, spacing: 18) {
                    Text(entry.chapterName.uppercased()).font(.caption.weight(.semibold))
                        .foregroundStyle(Color.accentColor).id("top")
                    Text(entry.title).font(.system(.largeTitle, design: .serif).bold())
                    Text(entry.description).font(.subheadline).foregroundStyle(.secondary)
                    Divider()
                    if showArabic {
                        Text(entry.arabicText)
                            .font(.system(size: arabicSize)).lineSpacing(7)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .environment(\.layoutDirection, .rightToLeft)
                            .textSelection(.enabled)
                    }
                    Text(entry.translation)
                        .font(.system(.body, design: serifTranslation ? .serif : .default))
                        .lineSpacing(5).textSelection(.enabled)
                    VStack(alignment: .leading, spacing: 6) {
                        Label(entry.narrator, systemImage: "person")
                        Text(entry.reference).foregroundStyle(.secondary).textSelection(.enabled)
                    }
                    .font(.footnote)
                    Divider()
                    Button { progress.toggleRead(entry.id) } label: {
                        Label(progress.read.contains(entry.id) ? "Mark unread" : "Mark as read",
                              systemImage: progress.read.contains(entry.id) ? "checkmark.circle.fill" : "circle")
                    }
                    .buttonStyle(.bordered)
                    HStack {
                        Button { index -= 1 } label: { Label("Previous", systemImage: "chevron.left") }
                            .disabled(index == 0)
                        Spacer()
                        Button { index += 1 } label: { HStack { Text("Next"); Image(systemName: "chevron.right") } }
                            .disabled(index == entries.count - 1)
                    }
                    .buttonStyle(.bordered)
                }
                .frame(maxWidth: .infinity, alignment: .leading).padding()
            }
            .onAppear { progress.open(entry.id, autoRead: autoRead) }
            .onChange(of: index) { _ in
                progress.open(entry.id, autoRead: autoRead)
                scroll.scrollTo("top", anchor: .top)
            }
        }
        .navigationTitle("Reading \(entry.id)")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItemGroup(placement: .navigationBarTrailing) {
                Button { progress.toggleSaved(entry.id) } label: {
                    Label(progress.saved.contains(entry.id) ? "Remove bookmark" : "Save reading",
                          systemImage: progress.saved.contains(entry.id) ? "bookmark.fill" : "bookmark")
                }
                Menu {
                    Button { settings = true } label: { Label("Reading settings", systemImage: "textformat.size") }
                    ShareLink(item: entry.shareText)
                } label: { Label("More options", systemImage: "ellipsis.circle") }
            }
        }
        .sheet(isPresented: $settings) { ReaderSettings() }
    }
}

struct ReaderSettings: View {
    @Environment(\.dismiss) private var dismiss
    @AppStorage("showArabic") private var showArabic = true
    @AppStorage("serifTranslation") private var serifTranslation = true
    @AppStorage("autoRead") private var autoRead = true
    @AppStorage("appearance") private var appearance = "System"

    var body: some View {
        NavigationStack {
            Form {
                Section("Reading") {
                    Toggle("Show Arabic text", isOn: $showArabic)
                    Toggle("Use serif translation font", isOn: $serifTranslation)
                    Toggle("Mark as read on open", isOn: $autoRead)
                }
                Picker("Appearance", selection: $appearance) {
                    ForEach(["System", "Light", "Dark"], id: \.self) { Text($0) }
                }
                Section { Text("The library works offline. Bookmarks and reading progress are stored on this device.") }
            }
            .navigationTitle("Reading settings")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar { ToolbarItem(placement: .confirmationAction) { Button("Done") { dismiss() } } }
        }
    }
}
