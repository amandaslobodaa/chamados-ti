package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.criarCategoriaView
import projeto.api_chamados.criarEntidadeCategoria
import projeto.api_chamados.criarEntidadePrioridade
import projeto.api_chamados.criarNovaCategoria
import projeto.api_chamados.criarPrioridadeView
import projeto.api_chamados.dto.NovaCategoria
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.CategoriaMapper
import projeto.api_chamados.mapper.CategoriaViewMapper
import projeto.api_chamados.repository.CategoriaRepository
import projeto.api_chamados.repository.PrioridadeRepository
import projeto.api_chamados.services.CategoriaService
import java.util.*
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class CategoriaServiceTest {
    @MockK
    private lateinit var categoriaRepository: CategoriaRepository

    @MockK
    private lateinit var prioridadeRepository: PrioridadeRepository

    @MockK
    private lateinit var categoriaMapper: CategoriaMapper

    @MockK
    private lateinit var categoriaViewMapper: CategoriaViewMapper

    @InjectMockKs
    private lateinit var service: CategoriaService

    @Test
    fun `RF-05 cadastro de categorias com prioridade padrao`() {
        val prioridade = criarEntidadePrioridade(id = 2)
        val dto = NovaCategoria(nome = "Sistema SIGH", prioridadePadraoId = 2, ativo = true)
        val entidadeMapeada =
            criarEntidadeCategoria(categoriaId = 1, nome = "Sistema SIGH", prioridadePadrao = prioridade)
        val entidadeSalva =
            criarEntidadeCategoria(categoriaId = 5, nome = "Sistema SIGH", prioridadePadrao = prioridade)
        val viewEsperada = criarCategoriaView(
            categoriaId = 5, nome = "Sistema SIGH", prioridadePadrao = criarPrioridadeView(id = 2)
        )

        every { categoriaRepository.findByNome("Sistema SIGH") } returns null
        every { prioridadeRepository.findById(2) } returns Optional.of(prioridade)
        every { categoriaMapper.map(dto, prioridade) } returns entidadeMapeada
        every { categoriaRepository.save(entidadeMapeada) } returns entidadeSalva
        every { categoriaViewMapper.map(entidadeSalva) } returns viewEsperada

        val resultado = service.cadastrarCategoria(dto)

        assertEquals(viewEsperada, resultado)
        verify(exactly = 1) { categoriaRepository.save(entidadeMapeada) }
    }

    @Test
    fun `deve lancar excecao quando a categoria ja existe`() {
        val dto = criarNovaCategoria(nome = "Sistema SIGH", prioridadePadraoId = 2)
        val categoriaExistente =
            criarEntidadeCategoria(nome = "Sistema SIGH", prioridadePadrao = criarEntidadePrioridade(id = 2))

        every { categoriaRepository.findByNome(dto.nome) } returns categoriaExistente

        val exception = assertThrows<RegraNegocioException> {
            service.cadastrarCategoria(dto)
        }

        assertEquals("CATEGORIA_DUPLICADA", exception.regra)
        assertEquals("Categoria já existente", exception.message)
        verify(exactly = 0) { categoriaRepository.save(any()) }
    }

    @Test
    fun `deve lancar excecao quando a prioridade nao for encontrada`() {
        val dto = criarNovaCategoria(nome = "Acesso e senha", prioridadePadraoId = 80)

        every { categoriaRepository.findByNome(dto.nome) } returns null
        every { prioridadeRepository.findById(dto.prioridadePadraoId!!) } returns Optional.empty()

        val exception = assertThrows<RecursoNaoEncontradoException> {
            service.cadastrarCategoria(dto)
        }

        assertEquals("Prioridade não encontrada", exception.message)
        verify(exactly = 0) { categoriaRepository.save(any()) }
    }
}