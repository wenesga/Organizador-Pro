package com.organizadorpro.ui

import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Campo de texto de uma linha com o comportamento **nativo** do Android: o texto rola sozinho junto do cursor,
 * inclusive ao arrastar a alça do cursor para qualquer lado. O campo do Compose não faz isso (a pessoa tem que
 * arrastar o texto com o dedo). Como na Xiaomi, o texto já abre **todo selecionado**: digitar troca tudo; tocar
 * posiciona o cursor para só acrescentar.
 */
@Composable
fun CampoNativo(
    texto: String,
    aoMudar: (String) -> Unit,
    modifier: Modifier = Modifier,
    comErro: Boolean = false,
    /** Fim da parte que já abre selecionada (por exemplo, o nome sem a extensão). Negativo: seleciona tudo. */
    selecaoFim: Int = -1,
) {
    val dp = LocalDensity.current.density
    val corTexto = MaterialTheme.colorScheme.onSurface.toArgb()
    val corDestaque = MaterialTheme.colorScheme.primary.toArgb()
    val corContorno = (if (comErro) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary).toArgb()

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            EditText(ctx).apply {
                setSingleLine(true)
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                imeOptions = EditorInfo.IME_ACTION_DONE
                textSize = 16f
                setPadding((16 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt())
                setText(texto)
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
                    override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
                    override fun afterTextChanged(s: Editable?) { aoMudar(s?.toString().orEmpty()) }
                })
                // Depois de o campo estar na tela: pede o foco e seleciona tudo (antes disso o Android descarta a seleção).
                post {
                    requestFocus()
                    val fim = if (selecaoFim in 0..texto.length) selecaoFim else texto.length
                    setSelection(0, fim)
                    (ctx.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                        .showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
                    // De novo, depois que o foco e o teclado se acomodam: sem isso o Android pode descartar a seleção.
                    postDelayed({ if (selectionStart == selectionEnd) setSelection(0, if (selecaoFim in 0..texto.length) selecaoFim else texto.length) }, 200)
                }
            }
        },
        update = { v ->
            v.setTextColor(corTexto)
            v.highlightColor = (corDestaque and 0x00FFFFFF) or 0x55000000
            v.background = GradientDrawable().apply {
                cornerRadius = 12 * dp
                setStroke((2 * dp).toInt(), corContorno)
            }
            // Cursor e alças na cor de destaque.
            v.textCursorDrawable = GradientDrawable().apply {
                setColor(corDestaque)
                setSize((2 * dp).toInt(), (22 * dp).toInt())
            }
            v.textSelectHandle?.mutate()?.setTint(corDestaque)
            v.textSelectHandleLeft?.mutate()?.setTint(corDestaque)
            v.textSelectHandleRight?.mutate()?.setTint(corDestaque)
        },
    )
}
