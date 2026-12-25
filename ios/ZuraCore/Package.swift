// swift-tools-version:5.9
import PackageDescription

// The iOS app's logic that doesn't touch the screen or the speaker: the
// YouTube Music client, its page parsers, lyrics and the library on disk.
// Foundation only, so it builds and tests on Linux as well as on a Mac.
let package = Package(
    name: "ZuraCore",
    platforms: [.iOS(.v16), .macOS(.v13)],
    products: [
        .library(name: "ZuraCore", targets: ["ZuraCore"]),
    ],
    targets: [
        .target(name: "ZuraCore"),
        .testTarget(
            name: "ZuraCoreTests",
            dependencies: ["ZuraCore"],
            resources: [.copy("Fixtures")]
        ),
    ]
)
