package com.vesper.app.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackRequestTest {
    @Test
    fun bundledSampleResolvesToLocalAssetOnly() {
        val request = playbackRequestFor("local-sample")

        assertEquals("sample_audio.wav", request?.assetName)
        assertEquals("local-sample", request?.mediaId)
    }

    @Test
    fun unknownMediaDoesNotCreateAPlayableRequest() {
        assertNull(playbackRequestFor("fictional-catalog-card"))
    }
}
