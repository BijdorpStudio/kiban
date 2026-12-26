import Kiban

guard let iban = "NL91 ABNA 0417 1643 00".toIbanOrNull() else { fatalError("expected a valid IBAN") }
print("plain: \(iban.plain)")
print("pretty: \(iban.pretty)")
print("bankIdentifier: \(String(describing: iban.bankIdentifier))")
print("isSepa: \(iban.isSepa)")
print("isValidIban: \("not an iban".isValidIban())")
print("countries: \(CountryCodes.shared.knownCountryCodes.count)")
