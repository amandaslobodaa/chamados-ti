package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.*
import projeto.api_chamados.dto.UsuarioDetalhesView
import projeto.api_chamados.mapper.*
import projeto.api_chamados.model.Categoria
import projeto.api_chamados.model.Perfil
import projeto.api_chamados.model.Prioridade
import projeto.api_chamados.model.SequenciaChamado
import projeto.api_chamados.model.Usuario
import projeto.api_chamados.repository.*
import projeto.api_chamados.services.ArmazenamentoArquivos
import projeto.api_chamados.services.ChamadoService
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.*
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class ChamadoServiceTest {

    @MockK
    private lateinit var chamadoRepository: ChamadoRepository

    @MockK
    private lateinit var sequenciaRepository: SequenciaChamadoRepository

    @MockK
    private lateinit var categoriaRepository: CategoriaRepository

    @MockK
    private lateinit var usuarioRepository: UsuarioRepository

    @MockK
    private lateinit var historicoRepository: ChamadoHistoricoRepository

    @MockK
    private lateinit var comentarioRepository: ChamadoComentarioRepository

    @MockK
    private lateinit var prioridadeRepository: PrioridadeRepository

    @MockK
    private lateinit var pausaRepository: ChamadoPausaRepository

    @MockK
    private lateinit var chamadoMapper: ChamadoMapper

    @MockK
    private lateinit var chamadoViewMapper: ChamadoViewMapper

    @MockK
    private lateinit var chamadoDetalhesViewMapper: ChamadoDetalhesViewMapper

    @MockK
    private lateinit var comentarioViewMapper: ChamadoComentarioViewMapper

    @MockK
    private lateinit var historicoViewMapper: ChamadoHistoricoViewMapper

    @MockK
    private lateinit var anexoRepository: ChamadoAnexoRepository

    @MockK
    private lateinit var anexoViewMapper: ChamadoAnexoViewMapper

    @MockK
    private lateinit var armazenamento: ArmazenamentoArquivos

    @InjectMockKs
    private lateinit var service: ChamadoService

    private val anoAtual = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).year

    private val numeroSlot = slot<String>()
    private val prioridadeSlot = slot<Prioridade>()
    private val solicitanteSlot = slot<Usuario>()
    private val registradoPorSlot = slot<Usuario>()
    private val abertoEmSlot = slot<OffsetDateTime>()
    private val prazoPrimeiraRespostaSlot = slot<OffsetDateTime>()
    private val prazoSolucaoSlot = slot<OffsetDateTime>()

    private fun inicioAbertura(
        usuarioLogado: Usuario, categoria: Categoria,
        sequencia: SequenciaChamado = SequenciaChamado(ano = anoAtual, ultimoNumero = 81)
    ) {
        val chamadoSalvo = criarEntidadeChamado(categoria = categoria)
        every { usuarioRepository.findByEmail(usuarioLogado.email) } returns usuarioLogado
        every { categoriaRepository.findById(categoria.categoriaId) } returns Optional.of(categoria)
        every { sequenciaRepository.buscar(anoAtual) } returns sequencia
        every {
            chamadoMapper.map(
                any(), capture(numeroSlot), any(),
                capture(prioridadeSlot), capture(solicitanteSlot),
                capture(registradoPorSlot), capture(abertoEmSlot),
                capture(prazoPrimeiraRespostaSlot), capture(prazoSolucaoSlot)
            )
        } returns chamadoSalvo
        every { chamadoRepository.save(chamadoSalvo) } returns chamadoSalvo
        every { chamadoViewMapper.map(chamadoSalvo) } returns criarChamadoView()
    }

    @Test
    fun `deve abrir um chamado`() {
        val setor = criarEntidadeSetor()
        val tecnicoLogado = criarEntidadeUsuario(
            usuarioId = 1,
            nome = "Tecnico",
            email = "tecnico@email.com",
            perfil = Perfil.TECNICO,
            setor = setor
        )
        val solicitante = criarEntidadeUsuario(
            usuarioId = 2,
            nome = "Solicitante",
            email = "solicitante@email.com",
            perfil = Perfil.SOLICITANTE,
            setor = setor
        )
        val prioridade = criarEntidadePrioridade(horasPrimeiraResposta = 2, horasSolucao = 14)
        val categoria = criarEntidadeCategoria(categoriaId = 1, prioridadePadrao = prioridade)
        val dto = criarNovoChamado(categoriaId = 1, solicitanteId = 2)
        val anoAtual = OffsetDateTime.now(ZoneId.of("America/Sao_Paulo")).year
        val sequenciaExistente = SequenciaChamado(ano = anoAtual, ultimoNumero = 81)
        val numeroEsperado = "$anoAtual-00082"

        val entidadeMapeada = criarEntidadeChamado(
            numero = numeroEsperado,
            categoria = categoria,
            prioridade = prioridade,
            solicitante = solicitante,
            registradoPor = tecnicoLogado,
            responsavel = tecnicoLogado,
            prazoPrimeiraResposta = OffsetDateTime.now().plusHours(2),
            prazoSolucao = OffsetDateTime.now().plusHours(14)
        )

        val viewEsperada = criarChamadoView(
            numero = numeroEsperado, registradoPor = criarUsuarioView(usuarioId = 1),
            responsavel = UsuarioDetalhesView(
                usuarioId = 1, nome = "Tecnico", email = "tecnico@email.com",
                perfil = Perfil.TECNICO, setor = criarSetorView(), ativo = true, criadoEm = OffsetDateTime.now()
            )
        )

        every { usuarioRepository.findByEmail(tecnicoLogado.email) } returns tecnicoLogado
        every { usuarioRepository.findById(2) } returns Optional.of(solicitante)
        every { categoriaRepository.findById(1) } returns Optional.of(categoria)
        every { sequenciaRepository.buscar(anoAtual) } returns sequenciaExistente

        val resultado = service.abrirChamado(dto, emailLogado = "tecnico@email.com")

        assertEquals(viewEsperada, resultado)
        verify(exactly = 1) { chamadoRepository.save(entidadeMapeada) }
    }

}