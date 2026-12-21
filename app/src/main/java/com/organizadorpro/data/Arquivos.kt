// Operações de arquivo usadas pelo app inteiro: nome livre e mover com conferência.
package com.organizadorpro.data

import java.io.File

/** "foto.jpg" vira "foto (1).jpg" se já existir. */
fun nomeLivre(f: File): File {
    if (!f.exists()) return f
    val base = f.nameWithoutExtension
    val ext = f.extension.let { if (it.isEmpty()) "" else ".$it" }
    return generateSequence(1) { it + 1 }.map { File(f.parentFile, "$base ($it)$ext") }.first { !it.exists() }
}

/** Move o arquivo. Entre armazenamentos diferentes, copia, confere o tamanho e só então apaga o original. */
fun moverArquivo(de: File, para: File): Boolean {
    if (para.exists()) return false
    if (de.renameTo(para)) return true
    val copiou = runCatching { de.copyTo(para); para.length() == de.length() }.getOrDefault(false)
    if (copiou) {
        para.setLastModified(de.lastModified())
        if (de.delete()) return true
    }
    // O original continua no lugar: a cópia, inteira ou pela metade, não pode sobrar.
    if (de.exists()) para.delete()
    return false
}
