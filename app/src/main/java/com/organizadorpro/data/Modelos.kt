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
)

enum class ModoTema(val rotulo: String) { SISTEMA("Sistema"), CLARO("Claro"), ESCURO("Escuro") }

/** Tons de uma cor em um tema: botão, texto no botão, suave e texto no suave (ARGB). */
class Tom(val botao: Long, val noBotao: Long, val suave: Long, val noSuave: Long)

/** Cada destaque tem dois tons por tema: o botão (primary) e o suave (primaryContainer), com texto próprio em cada um. */
enum class CorDestaque(val rotulo: String, val claro: Tom, val escuro: Tom) {
    /** Android 12+: cor do papel de parede; os valores são só reserva. */
    AUTOMATICA("Automática", Tom(0xFF50545E, 0xFFFFFFFF, 0xFFE3E5E8, 0xFF1B1C1E), Tom(0xFFC2C5CB, 0xFF1B1C1E, 0xFF3D4148, 0xFFE3E5E8)),
    AZUL("Azul", Tom(0xFF1D56A5, 0xFFFFFFFF, 0xFFD1E2FA, 0xFF0B203D), Tom(0xFF9DC0F1, 0xFF0C1C31, 0xFF243D60, 0xFFD6E3F5)),
    AZUL_ACO("Azul-aço", Tom(0xFF3F6383, 0xFFFFFFFF, 0xFFDEE6ED, 0xFF0B253D), Tom(0xFFB0C8DD, 0xFF0C2031, 0xFF344351, 0xFFD6E7F5)),
    VERDE("Verde", Tom(0xFF257E5E, 0xFFFFFFFF, 0xFFE0F0EA, 0xFF0B3D2A), Tom(0xFF80C6B1, 0xFF0C3126, 0xFF283E37, 0xFFD6F5EC)),
    TURQUESA("Turquesa", Tom(0xFF2D7670, 0xFFFFFFFF, 0xFFDCEAE9, 0xFF0B3D39), Tom(0xFF81CFC9, 0xFF0C312E, 0xFF2A4644, 0xFFD6F5F2)),
    LARANJA("Laranja", Tom(0xFF946E4C, 0xFFFFFFFF, 0xFFF0EAE5, 0xFF3D220B), Tom(0xFFF1C09D, 0xFF311C0C, 0xFF603D24, 0xFFF5E3D6)),
    CINZA("Cinza", Tom(0xFF50545E, 0xFFFFFFFF, 0xFFE3E5E8, 0xFF0B1B3D), Tom(0xFFC2C5CB, 0xFF0C1831, 0xFF3D4148, 0xFFD6E0F5)),
}

/** Fundo do tema escuro; [cor] é o ARGB. */
enum class FundoEscuro(val rotulo: String, val cor: Long) {
    PRETO("Preto", 0xFF000000), PETROLEO("Petróleo", 0xFF22272B), MARINHO("Marinho", 0xFF171A26),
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
