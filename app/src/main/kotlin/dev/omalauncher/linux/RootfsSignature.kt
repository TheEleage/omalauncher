package dev.omalauncher.linux

import dev.omalauncher.net.openHttp
import dev.omalauncher.system.readUpTo
import org.bouncycastle.bcpg.HashAlgorithmTags
import org.bouncycastle.openpgp.PGPObjectFactory
import org.bouncycastle.openpgp.PGPPublicKeyRingCollection
import org.bouncycastle.openpgp.PGPSignature
import org.bouncycastle.openpgp.PGPSignatureList
import org.bouncycastle.openpgp.PGPUtil
import org.bouncycastle.openpgp.operator.bc.BcKeyFingerprintCalculator
import org.bouncycastle.openpgp.operator.bc.BcPGPContentVerifierBuilderProvider
import java.io.File
import java.io.IOException

internal object RootfsSignature {
    private const val FINGERPRINT = "68B3537F39A313B3E574D06777193F152BDBE6A6"
    private const val KEY_URL = "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0x" + FINGERPRINT
    private const val MAX_KEY = 262144
    private const val MAX_SIGNATURE = 16384

    private fun fetch(url: String, limit: Int): ByteArray {
        val c = openHttp(url).apply { instanceFollowRedirects = false }
        try {
            if (c.responseCode != 200) throw IOException("Signature material HTTP " + c.responseCode)
            return c.inputStream.use { it.readUpTo(limit + 1) }.also {
                require(it.isNotEmpty() && it.size <= limit) { "Invalid signature material size" }
            }
        } finally {
            c.disconnect()
        }
    }

    fun verify(archive: File, url: String, cancel: () -> Unit) {
        val sidecar = File(archive.path + ".sig")
        val signature = if (sidecar.isFile) sidecar.inputStream().use { it.readUpTo(MAX_SIGNATURE + 1) } else fetch(url + ".sig", MAX_SIGNATURE)
        require(signature.isNotEmpty() && signature.size <= MAX_SIGNATURE) { "Invalid detached signature size" }
        verifyBytes(archive, signature, fetch(KEY_URL, MAX_KEY), cancel)
    }

    internal fun verifyBytes(archive: File, signature: ByteArray, keyBytes: ByteArray, cancel: () -> Unit) {
        val calc = BcKeyFingerprintCalculator()
        val rings = PGPUtil.getDecoderStream(keyBytes.inputStream()).use { PGPPublicKeyRingCollection(it, calc) }
        val key = rings.keyRings.asSequence().map { it.publicKey }.singleOrNull {
            it.fingerprint.joinToString("") { b -> "%02X".format(b.toInt() and 255) } == FINGERPRINT
        } ?: throw IOException("Arch Linux ARM signing fingerprint does not match")
        require(!key.hasRevocation()) { "Signing key revoked" }
        val factory = PGPObjectFactory(PGPUtil.getDecoderStream(signature.inputStream()), calc)
        val signatures = factory.nextObject() as? PGPSignatureList ?: throw IOException("No detached OpenPGP signature")
        require(signatures.size() == 1) { "Expected exactly one detached signature" }
        val sig = signatures[0]
        require(sig.keyID == key.keyID && sig.signatureType == PGPSignature.BINARY_DOCUMENT) { "Unexpected signer or signature type" }
        require(sig.hashAlgorithm in setOf(HashAlgorithmTags.SHA256, HashAlgorithmTags.SHA384, HashAlgorithmTags.SHA512)) { "Weak signature hash" }
        sig.init(BcPGPContentVerifierBuilderProvider(), key)
        archive.inputStream().buffered().use { input ->
            val buffer = ByteArray(65536)
            while (true) {
                cancel()
                val n = input.read(buffer)
                if (n < 0) break
                sig.update(buffer, 0, n)
            }
        }
        require(sig.verify()) { "Invalid Arch Linux ARM signature" }
    }
}
