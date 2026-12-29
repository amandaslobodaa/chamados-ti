package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.criarEntidadePrioridade
import projeto.api_chamados.criarNovaPrioridade
import projeto.api_chamados.criarPrioridadeView
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.PrioridadeMapper
import projeto.api_chamados.mapper.PrioridadeViewMapper
import projeto.api_chamados.repository.PrioridadeRepository
import projeto.api_chamados.services.PrioridadeService
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class PrioridadeServiceTest {
    @MockK
    private lateinit var repository: PrioridadeRepository

    @MockK
    private lateinit var prioridadeViewMapper: PrioridadeViewMapper

    @MockK
    private lateinit var prioridadeMapper: PrioridadeMapper

    @InjectMockKs
    private lateinit var service: PrioridadeService

    @Test
    fun `RF-06 cadastro de prioridades com prazos de SLA em horas`() {
        val dto = criarNovaPrioridade(horasPrimeiraResposta = 2, horasSolucao = 8)
        val entidadeMapeada = criarEntidadePrioridade(id = null)
        val entidadeSalva = criarEntidadePrioridade(id = 1)
        val viewEsperada = criarPrioridadeView(id = 1)

        every { repository.findByNome(dto.nome) } returns null
        every { prioridadeMapper.map(dto) } returns entidadeMapeada
        every { repository.save(entidadeMapeada) } returns entidadeSalva
        every { prioridadeViewMapper.map(entidadeSalva) } returns viewEsperada

        val resultado = service.cadastrarPrioridade(dto)

        assertEquals(viewEsperada, resultado)
        verify(exactly = 1) { repository.save(entidadeMapeada) }
    }

    @Test
    fun `deve lancar excecao quando a prioridade ja existe`() {
        val dto = criarNovaPrioridade(horasPrimeiraResposta = 2, horasSolucao = 14)
        val prioridadeExistente = criarEntidadePrioridade(id = 1)

        every { repository.findByNome(dto.nome) } returns prioridadeExistente

        val exception = assertThrows<RegraNegocioException> {
            service.cadastrarPrioridade(dto)
        }
        assertEquals("PRIORIDADE_DUPLICADA", exception.regra)
        assertEquals("Prioridade já existente", exception.message)
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `deve lancar excecao quando horas de solucao forem menores que horas primeira resposta`() {
        val dto = criarNovaPrioridade(horasPrimeiraResposta = 18, horasSolucao = 6)

        every { repository.findByNome(dto.nome) } returns null

        val exception = assertThrows<RegraNegocioException> {
            service.cadastrarPrioridade(dto)
        }

        assertEquals("SLA_INVALIDO", exception.regra)
        assertEquals("As horas de solução devem ser maiores que as horas da primeira resposta", exception.message)
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `deve lancar excecao quando horas de solucao forem iguais que horas primeira resposta`() {
        val dto = criarNovaPrioridade(horasPrimeiraResposta = 9, horasSolucao = 9)
        every { repository.findByNome(dto.nome) } returns null

        val exception = assertThrows<RegraNegocioException> {
            service.cadastrarPrioridade(dto)
        }

        assertEquals("SLA_INVALIDO", exception.regra)
        verify(exactly = 0) { repository.save(any()) }
    }
}


