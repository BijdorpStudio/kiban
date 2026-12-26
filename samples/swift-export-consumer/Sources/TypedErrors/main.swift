import Kiban

for input in ["NL91ABNA0417164301", "NL91ABNA04171643", "XX91ABNA0417164300", "", "not an iban"] {
    do {
        let iban = try input.toIban()
        fatalError("unexpected success: \(iban.plain)")
    } catch let error as IbanParseException {
        // No default case: this only compiles if the hierarchy is exhaustive in Swift.
        switch error.sealedType() {
        case let .malformed(type): print("malformed: \(type.value.kind.sealedType())")
        case let .unknownCountryCode(type): print("unknownCountryCode: \(type.value.countryCode)")
        case .wrongChecksum: print("wrongChecksum")
        case let .wrongLength(type):
            print("wrongLength: expected \(type.value.expectedLength), actual \(type.value.actualLength)")
        }
    } catch {
        fatalError("untyped error: \(error)")
    }
}
