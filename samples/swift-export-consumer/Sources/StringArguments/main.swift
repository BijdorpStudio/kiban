import Kiban

// These parameters are CharSequence in Kotlin.
print(try Iban.Companion.shared.parse(input: "NL91ABNA0417164300").plain)
print(CountryCodes.shared.isSepaCountry(countryCode: "NL"))
print(Modulo97.shared.verifyCheckDigits(input: "NL91ABNA0417164300"))
