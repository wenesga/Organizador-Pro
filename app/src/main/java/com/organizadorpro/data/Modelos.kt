package com.organizadorpro.data

/** Uma categoria: os arquivos com estas extensões vão para a subpasta [nome]. */
data class Categoria(
    val id: String,
    val nome: String,
    val extensoes: List<String>,
    val icone: String,
    val cor: Int,
)

data class Configuracao(
    val categorias: List<Categoria>,
    val origens: List<String>,
    /** Vazio: cada pasta de origem recebe as próprias subpastas. */
    val destino: String,
    val automatico: Boolean,
    val hora: Int,
    val minuto: Int,
    val apagarVazias: Boolean,
    val notificar: Boolean,
    /** Também procura arquivos dentro das subpastas que não são categorias. */
    val incluirSubpastas: Boolean,
    val modoTema: ModoTema,
    val corDestaque: CorDestaque,
    val fundoEscuro: FundoEscuro = FundoEscuro.MARINHO,
    /** Cor de destaque cheia (padrão) ou suave, no estilo do Material 3. */
    val corCheia: Boolean = true,
    /** Destino de cada origem (ex.: mídia do WhatsApp para o Download); sem entrada, a própria pasta. O [destino] geral só existe em configurações antigas. */
    val destinosDasOrigens: Map<String, String> = emptyMap(),
    /** Tipos que cada origem organiza (ids das categorias e [ID_OUTROS]); sem entrada, todos. */
    val tiposDasOrigens: Map<String, List<String>> = emptyMap(),
) {
    /** Ids das categorias que [origem] organiza, ou null para todas. */
    fun tiposDe(origem: String): Set<String>? = tiposDasOrigens[origem]?.toSet()

    /** Pasta onde ficam as subpastas das categorias de [origem]. */
    fun destinoDe(origem: String): java.io.File = java.io.File(
        destinosDasOrigens[origem]?.takeIf { it.isNotBlank() } ?: destino.ifBlank { origem },
    )
}

enum class ModoTema(val rotulo: String) { SISTEMA("Sistema"), CLARO("Claro"), ESCURO("Escuro") }

/** Tons de uma cor em um tema: botão, texto no botão, suave e texto no suave (ARGB). */
class Tom(val botao: Long, val noBotao: Long, val suave: Long, val noSuave: Long)

/** Cor de destaque, as mesmas do Lê Pra Mim: cores cheias com texto branco; o suave sai da mesma cor. */
enum class CorDestaque(val rotulo: String, val claro: Tom, val escuro: Tom) {
    /** Android 12+: cor do papel de parede; os valores são só reserva. */
    AUTOMATICA("Automática", cheio(0xFF50545E, false), cheio(0xFF50545E, true)),
    AZUL("Azul", cheio(0xFF3D7FEF, false), cheio(0xFF2F6FEB, true)),
    INDIGO("Índigo", cheio(0xFF5C6BC0, false), cheio(0xFF5F66A6, true)),
    TURQUESA("Turquesa", cheio(0xFF1F8F85, false), cheio(0xFF1F8F85, true)),
    MARROM("Marrom", cheio(0xFF8C6446, false), cheio(0xFF8B7263, true)),
    VINHO("Vinho", cheio(0xFFA9445A, false), cheio(0xFFA9445A, true)),
    CINZA("Cinza", cheio(0xFF50545E, false), Tom(0xFFB4B7BD, 0xFF1B1C1F, mistura(0xFFB4B7BD, 0xFF0F0F0F, 0.70f), 0xFFE3E5E8)),
}

/** Cor cheia: botão na própria cor e texto branco; o suave é a cor misturada ao branco (claro) ou ao quase preto (escuro). */
private fun cheio(c: Long, escuro: Boolean): Tom =
    if (escuro) Tom(c, 0xFFFFFFFF, mistura(c, 0xFF0F0F0F, 0.60f), mistura(c, 0xFFFFFFFF, 0.80f))
    else Tom(c, 0xFFFFFFFF, mistura(c, 0xFFFFFFFF, 0.85f), mistura(c, 0xFF000000, 0.65f))

/** Mistura de duas cores ARGB: [t] = 0 dá [a], 1 dá [b]. */
private fun mistura(a: Long, b: Long, t: Float): Long {
    fun canal(x: Long, s: Int) = ((x shr s) and 0xFF).toFloat()
    fun m(s: Int) = (canal(a, s) + (canal(b, s) - canal(a, s)) * t).toLong().coerceIn(0, 255) shl s
    return 0xFF000000 or m(16) or m(8) or m(0)
}

/** Fundo do tema escuro; [cor] é o ARGB. */
enum class FundoEscuro(val rotulo: String, val cor: Long) {
    PRETO("Preto", 0xFF000000), ARDOSIA("Ardósia", 0xFF303642), MARINHO("Marinho", 0xFF171A26),
    VINHO("Vinho", 0xFF1A1113), GRAFITE("Grafite", 0xFF121416), VERDE("Verde", 0xFF0B1512), ROXO("Roxo", 0xFF14101D),
}

/** Arquivo movido na última organização: o nome que ficou e a pasta onde está. */
data class ArquivoMovido(val nome: String, val pasta: String)

data class ItemResultado(
    val categoria: String,
    val quantidade: Int,
    val bytes: Long,
    val arquivos: List<ArquivoMovido> = emptyList(),
)

/** Quantos nomes por categoria ficam guardados; o resto só entra na contagem. */
const val LIMITE_LISTA = 300

data class Resultado(val quando: Long, val itens: List<ItemResultado>) {
    val total: Int get() = itens.sumOf { it.quantidade }
    val bytes: Long get() = itens.sumOf { it.bytes }
}

const val NOME_OUTROS = "Outros"
/** Id de Outros nos tipos de cada origem (Outros não é uma categoria guardada). */
const val ID_OUTROS = "outros"

val PASTA_DOWNLOAD: String =
    android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS).absolutePath

fun categoriasPadrao(): List<Categoria> = listOf(
    Categoria("imagens", "Imagens", listOf("jpg", "jpeg", "png", "webp", "gif", "heic", "bmp", "psd", "raw", "arw"), "imagem", 0),
    Categoria("documentos", "Documentos", listOf("pdf", "doc", "docx", "odt", "rtf", "txt", "xls", "xlsx", "ods", "csv", "ppt", "pptx", "pps", "ppsx", "epub"), "documento", 1),
    Categoria("videos", "Vídeos", listOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "m4v", "mpg", "mpeg", "wmv", "ogv", "vob", "rmvb", "asf", "m2v"), "video", 2),
    Categoria("musicas", "Músicas", listOf("mp3", "m4a", "wav", "ogg", "flac", "aac", "opus"), "musica", 3),
    Categoria("aplicativos", "Aplicativos", listOf("apk", "apks", "xapk"), "aplicativo", 4),
    Categoria("compactados", "Compactados", listOf("zip", "rar", "7z", "gz", "bz2", "tar"), "compactado", 5),
    Categoria("legendas", "Legendas", listOf("srt", "sub", "sbv", "smi", "ssa", "ass", "vtt"), "legenda", 6),
    Categoria("torrents", "Torrents", listOf("torrent"), "torrent", 7),
)

fun configuracaoPadrao() = Configuracao(
    categorias = categoriasPadrao(),
    origens = listOf(PASTA_DOWNLOAD),
    destino = "",
    automatico = false,
    hora = 6,
    minuto = 0,
    apagarVazias = true,
    notificar = true,
    incluirSubpastas = false,
    modoTema = ModoTema.SISTEMA,
    corDestaque = CorDestaque.AZUL,
)
