import OpenTuneCore
import SwiftUI

/**
 * Podcasts hub for ZURA V4 on iOS: topic discovery and live search over
 * YouTube Music shows and episodes, with native playback and background audio.
 */
struct PodcastsView: View {
    @EnvironmentObject private var player: Player
    @Environment(\.openRoute) private var openRoute
    @State private var selectedTopic = ""
    @State private var query = ""
    @State private var results: [SearchResult] = []
    @State private var loading = false
    @State private var error: String?

    private let topics: [(id: String, label: String)] = [
        ("", "Featured"),
        ("technology", "Technology"),
        ("music", "Music"),
        ("news", "News"),
        ("comedy", "Comedy"),
        ("science", "Science"),
    ]

    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 20) {
                topicBar
                if loading && results.isEmpty {
                    ForEach(0..<2, id: \.self) { _ in ShelfPlaceholder() }
                } else if let error, results.isEmpty {
                    ErrorState(message: error) { Task { await load() } }
                } else if shows.isEmpty && episodes.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "waveform.circle")
                            .font(.system(size: 38))
                            .foregroundStyle(Theme.accent)
                        Text("No podcasts found")
                            .font(.headline)
                        Text("Try another topic or search for a show name.")
                            .font(.subheadline)
                            .foregroundStyle(Theme.subtle)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 48)
                } else {
                    if !shows.isEmpty {
                        showsSection
                    }
                    if !episodes.isEmpty {
                        episodesSection
                    }
                }
            }
            .padding(.top, 6)
            .padding(.bottom, 24)
        }
        .background(Theme.background)
        .navigationTitle("Podcasts")
        .searchable(text: $query, prompt: "Search podcasts and episodes")
        .onSubmit(of: .search) {
            selectedTopic = query.trimmingCharacters(in: .whitespacesAndNewlines)
            Task { await load() }
        }
        .onChange(of: query) { next in
            if next.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty && !selectedTopic.isEmpty {
                selectedTopic = ""
                Task { await load() }
            }
        }
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                NavigationLink(value: Route.settings) { Image(systemName: "gearshape") }
                    .accessibilityLabel("Settings")
            }
        }
        .refreshable { await load() }
        .task { if results.isEmpty { await load() } }
    }

    private var topicBar: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(topics, id: \.id) { topic in
                    let active = selectedTopic.caseInsensitiveCompare(topic.id) == .orderedSame
                    Button {
                        selectedTopic = topic.id
                        query = topic.id
                        Task { await load() }
                    } label: {
                        Text(topic.label)
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(active ? Color.white : Color.primary)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background {
                                if active {
                                    Capsule().fill(Theme.accent)
                                } else {
                                    Capsule().fill(Theme.card)
                                }
                            }
                    }
                    .buttonStyle(.pressable(0.95))
                    .accessibilityAddTraits(active ? .isSelected : [])
                }
            }
            .padding(.horizontal)
        }
    }

    private var shows: [BrowseItem] {
        results.compactMap {
            if case let .browse(item) = $0 { return item }
            return nil
        }
    }

    private var episodes: [Song] {
        var seen = Set<String>()
        return results.compactMap { result -> Song? in
            let song: Song?
            switch result {
            case let .topTrack(s), let .track(s): song = s
            case .browse: song = nil
            }
            guard let song, seen.insert(song.videoId).inserted else { return nil }
            return song
        }
    }

    private var showsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(selectedTopic.isEmpty ? "Popular Shows" : "Shows")
                .font(.title2.bold())
                .padding(.horizontal)
                .accessibilityAddTraits(.isHeader)
            ScrollView(.horizontal, showsIndicators: false) {
                LazyHStack(alignment: .top, spacing: 12) {
                    ForEach(shows) { item in
                        Button { openRoute?(.of(browseId: item.browseId, title: item.title)) } label: {
                            ShelfCard(item: ShelfItem(
                                title: item.title,
                                subtitle: item.subtitle,
                                thumbnailUrl: item.thumbnailUrl,
                                videoId: nil,
                                browseId: item.browseId,
                                explicit: item.explicit
                            ))
                        }
                        .buttonStyle(.pressable)
                    }
                }
                .padding(.horizontal)
                .scrollTargetLayoutIfAvailable()
            }
            .pagingIfAvailable()
        }
    }

    private var episodesSection: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("Episodes")
                .font(.title2.bold())
                .padding(.horizontal)
                .accessibilityAddTraits(.isHeader)
            VStack(spacing: 0) {
                ForEach(Array(episodes.prefix(15).enumerated()), id: \.element.videoId) { idx, episode in
                    SongRow(song: episode, separator: idx < min(episodes.count, 15) - 1) {
                        player.play([episode])
                    }
                }
            }
            .padding(.horizontal)
        }
    }

    private func load() async {
        loading = true
        defer { loading = false }
        let searchTerm = selectedTopic.isEmpty ? "popular podcasts" : "\(selectedTopic) podcast"
        do {
            let fetched = try await MusicRepository.search(searchTerm)
            withAnimation(.easeOut(duration: 0.2)) {
                results = fetched
                error = nil
            }
        } catch {
            self.error = "Couldn't load Podcasts. \(error.localizedDescription)"
        }
    }
}
