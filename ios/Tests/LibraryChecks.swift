import Foundation

@main
struct LibraryChecks {
    static func main() throws {
        let library = try Library.load(from: URL(fileURLWithPath: CommandLine.arguments[1]))
        precondition(library.chapters.count == 8 && library.hadiths.count == 100)
        for chapter in library.chapters {
            let entries = library.hadiths.filter { $0.chapter == chapter.id }
            precondition(entries.map(\.id) == Array(chapter.first...chapter.last))
            precondition(entries.allSatisfy { !$0.arabicText.isEmpty && !$0.reference.isEmpty })
        }
        let first = library.hadiths[0]
        precondition(first.matches("radiant walk") && first.matches("Aws bin Aws"))
        precondition(first.matches("#1") && !first.matches("#11"))
        precondition(first.matches(first.arabicText) && first.shareText.contains(first.reference))
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = TimeZone(secondsFromGMT: 0)!
        let start = Date(timeIntervalSince1970: 0)
        precondition(library.daily(on: start, calendar: calendar).id == first.id)
        precondition(library.daily(on: start.addingTimeInterval(86399), calendar: calendar).id == first.id)
        precondition(library.daily(on: start.addingTimeInterval(86400), calendar: calendar).id == library.hadiths[1].id)

        let suite = "SmallDeeds.checks.\(UUID().uuidString)"
        let defaults = UserDefaults(suiteName: suite)!
        defer { defaults.removePersistentDomain(forName: suite) }
        let progress = ReadingProgress(defaults: defaults)
        progress.open(2, autoRead: false)
        precondition(progress.lastID == 2 && progress.read.isEmpty)
        progress.open(1, autoRead: true)
        progress.open(1, autoRead: true)
        progress.toggleSaved(1)
        let restored = ReadingProgress(defaults: defaults)
        precondition(restored.saved == [1] && restored.read == [1] && restored.lastID == 1)
        restored.toggleSaved(1)
        restored.toggleRead(1)
        precondition(restored.saved.isEmpty && restored.read.isEmpty)
        print("Catalog, search, daily reading and progress persistence checks passed.")
    }
}
