package com.opentune.ui.components
import org.junit.Test

class GlassQualityTest {
    @Test fun capabilitiesAndPreferences() {
        verifyRenderers()
    }
}

private fun verifyRenderers() {
    var count = 0
    for (api in 26..37) for (quality in GlassQuality.entries)
        for (gpu in listOf(true,false)) for (reduce in listOf(true,false)) for (lens in listOf(true,false)) {
            val actual = quality.renderer(api,gpu,reduce,lens)
            val sample = gpu && api >= 31 && !reduce && quality != GlassQuality.PERFORMANCE
            check((actual != GlassRenderer.SOLID) == sample)
            check((actual == GlassRenderer.LENS) == (sample && lens && api >= 33))
            count++
        }
    check(count == 288)
}
