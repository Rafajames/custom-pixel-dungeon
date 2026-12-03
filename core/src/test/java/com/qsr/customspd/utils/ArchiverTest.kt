package com.qsr.customspd.utils

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class ArchiverTest {

    private lateinit var root: File
    private lateinit var dest: File

    @Before
    fun setUp() {
        root = Files.createTempDirectory("archiver").toFile()
        dest = File(root, "MODS")
    }

    @After
    fun tearDown() {
        root.deleteRecursively()
    }

    private fun zip(vararg entries: Pair<String, String?>): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { z ->
            for ((name, content) in entries) {
                z.putNextEntry(ZipEntry(name))
                if (content != null) z.write(content.toByteArray())
                z.closeEntry()
            }
        }
        return bytes.toByteArray()
    }

    @Test
    fun extractsNormalModLayout() {
        Archiver.unzip(
            zip(
                "MeuMod/" to null,
                "MeuMod/mod_info.json" to "{}",
                "MeuMod/sprites/hero.png" to "png",
            ),
            dest.absolutePath,
        )
        assertEquals("{}", File(dest, "MeuMod/mod_info.json").readText())
        assertEquals("png", File(dest, "MeuMod/sprites/hero.png").readText())
    }

    @Test
    fun rejectsPathTraversal() {
        try {
            Archiver.unzip(zip("../fora.txt" to "x"), dest.absolutePath)
            fail("zip com ../ deveria ser recusado")
        } catch (e: IOException) {
            // esperado
        }
        assertFalse(File(root, "fora.txt").exists())
    }

    @Test
    fun rejectsDeepTraversalInsideFolder() {
        try {
            Archiver.unzip(zip("MeuMod/../../fora.txt" to "x"), dest.absolutePath)
            fail("zip com ../../ deveria ser recusado")
        } catch (e: IOException) {
            // esperado
        }
        assertFalse(File(root, "fora.txt").exists())
    }

    @Test
    fun rejectsSiblingFolderWithSamePrefix() {
        // "MODS_TMP" começa com "MODS", mas é outra pasta
        try {
            Archiver.safeTarget(dest.canonicalFile, "../MODS_TMP/x.txt")
            fail("pasta irmã com o mesmo prefixo deveria ser recusada")
        } catch (e: IOException) {
            // esperado
        }
    }

    @Test
    fun allowsDotSegmentsThatStayInside() {
        val target = Archiver.safeTarget(dest.canonicalFile, "MeuMod/sub/../mod_info.json")
        assertTrue(target.path.endsWith("MeuMod" + File.separator + "mod_info.json"))
    }
}
