package com.vesper.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ExtensionMetadataTest {
    @Test
    fun acceptsDeclarativeProviderMetadata() {
        val metadata = ExtensionMetadata(
            id = "studio.sample-provider",
            displayName = "Sample Provider",
            author = "Vesper Labs",
            versionName = "1.0.0",
            versionCode = 1,
            description = "A metadata-only authorized provider entry.",
            minimumAppVersion = "1.0",
            declaredPermissions = setOf(ExtensionPermission.READ_CATALOG),
        )

        assertEquals("studio.sample-provider", metadata.id)
        assertEquals(setOf(ExtensionPermission.READ_CATALOG), metadata.declaredPermissions)
    }

    @Test
    fun rejectsInvalidExtensionIdentifiers() {
        assertThrows(IllegalArgumentException::class.java) {
            ExtensionMetadata(
                id = "../downloaded-code",
                displayName = "Unsafe ID",
                author = "Test",
                versionName = "1.0",
                versionCode = 1,
                description = "Metadata only.",
                minimumAppVersion = "1.0",
                declaredPermissions = emptySet(),
            )
        }
    }
}
