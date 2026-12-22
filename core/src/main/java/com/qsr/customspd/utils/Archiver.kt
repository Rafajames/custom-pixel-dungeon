package com.qsr.customspd.utils

import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.zip.ZipInputStream

object Archiver {

    /**
     * Extrai [array] (um .zip) dentro de [destDirectory].
     *
     * Entradas cujo caminho sairia da pasta de destino (ex.: "../../arquivo" ou caminhos
     * absolutos) são recusadas com [IOException] — proteção contra "Zip Slip", já que os
     * zips de mods vêm da internet.
     */
    @Throws(IOException::class)
    fun unzip(array: ByteArray, destDirectory: String) {
        val dest = File(destDirectory)
        if (!dest.exists()) dest.mkdirs()
        val destCanonical = dest.canonicalFile

        ZipInputStream(ByteArrayInputStream(array)).use { zip ->
            val buff = ByteArray(8192)
            while (true) {
                val entry = zip.nextEntry ?: break
                val target = safeTarget(destCanonical, entry.name)
                if (entry.isDirectory) {
                    target.mkdirs()
                    continue
                }
                target.parentFile?.let { if (!it.exists()) it.mkdirs() }
                BufferedOutputStream(FileOutputStream(target)).use { out ->
                    var l: Int
                    while (zip.read(buff).also { l = it } > 0) {
                        out.write(buff, 0, l)
                    }
                }
            }
        }
    }

    /** Resolve o caminho de uma entrada e garante que ele fica dentro de [destCanonical]. */
    @Throws(IOException::class)
    internal fun safeTarget(destCanonical: File, entryName: String): File {
        val target = File(destCanonical, entryName.replace('/', File.separatorChar)).canonicalFile
        val root = destCanonical.path + File.separator
        if (target.path != destCanonical.path && !target.path.startsWith(root)) {
            throw IOException("Zip entry outside of the destination folder: $entryName")
        }
        return target
    }
}
