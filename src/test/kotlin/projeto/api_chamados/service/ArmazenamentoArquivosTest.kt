package projeto.api_chamados.service

import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.io.TempDir
import org.springframework.mock.web.MockMultipartFile
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.services.ArmazenamentoArquivos
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@ExtendWith(MockKExtension::class)
class ArmazenamentoArquivosTest {
    @Test
    fun `salva o arquivo e carrega`(@TempDir pasta: Path){
        val armazenamento = ArmazenamentoArquivos(pasta.toString())
        val arquivo = MockMultipartFile("arquivo", "foto.png", "image/png", byteArrayOf(1,2,3))
        val nome = armazenamento.salvarArquivo(arquivo, "png")

        assertTrue(nome.endsWith(".png"))
        assertNotEquals("foto.png", nome)
        assertTrue(armazenamento.carregar(nome).exists())
    }

    @Test
    fun `nao carregar arquivo fora da pasta`(@TempDir pasta: Path){
        val armazenamento = ArmazenamentoArquivos(pasta.toString())

        assertThrows<RecursoNaoEncontradoException>{ armazenamento.carregar("../arquivo.txt")}
    }
}