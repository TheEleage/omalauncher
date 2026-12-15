package dev.omalauncher.linux

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RootfsSignatureTest {
    @Test fun invalidKeyAndSignatureFailClosed() {
        val file = File.createTempFile("rootfs-test", ".tar.gz")
        try {
            file.writeText("untrusted image")
            assertTrue(runCatching { RootfsSignature.verifyBytes(file, byteArrayOf(1, 2), byteArrayOf(3, 4)) {} }.isFailure)
        } finally {
            file.delete()
        }
    }
}
