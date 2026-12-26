/*
  Copyright 2026 Eugen Martynov

  Licensed under the Apache License, Version 2.0 (the "License");
  you may not use this file except in compliance with the License.
  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/
@file:JvmName("CharSequences")

package nl.bijdorpstudio.kiban

/** The [CharSequence] counterpart of [Iban.invoke]. */
@Throws(IbanParseException::class)
public operator fun Iban.Companion.invoke(input: CharSequence): Iban = invoke(input.toString())

/** The [CharSequence] counterpart of [Iban.parse]. */
@Throws(IbanParseException::class)
public fun Iban.Companion.parse(input: CharSequence): Iban = parse(input.toString())

/** The [CharSequence] counterpart of [Iban.compose]. */
@Throws(IbanParseException::class)
public fun Iban.Companion.compose(countryCode: CharSequence, bban: CharSequence): Iban =
    compose(countryCode.toString(), bban.toString())

/** The [CharSequence] counterpart of [Modulo97.checksum]. */
public fun Modulo97.checksum(input: CharSequence): Int = checksum(input.toString())

/** The [CharSequence] counterpart of [Modulo97.calculateCheckDigits]. */
public fun Modulo97.calculateCheckDigits(input: CharSequence): Int =
    calculateCheckDigits(input.toString())

/** The [CharSequence] counterpart of [Modulo97.calculateCheckDigits]. */
public fun Modulo97.calculateCheckDigits(countryCode: CharSequence, bban: CharSequence): Int =
    calculateCheckDigits(countryCode.toString(), bban.toString())

/** The [CharSequence] counterpart of [Modulo97.verifyCheckDigits]. */
public fun Modulo97.verifyCheckDigits(input: CharSequence): Boolean =
    verifyCheckDigits(input.toString())

/** The [CharSequence] counterpart of [CountryCodes.ibanLength]. */
public fun CountryCodes.ibanLength(countryCode: CharSequence): Int? =
    ibanLength(countryCode.toString())

/** The [CharSequence] counterpart of [CountryCodes.isSepaCountry]. */
public fun CountryCodes.isSepaCountry(countryCode: CharSequence): Boolean =
    isSepaCountry(countryCode.toString())

/** The [CharSequence] counterpart of [CountryCodes.isInSwiftRegistry]. */
public fun CountryCodes.isInSwiftRegistry(countryCode: CharSequence): Boolean =
    isInSwiftRegistry(countryCode.toString())

/** The [CharSequence] counterpart of [CountryCodes.isKnownCountryCode]. */
public fun CountryCodes.isKnownCountryCode(countryCode: CharSequence): Boolean =
    isKnownCountryCode(countryCode.toString())
