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

/** Cor de destaque: só a cor de origem; os tons saem do Material 3 (`TonsMaterial.kt`). */
enum class CorDestaque(val rotulo: String, val origem: Long) {
    /** Android 12+: cor do papel de parede; o valor é só reserva. */
    AUTOMATICA("Automática", 0xFF50545E),
    AZUL_ACO("Azul-aço", 0xFF3F6383),
    INDIGO("Índigo", 0xFF5C6BC0),
    TURQUESA("Turquesa", 0xFF1F8F85),
    VERDE("Verde", 0xFF257E5E),
    SALVIA("Sálvia", 0xFF6B8F71),
    MARROM("Marrom", 0xFF8C6446),
    CINZA("Cinza", 0xFF50545E),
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
    corDestaque = CorDestaque.AZUL_ACO,
)
