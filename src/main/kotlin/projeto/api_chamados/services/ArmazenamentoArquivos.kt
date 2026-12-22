package projeto.api_chamados.services

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.UUID

@Component
class ArmazenamentoArquivos(
    @Value("\${anexos}")
    pasta: String,
) {
    private val raiz: Path = Paths.get(pasta).toAbsolutePath().normalize()

    init {
        Files.createDirectories(raiz)
    }

    fun salvarArquivo(arquivo: MultipartFile, extensao: String): String {
        val nome = "${UUID.randomUUID()}.$extensao"
        arquivo.inputStream.use { Files.copy(it, raiz.resolve(nome)) }
        return nome
    }

    fun carregar(nome: String): Resource {
        val caminho = raiz.resolve(nome).normalize()
        if (!caminho.startsWith(raiz) || !Files.exists(caminho)) {
            throw RecursoNaoEncontradoException("Arquivo não encontrado")
        }
        return UrlResource(caminho.toUri())
    }

    fun apagar(nome: String) {
        Files.deleteIfExists(raiz.resolve(nome).normalize())
    }
}