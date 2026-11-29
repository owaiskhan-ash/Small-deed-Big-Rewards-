import Foundation

struct Chapter: Decodable, Identifiable {
    let id: Int
    let title, subtitle: String
    let first, last: Int
}

struct Hadith: Decodable, Identifiable {
    let id, chapter: Int
    let chapterName, title, description, arabicText, translation, narrator, reference: String

    func matches(_ query: String) -> Bool {
        let term = query.trimmingCharacters(in: .whitespacesAndNewlines)
        if term.isEmpty { return true }
        if let number = Int(term.hasPrefix("#") ? String(term.dropFirst()) : term) { return id == number }
        return [title, description, chapterName, arabicText, translation, narrator, reference]
            .contains { $0.localizedCaseInsensitiveContains(term) }
    }

    var shareText: String {
        "\(title)\n\n\(arabicText)\n\n\(translation)\n\n\(narrator) · \(reference)\n\nSmall Deeds, Big Rewards · #\(id)"
    }
}

struct Library: Decodable {
    let chapters: [Chapter]
    let hadiths: [Hadith]

    static func load(from url: URL) throws -> Library {
        let library = try JSONDecoder().decode(Library.self, from: Data(contentsOf: url))
        guard !library.hadiths.isEmpty, !library.chapters.isEmpty else { throw CocoaError(.fileReadCorruptFile) }
        return library
    }

    func daily(on date: Date = Date(), calendar: Calendar = .current) -> Hadith {
        let start = calendar.startOfDay(for: Date(timeIntervalSince1970: 0))
        let day = calendar.dateComponents([.day], from: start, to: calendar.startOfDay(for: date)).day ?? 0
        return hadiths[(day % hadiths.count + hadiths.count) % hadiths.count]
    }
}
