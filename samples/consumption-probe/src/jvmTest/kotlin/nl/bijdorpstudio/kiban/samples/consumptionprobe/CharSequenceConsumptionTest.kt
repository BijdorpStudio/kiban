package nl.bijdorpstudio.kiban.samples.consumptionprobe

import kotlin.test.Test
import kotlin.test.assertEquals
import nl.bijdorpstudio.kiban.Iban
import nl.bijdorpstudio.kiban.invoke

/** The JVM artifact carries the `CharSequence` overloads, and importing `invoke` selects them. */
class CharSequenceConsumptionTest {
    @Test
    fun charSequenceOverloadResolves() {
        assertEquals(Iban("NL91ABNA0417164300"), Iban(StringBuilder("NL91 ABNA 0417 1643 00")))
    }
}
