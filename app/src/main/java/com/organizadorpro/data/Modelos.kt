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

/** Tipos do tema vêm do módulo compartilhado `Tema-Padrao` (com.wenes.tema). */
typealias ModoTema = com.wenes.tema.ModoTema
typealias CorDestaque = com.wenes.tema.CorDestaque
typealias FundoEscuro = com.wenes.tema.FundoEscuro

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
