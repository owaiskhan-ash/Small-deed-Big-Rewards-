import Foundation
import Combine

/// Stored on the phone only; no account or remote database is needed.
final class ReadingProgress: ObservableObject {
    @Published private(set) var saved: Set<Int>
    @Published private(set) var read: Set<Int>
    @Published private(set) var lastID: Int
    private let defaults: UserDefaults

    init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
        saved = Set(defaults.array(forKey: "saved") as? [Int] ?? [])
        read = Set(defaults.array(forKey: "read") as? [Int] ?? [])
        lastID = defaults.integer(forKey: "lastID")
    }

    func open(_ id: Int, autoRead: Bool) {
        lastID = id
        defaults.set(id, forKey: "lastID")
        if autoRead && !read.contains(id) { toggleRead(id) }
    }

    func toggleSaved(_ id: Int) {
        if saved.contains(id) { saved.remove(id) } else { saved.insert(id) }
        defaults.set(saved.sorted(), forKey: "saved")
    }

    func toggleRead(_ id: Int) {
        if read.contains(id) { read.remove(id) } else { read.insert(id) }
        defaults.set(read.sorted(), forKey: "read")
    }
}
