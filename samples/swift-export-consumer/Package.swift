// swift-tools-version:5.9
import Foundation
import PackageDescription

let kibanURL = ProcessInfo.processInfo.environment["KIBAN_SWIFT_URL"]!
let kiban: Target.Dependency = .product(name: "KibanLibrary", package: "kiban-swift")

let package = Package(
    name: "swift-export-consumer",
    platforms: [.macOS("15.0")],
    dependencies: [.package(url: kibanURL, exact: "0.0.1")],
    targets: ["Basics", "TypedErrors", "Equality", "StringArguments"].map {
        .executableTarget(name: $0, dependencies: [kiban])
    }
)
