package deckers.thibault.aves.metadata

import deckers.thibault.aves.model.ContentAddress

enum class C2paValidity {
    UNKNOWN, INVALID, VALID, TRUSTED
}

object C2paHelper {
    fun getValidity(@Suppress("unused") contentAddress: ContentAddress): C2paValidity = C2paValidity.UNKNOWN

    fun getManifestJson(@Suppress("unused") contentAddress: ContentAddress): String? = null

    fun openResource(@Suppress("unused") contentAddress: ContentAddress, @Suppress("unused") uri: String): ByteArray? = null
}
