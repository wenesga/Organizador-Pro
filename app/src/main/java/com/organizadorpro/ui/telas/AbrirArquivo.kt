// Abre um arquivo tocado na lista: foto e vídeo no Mosaico, o resto no aplicativo do sistema.
package com.organizadorpro.ui.telas

import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.FileProvider
import com.organizadorpro.data.ArquivoMovido
import java.io.File

private const val PACOTE_DO_MOSAICO = "com.wenes.abrirfoto"

/** Foto e vídeo vão direto para o Mosaico. Sem ele instalado, e nos outros tipos, vale o seletor do sistema ("Sempre / Só uma vez"). */
internal fun abrirArquivo(contexto: Context, a: ArquivoMovido) {
    val f = File(a.pasta, a.nome)
    if (!f.isFile) {
        Toast.makeText(contexto, "Arquivo não encontrado", Toast.LENGTH_SHORT).show()
        return
    }
    val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", f)
    val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.extension.lowercase()) ?: "*/*"
    val intent = Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    val midia = mime.startsWith("image/") || mime.startsWith("video/")
    if (midia && runCatching { contexto.startActivity(Intent(intent).setPackage(PACOTE_DO_MOSAICO)) }.isSuccess) return
    runCatching { contexto.startActivity(intent) }
        .onFailure { Toast.makeText(contexto, "Nenhum app abre este arquivo", Toast.LENGTH_SHORT).show() }
}
