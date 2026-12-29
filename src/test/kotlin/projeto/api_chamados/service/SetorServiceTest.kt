package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.criarEntidadeSetor
import projeto.api_chamados.criarEntidadeUsuario
import projeto.api_chamados.criarNovoSetor
import projeto.api_chamados.criarSetorView
import projeto.api_chamados.dto.NovoSetor
import projeto.api_chamados.dto.SetorView
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.SetorMapper
import projeto.api_chamados.mapper.SetorViewMapper
import projeto.api_chamados.repository.SetorRepository
import projeto.api_chamados.services.SetorService
import kotlin.test.Test
import kotlin.test.assertEquals

@ExtendWith(MockKExtension::class)
class SetorServiceTest {

    @MockK
    private lateinit var setorRepository: SetorRepository

    @MockK
    private lateinit var setorViewMapper: SetorViewMapper

    @MockK
    private lateinit var setorMapper: SetorMapper

    @InjectMockKs
    private lateinit var service: SetorService

    @Test
    fun `RF-04 cadastro de setores`(){
        val dto = criarNovoSetor(nome = "TI", ativo = true)
        val entidadeMapeada = criarEntidadeSetor(setorId = 1, nome = "TI", ativo = true)
        val entidadeSalva = criarEntidadeSetor(setorId = 2)
        val viewEsperada = criarSetorView(setorId = 2)

        every { setorRepository.findByNome(dto.nome)} returns null
        every { setorMapper.map(dto) } returns entidadeMapeada
        every { setorRepository.save(entidadeMapeada)} returns entidadeSalva
        every { setorViewMapper.map(entidadeSalva) } returns viewEsperada

        val resultado = service.adicionarSetor(dto)

        assertEquals(viewEsperada, resultado)
        verify(exactly = 1) { setorRepository.save(entidadeMapeada)  }
    }

    @Test
    fun `deve lancar excecao quando o setor ja existe`(){
        val dto = criarNovoSetor(nome = "TI", ativo = true)
        val setorExistente = criarEntidadeSetor(setorId = 1, nome = "TI")

        every { setorRepository.findByNome(dto.nome) } returns setorExistente

        val exception = assertThrows<RegraNegocioException> {
            service.adicionarSetor(dto)
        }
        assertEquals("SETOR_DUPLICADO", exception.regra)
        assertEquals("Setor já existente", exception.message)
        verify(exactly = 0) { setorRepository.save(any()) }
    }
}