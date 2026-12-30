package deckers.thibault.aves.utils

import deckers.thibault.aves.utils.MimeTypes.JPEG
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MimeTypesTest {
    @Test
    fun jfifIsNormalizedToJpeg() {
        assertEquals(JPEG, MimeTypes.normalize("IMAGE/JFIF"))
        assertEquals(JPEG, MimeTypes.mimeTypeForKnownExtension(".jfif"))
        assertEquals(JPEG, MimeTypes.mimeTypeForKnownExtension("JFIF"))
    }
}
