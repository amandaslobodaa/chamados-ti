package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.dto.NovaPrioridade
import projeto.api_chamados.dto.PrioridadeView
import projeto.api_chamados.mapper.PrioridadeMapper
import projeto.api_chamados.mapper.PrioridadeViewMapper
import projeto.api_chamados.model.Prioridade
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
    fun `deve cadastrar prioridade`() {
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
        verify (exactly = 1) { repository.save(entidadeMapeada)}
    }

    fun criarNovaPrioridade(
        nome: String = "Alta",
        ordem: Int = 3,
        horasPrimeiraResposta: Int = 3,
        horasSolucao: Int = 14,
        ativo: Boolean = true
    ) = NovaPrioridade(
        nome = nome,
        ordem = ordem,
        horasPrimeiraResposta = horasPrimeiraResposta,
        horasSolucao = horasSolucao,
        ativo = ativo
    )

    fun criarEntidadePrioridade(
        id: Long? = 1,
        nome: String = "Alta",
        ordem: Int = 1,
        horasPrimeiraResposta: Int = 2,
        horasSolucao: Int = 14,
        ativo: Boolean = true
    ) = Prioridade(
        prioridadeId = id!!,
        nome = nome,
        ordem = ordem,
        horasPrimeiraResposta = horasPrimeiraResposta,
        horasSolucao = horasSolucao,
        ativo = ativo
    )

    fun criarPrioridadeView(
        id: Long = 1,
        nome: String = "Alta",
        ordem: Int = 1,
        horasPrimeiraResposta: Int = 2,
        horasSolucao: Int = 14,
        ativo: Boolean = true
    ) = PrioridadeView(
        prioridadeId = id,
        nome = nome,
        ordem = ordem,
        horasPrimeiraResposta = horasPrimeiraResposta,
        horasSolucao = horasSolucao,
        ativo = ativo
    )
}


