package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.security.crypto.password.PasswordEncoder
import projeto.api_chamados.*
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.UsuarioMapper
import projeto.api_chamados.mapper.UsuarioViewMapper
import projeto.api_chamados.model.Perfil
import projeto.api_chamados.repository.ChamadoRepository
import projeto.api_chamados.repository.SetorRepository
import projeto.api_chamados.repository.UsuarioRepository
import projeto.api_chamados.services.UsuarioService
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@ExtendWith(MockKExtension::class)
class UsuarioServiceTest {

    @MockK
    private lateinit var usuarioRepository: UsuarioRepository

    @MockK
    private lateinit var chamadoRepository: ChamadoRepository

    @MockK
    private lateinit var setorRepository: SetorRepository

    @MockK
    private lateinit var usuarioViewMapper: UsuarioViewMapper

    @MockK
    private lateinit var usuarioMapper: UsuarioMapper

    @MockK
    private lateinit var passwordEncoder: PasswordEncoder

    @InjectMockKs
    private lateinit var service: UsuarioService

    @Test
    fun `RF-03 cadastro de usuarios`() {
        val setor = criarEntidadeSetor(setorId = 1)
        val dto = criarNovoUsuario(nome = "Tecnico", setor = 1)
        val senhaHash = "hash123456"
        val entidadeMapeada = criarEntidadeUsuario(usuarioId = 2, nome = dto.nome, senha = senhaHash, setor = setor)
        val entidadeSalva = criarEntidadeUsuario(usuarioId = 1, nome = dto.nome, senha = senhaHash, setor = setor)
        val viewEsperada = criarUsuarioView(usuarioId = 1, nome = dto.nome)

        every { usuarioRepository.findByEmail(dto.email) } returns null
        every { setorRepository.findById(dto.setor) } returns Optional.of(setor)
        every { passwordEncoder.encode(dto.senha) } returns senhaHash
        every { usuarioMapper.map(dto, setor, senhaHash) } returns entidadeMapeada
        every { usuarioRepository.save(entidadeMapeada) } returns entidadeSalva
        every { usuarioViewMapper.map(entidadeSalva) } returns viewEsperada

        val resultado = service.cadastrarUsuario(dto)

        assertEquals(viewEsperada, resultado)
        verify(exactly = 1) { usuarioRepository.save(entidadeMapeada) }
    }

    @Test
    fun `RN-021 tecnico com chamados em andamento nao pode ser inativado`() {
        val setor = criarEntidadeSetor(setorId = 3)
        val tecnico = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.TECNICO)
        val dto = criarAtualizarUsuario(email = tecnico.email, perfil = tecnico.perfil, setor = 3, ativo = false)

        every { usuarioRepository.findById(3) } returns Optional.of(tecnico)
        every { usuarioRepository.findByEmail(dto.email) } returns tecnico
        every { setorRepository.findById(3) } returns Optional.of(setor)
        every { chamadoRepository.countByResponsavelAndStatusIn(tecnico, any()) } returns 2

        val erro = assertThrows<RegraNegocioException> {
            service.atualizarUsuario(3, dto)
        }

        assertEquals("RN-021", erro.regra)
        assertTrue(tecnico.ativo)
        verify(exactly = 0) { usuarioRepository.save(any()) }
    }

    @Test
    fun `RN-021 tecnico sem chamados em andamento pode ser inativado`(){
        val setor = criarEntidadeSetor(setorId = 9)
        val tecnico = criarEntidadeUsuario(usuarioId = 18, perfil = Perfil.TECNICO)
        val dto = criarAtualizarUsuario(email = tecnico.email, perfil = tecnico.perfil, setor = 9, ativo = false)

    }

    @Test
    fun `deve lancar excecao quando o usuario ja existe`() {
        val dto = criarNovoUsuario(nome = "Tecnico", email = "tecnico@email.com", setor = 1)
        val usuarioExistente =
            criarEntidadeUsuario(nome = "Tecnico", email = "tecnico@email.com", setor = criarEntidadeSetor(setorId = 1))

        every { usuarioRepository.findByEmail(dto.email) } returns usuarioExistente

        val exception = assertThrows<RegraNegocioException> {
            service.cadastrarUsuario(dto)
        }

        assertEquals("USUARIO_DUPLICADO", exception.regra)
        assertEquals("Usuário já existente", exception.message)
        verify(exactly = 0) { usuarioRepository.save(any()) }
    }

    @Test
    fun `deve lancar excecao quando o setor nao for encontrado`() {
        val dto = criarNovoUsuario(nome = "Solicitante", email = "solicitante@email.com", setor = 102)

        every { usuarioRepository.findByEmail(dto.email) } returns null
        every { setorRepository.findById(dto.setor) } returns Optional.empty()

        val exception = assertThrows<RecursoNaoEncontradoException> {
            service.cadastrarUsuario(dto)
        }

        assertEquals("Setor não encontrado", exception.message)
        verify(exactly = 0) { passwordEncoder.encode(any()) }
        verify(exactly = 0) { usuarioRepository.save(any()) }
    }

}