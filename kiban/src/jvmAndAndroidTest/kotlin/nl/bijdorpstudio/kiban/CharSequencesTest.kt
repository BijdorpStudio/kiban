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
package nl.bijdorpstudio.kiban

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import de.infix.testBalloon.framework.core.testSuite

/** Tests that each [CharSequence] overload agrees with the [String] function it forwards to. */
val CharSequencesTest by testSuite {
    val plain = "NL03ABNA0143267469"
    val spaced = "NL03 ABNA 0143 2674 69"
    val invalid = "NL91ABNA0417164301"

    test("Iban overloads should agree with their String counterparts") {
        assertThat(Iban(StringBuilder(spaced))).isEqualTo(Iban(spaced))
        assertThat(Iban.parse(StringBuilder(spaced))).isEqualTo(Iban(spaced))
        assertThat(Iban.compose(StringBuilder("NL"), StringBuilder(plain.drop(4))))
            .isEqualTo(Iban(plain))
    }

    test("Iban.compose should take a mix of String and CharSequence") {
        assertThat(Iban.compose("NL", StringBuilder(plain.drop(4)))).isEqualTo(Iban(plain))
    }

    test("Iban overloads should throw the same typed failure") {
        assertFailure { Iban(StringBuilder(invalid)) }
            .isInstanceOf<IbanParseException.WrongChecksum>()
        assertFailure { Iban.parse(StringBuilder(invalid)) }
            .isInstanceOf<IbanParseException.WrongChecksum>()
    }

    test("Modulo97 overloads should agree with their String counterparts") {
        val zeroed = "NL00ABNA0143267469"

        assertThat(Modulo97.checksum(StringBuilder(plain))).isEqualTo(Modulo97.checksum(plain))
        assertThat(Modulo97.verifyCheckDigits(StringBuilder(plain))).isEqualTo(true)
        assertThat(Modulo97.calculateCheckDigits(StringBuilder(zeroed))).isEqualTo(3)
        assertThat(Modulo97.calculateCheckDigits(StringBuilder("NL"), StringBuilder(plain.drop(4))))
            .isEqualTo(3)
    }

    test("CountryCodes overloads should agree with their String counterparts") {
        for (code in listOf("NL", "CR", "XX", "nl")) {
            val builder = StringBuilder(code)

            assertThat(CountryCodes.ibanLength(builder)).isEqualTo(CountryCodes.ibanLength(code))
            assertThat(CountryCodes.isSepaCountry(builder))
                .isEqualTo(CountryCodes.isSepaCountry(code))
            assertThat(CountryCodes.isInSwiftRegistry(builder))
                .isEqualTo(CountryCodes.isInSwiftRegistry(code))
            assertThat(CountryCodes.isKnownCountryCode(builder))
                .isEqualTo(CountryCodes.isKnownCountryCode(code))
        }
    }
}
