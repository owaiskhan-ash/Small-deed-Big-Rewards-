import SwiftUI

private enum Page: Hashable {
    case chapter(Int), reading(Int)
}

struct LibraryTabs: View {
    let library: Library
    @EnvironmentObject private var progress: ReadingProgress

    var body: some View {
        TabView {
            stack { TodayView(library: library) }
                .tabItem { Label("Today", systemImage: "sun.max") }
            stack { BrowseView(library: library) }
                .tabItem { Label("Browse", systemImage: "magnifyingglass") }
            stack {
                List {
                    EntryRows(entries: library.hadiths.filter { progress.saved.contains($0.id) },
                              empty: "Tap the bookmark in a reading to save it here.")
                }
                .navigationTitle("Saved readings")
            }
            .tabItem { Label("Saved", systemImage: "bookmark") }
        }
    }

    private func stack<Content: View>(@ViewBuilder _ content: () -> Content) -> some View {
        NavigationStack {
            content().navigationDestination(for: Page.self) { page in
                switch page {
                case .chapter(let id):
                    if let chapter = library.chapters.first(where: { $0.id == id }) {
                        List {
                            Section {
                                Text(chapter.title).font(.title2.weight(.semibold))
                                Text(chapter.subtitle).foregroundStyle(.secondary)
                            }
                            EntryRows(entries: library.hadiths.filter { $0.chapter == id }, empty: "No readings.")
                        }
                        .navigationTitle("Chapter \(id)")
                        .navigationBarTitleDisplayMode(.inline)
                    }
                case .reading(let id):
                    if let index = library.hadiths.firstIndex(where: { $0.id == id }) {
                        HadithReader(entries: library.hadiths, startIndex: index)
                    }
                }
            }
        }
    }
}

private struct TodayView: View {
    let library: Library
    @EnvironmentObject private var progress: ReadingProgress
    @State private var showSettings = false

    var body: some View {
        List {
            Section {
                TimelineView(.everyMinute) { context in
                    let reading = library.daily(on: context.date)
                    NavigationLink(value: Page.reading(reading.id)) {
                        VStack(alignment: .leading, spacing: 10) {
                            Label("Daily reading · No. \(reading.id)", systemImage: "sun.max.fill")
                                .font(.subheadline.weight(.medium))
                            Text(reading.title).font(.system(.title, design: .serif).bold())
                            Text(reading.chapterName).font(.subheadline)
                        }
                        .foregroundStyle(.white)
                        .padding(.vertical, 12)
                    }
                }
                .listRowBackground(LinearGradient(colors: [Color(red: 0.04, green: 0.24, blue: 0.21),
                                                            Color(red: 0.04, green: 0.38, blue: 0.29)],
                                                  startPoint: .topLeading, endPoint: .bottomTrailing))
            } header: { Text("Small Deeds, Big Rewards") }

            Section("Your progress") {
                ProgressView(value: Double(progress.read.intersection(library.hadiths.map(\.id)).count),
                             total: Double(library.hadiths.count)) {
                    Text("\(progress.read.intersection(library.hadiths.map(\.id)).count) of \(library.hadiths.count) read")
                }
                if let last = library.hadiths.first(where: { $0.id == progress.lastID }) {
                    NavigationLink(value: Page.reading(last.id)) {
                        Label("Resume: \(last.title)", systemImage: "book")
                    }
                }
            }

            Section("Chapters") {
                ForEach(library.chapters) { chapter in
                    NavigationLink(value: Page.chapter(chapter.id)) {
                        HStack(spacing: 12) {
                            Text(String(format: "%02d", chapter.id))
                                .font(.system(.headline, design: .serif)).foregroundStyle(Color.accentColor)
                            VStack(alignment: .leading, spacing: 4) {
                                Text(chapter.title).font(.headline)
                                Text("Readings \(chapter.first)–\(chapter.last)").font(.caption).foregroundStyle(.secondary)
                            }
                        }
                        .padding(.vertical, 3)
                    }
                }
            }
        }
        .navigationTitle("Today")
        .toolbar {
            Button { showSettings = true } label: { Label("Reading settings", systemImage: "textformat.size") }
        }
        .sheet(isPresented: $showSettings) { ReaderSettings() }
    }
}

private struct BrowseView: View {
    let library: Library
    @EnvironmentObject private var progress: ReadingProgress
    @State private var query = ""
    @State private var onlyUnread = false

    var body: some View {
        List {
            Toggle("Only unread", isOn: $onlyUnread)
            Section {
                EntryRows(entries: library.hadiths.filter {
                    $0.matches(query) && (!onlyUnread || !progress.read.contains($0.id))
                }, empty: "No matching readings. Try another word or turn off the unread filter.")
            }
        }
        .navigationTitle("Browse")
        .searchable(text: $query, prompt: "Words, narrator or #number")
    }
}

private struct EntryRows: View {
    let entries: [Hadith]
    let empty: String
    @EnvironmentObject private var progress: ReadingProgress

    var body: some View {
        if entries.isEmpty {
            Text(empty).foregroundStyle(.secondary)
        } else {
            ForEach(entries) { entry in
                NavigationLink(value: Page.reading(entry.id)) {
                    HStack {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("#\(entry.id) · \(entry.chapterName)").font(.caption).foregroundStyle(.secondary)
                            Text(entry.title).font(.headline)
                        }
                        Spacer()
                        if progress.read.contains(entry.id) {
                            Image(systemName: "checkmark.circle").accessibilityLabel("Read")
                        }
                        if progress.saved.contains(entry.id) {
                            Image(systemName: "bookmark.fill").accessibilityLabel("Saved")
                        }
                    }
                    .padding(.vertical, 3)
                }
            }
        }
    }
}
