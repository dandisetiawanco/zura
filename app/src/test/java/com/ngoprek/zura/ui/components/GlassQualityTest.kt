package com.ngoprek.zura.ui.components
import org.junit.Test

class GlassQualityTest {
    @Test fun roleOpacityAndDepth() {
        for (role in GlassRole.entries) {
            check(role.depth in 1..28 && role.blur in 1..18)
            check(role.filmAlpha(1f, false) == role.opacity)
            for (step in 0..100) {
                val alpha = step / 100f
                val clear = role.filmAlpha(alpha, false)
                val dense = role.filmAlpha(alpha, true)
                check(clear in 0f..1f && dense in clear..1f)
            }
        }
    }

    @Test fun capabilitiesAndPreferences() {
        verifyRenderers()
    }
}

private fun verifyRenderers() {
    var count = 0
    for (api in 26..37)
        for (gpu in listOf(true,false)) for (reduce in listOf(true,false)) for (lens in listOf(true,false)) {
            val actual = renderer(api,gpu,reduce,lens)
            val sample = gpu && api >= 31 && !reduce
            check((actual != GlassRenderer.SOLID) == sample)
            check((actual == GlassRenderer.LENS) == (sample && lens && api >= 33))
            count++
        }
    check(count == 96)
}
