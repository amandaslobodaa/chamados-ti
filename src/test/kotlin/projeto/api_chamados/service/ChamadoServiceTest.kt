package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.*
import projeto.api_chamados.dto.*
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.*
import projeto.api_chamados.model.*
import projeto.api_chamados.repository.*
import projeto.api_chamados.services.ArmazenamentoArquivos
import projeto.api_chamados.services.ChamadoService
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.*
import kotlin.test.Test
import kotlin.test.assertSame
import kotlin.test.assertTrue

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
    private val comentarioSlot = slot<ChamadoComentario>()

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

    private fun inicioAcao(usuario: Usuario, chamado: Chamado) {
        every { usuarioRepository.findByEmail(usuario.email) } returns usuario
        every { chamadoRepository.findById(chamado.chamadoId) } returns Optional.of(chamado)
        every { historicoRepository.save(any()) } answers { firstArg() }
        every { chamadoViewMapper.map(any()) } returns criarChamadoView()
    }

    private fun inicioComentario() {
        every { comentarioRepository.save(capture(comentarioSlot)) } answers { firstArg() }
        every { comentarioViewMapper.map(any()) } returns criarComentarioView()
    }

    private fun inicioResposta(solicitante: Usuario, chamado: Chamado, horasEmPausa: Long): ChamadoPausa {
        val pausa = ChamadoPausa(
            chamado = chamado,
            inicio = OffsetDateTime.now(ZoneOffset.UTC).minusHours(horasEmPausa),
            fim = null
        )
        inicioAcao(solicitante, chamado)
        inicioComentario()
        every { pausaRepository.findByChamadoAndFimIsNull(chamado) } returns pausa
        return pausa
    }

    @Test
    fun `RN-001 tecnico abre chamado em nome de um colaborador`() {
        val tecnico =
            criarEntidadeUsuario(usuarioId = 1, perfil = Perfil.TECNICO, setor = criarEntidadeSetor(nome = "TI"))
        val solicitante = criarEntidadeUsuario(
            usuarioId = 2,
            perfil = Perfil.SOLICITANTE,
            setor = criarEntidadeSetor(nome = "Financeiro")
        )
        val categoria =
            criarEntidadeCategoria(categoriaId = 1, nome = "Hardware", prioridadePadrao = criarEntidadePrioridade())
        inicioAbertura(tecnico, categoria)
        every { usuarioRepository.findById(2) } returns Optional.of(solicitante)
        val dto = criarNovoChamado(categoriaId = categoria.categoriaId, solicitanteId = 2)

        service.abrirChamado(dto, tecnico.email)

        assertSame(solicitante, solicitanteSlot.captured)
        assertSame(tecnico, registradoPorSlot.captured)
    }

    @Test
    fun `RN-001 solicitante abre chamado apenas para si mesmo`() {
        val solicitante = criarEntidadeUsuario(
            usuarioId = 2,
            perfil = Perfil.SOLICITANTE,
            setor = criarEntidadeSetor(nome = "Financeiro")
        )
        val categoria =
            criarEntidadeCategoria(categoriaId = 1, nome = "Hardware", prioridadePadrao = criarEntidadePrioridade())
        inicioAbertura(solicitante, categoria)
        val dto = criarNovoChamado(categoriaId = categoria.categoriaId, solicitanteId = 77)

        service.abrirChamado(dto, solicitante.email)

        assertSame(solicitante, solicitanteSlot.captured)
        assertSame(solicitante, registradoPorSlot.captured)
        verify(exactly = 0) { usuarioRepository.findById(any<Long>()) }
    }

    @Test
    fun `RN-002 numero do chamado e sequencial por ano e reinicia 1 a cada ano`() {
        val solicitante = criarEntidadeUsuario(
            usuarioId = 5,
            perfil = Perfil.SOLICITANTE,
            setor = criarEntidadeSetor(nome = "Logistica")
        )
        val categoria =
            criarEntidadeCategoria(categoriaId = 1, nome = "Hardware", prioridadePadrao = criarEntidadePrioridade())
        val sequencia = SequenciaChamado(ano = anoAtual, ultimoNumero = 81)
        inicioAbertura(solicitante, categoria, sequencia)

        service.abrirChamado(criarNovoChamado(categoriaId = categoria.categoriaId), solicitante.email)

        assertEquals("$anoAtual-00082", numeroSlot.captured)
        assertEquals(82, sequencia.ultimoNumero)
    }

    @Test
    fun `RN-003 prioridade inicial é a prioridade padrao da categoria`() {
        val solicitante = criarEntidadeUsuario(
            usuarioId = 9,
            perfil = Perfil.SOLICITANTE,
            setor = criarEntidadeSetor(nome = "Contabilidade")
        )
        val prioridade = criarEntidadePrioridade(id = 3)
        val categoria = criarEntidadeCategoria(categoriaId = 5, nome = "Rede", prioridadePadrao = prioridade)
        inicioAbertura(solicitante, categoria)

        service.abrirChamado(criarNovoChamado(categoriaId = categoria.categoriaId), solicitante.email)

        assertSame(prioridade, prioridadeSlot.captured)
    }

    @Test
    fun `RN-004 o prazo de primeira resposta e de solucao sao calculador a partir da prioridade`() {
        val solicitante = criarEntidadeUsuario(
            usuarioId = 6, perfil = Perfil.SOLICITANTE,
            setor = criarEntidadeSetor(nome = "Recursos Humanos")
        )
        val prioridade = criarEntidadePrioridade(horasPrimeiraResposta = 3, horasSolucao = 9)
        val categoria = criarEntidadeCategoria(categoriaId = 7, nome = "Acesso e senha", prioridadePadrao = prioridade)
        inicioAbertura(solicitante, categoria)

        service.abrirChamado(criarNovoChamado(categoriaId = categoria.categoriaId), solicitante.email)

        assertEquals(abertoEmSlot.captured.plusHours(3), prazoPrimeiraRespostaSlot.captured)
        assertEquals(abertoEmSlot.captured.plusHours(9), prazoSolucaoSlot.captured)
    }

    @Test
    fun `RN-005 apenas transicoes de status do ciclo de vida permitidas`() {
        val admin = criarEntidadeUsuario(
            usuarioId = 9,
            perfil = Perfil.ADMIN,
            setor = criarEntidadeSetor(nome = "Administrativo")
        )
        val chamado = criarEntidadeChamado(status = Status.ABERTO)
        inicioAcao(admin, chamado)

        val erro = assertThrows<RegraNegocioException> {
            service.resolverChamado(chamado.chamadoId, ResolverChamado("Resolução"), admin.email)
        }

        assertEquals("RN-005", erro.regra)
        assertEquals(Status.ABERTO, chamado.status)
    }

    @Test
    fun `RN-006 apenas tecnico ou admin assume chamado`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 2, perfil = Perfil.SOLICITANTE)

        every { usuarioRepository.findByEmail(solicitante.email) } returns solicitante

        val erro = assertThrows<RegraNegocioException> {
            service.assumirChamado(1, solicitante.email)
        }

        assertEquals("RN-006", erro.regra)
    }

    @Test
    fun `RN-006 ao assumir chamado vira responsavel, status muda e data fica gravada`() {
        val tecnico = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.TECNICO)
        val chamado = criarEntidadeChamado(status = Status.ABERTO)
        inicioAcao(tecnico, chamado)

        service.assumirChamado(chamado.chamadoId, tecnico.email)

        assertSame(tecnico, chamado.responsavel)
        assertEquals(Status.EM_ATENDIMENTO, chamado.status)
        assertNotNull(chamado.primeiraRespostaEm)
    }

    @Test
    fun `RN-022 categoria inativa nao aparece para abertura de chamado`() {
        val solicitante = criarEntidadeUsuario(
            usuarioId = 4,
            perfil = Perfil.SOLICITANTE,
            setor = criarEntidadeSetor(nome = "Produção")
        )
        val categoria =
            criarEntidadeCategoria(categoriaId = 1, prioridadePadrao = criarEntidadePrioridade(), ativo = false)

        every { usuarioRepository.findByEmail(solicitante.email) } returns solicitante
        every { categoriaRepository.findById(categoria.categoriaId) } returns Optional.of(categoria)

        val erro = assertThrows<RegraNegocioException> {
            service.abrirChamado(criarNovoChamado(categoriaId = categoria.categoriaId), solicitante.email)
        }

        assertEquals("RN-022", erro.regra)
        verify(exactly = 0) { chamadoRepository.save(any()) }
    }

    @Test
    fun `RN-008 a transferencia so pode ir para um tecnico ativo`() {
        val tecnicoAtual = criarEntidadeUsuario(usuarioId = 2, perfil = Perfil.TECNICO, ativo = true)
        val tecnicoInativo = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.TECNICO, ativo = false)
        val chamado = criarEntidadeChamado(status = Status.EM_ATENDIMENTO, responsavel = tecnicoAtual)
        inicioAcao(tecnicoAtual, chamado)

        every { usuarioRepository.findById(3) } returns Optional.of(tecnicoInativo)

        val erro = assertThrows<RegraNegocioException> {
            service.transferirChamado(
                chamado.chamadoId,
                TransferirChamado(tecnicoId = 3, motivo = "Atestado"),
                tecnicoAtual.email
            )
        }

        assertEquals("RN-008", erro.regra)
        assertSame(tecnicoAtual, chamado.responsavel)
    }

    @Test
    fun `RN-008 transferencia muda o responsavel e exige comentario com o motivo`() {
        val tecnicoAtual = criarEntidadeUsuario(usuarioId = 2, perfil = Perfil.TECNICO, ativo = true)
        val tecnicoNovo = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.TECNICO, ativo = true)
        val chamado = criarEntidadeChamado(status = Status.EM_ATENDIMENTO, responsavel = tecnicoAtual)
        inicioAcao(tecnicoAtual, chamado)
        inicioComentario()

        every { usuarioRepository.findById(3) } returns Optional.of(tecnicoNovo)
        service.transferirChamado(
            chamado.chamadoId,
            TransferirChamado(tecnicoId = 3, motivo = "Atestado"),
            tecnicoAtual.email
        )

        assertSame(tecnicoNovo, chamado.responsavel)
        assertTrue(comentarioSlot.captured.interno)
        assertEquals("Atestado", comentarioSlot.captured.texto)

    }


    @Test
    fun `RN-009 o prazo é estendido pelo tempo total em pausa no aguardando solicitante`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 2, perfil = Perfil.SOLICITANTE, setor = criarEntidadeSetor())
        val prazoOriginal = OffsetDateTime.now(ZoneOffset.UTC).plusHours(10)
        val chamado = criarEntidadeChamado(
            status = Status.AGUARDANDO_SOLICITANTE,
            solicitante = solicitante,
            prazoSolucao = prazoOriginal
        )
        val pausa = ChamadoPausa(
            chamado = chamado,
            inicio = OffsetDateTime.now(ZoneOffset.UTC).minusHours(3), fim = null
        )
        inicioAcao(solicitante, chamado)

        every { comentarioRepository.save(any()) } answers { firstArg() }
        every { pausaRepository.findByChamadoAndFimIsNull(chamado) } returns pausa
        every { comentarioViewMapper.map(any()) } returns mockk(relaxed = true)

        service.comentarChamado(
            chamado.chamadoId,
            NovoChamadoComentario(texto = "comentário", interno = false), solicitante.email
        )

        assertNotNull(pausa.fim)
        assertEquals(180, Duration.between(prazoOriginal, chamado.prazoSolucao).toMinutes())
        assertEquals(Status.EM_ATENDIMENTO, chamado.status)
    }

    @Test
    fun `RN-010 quando o solicitante comenta em status aguardando o chamado volta para em atendimento`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 5, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.EM_ATENDIMENTO, solicitante = solicitante)
        inicioResposta(solicitante, chamado, horasEmPausa = 4)

        service.comentarChamado(
            chamado.chamadoId,
            NovoChamadoComentario(texto = "comentário", interno = false), solicitante.email
        )

        assertEquals(Status.EM_ATENDIMENTO, chamado.status)
    }

    @Test
    fun `RN-011 resolver exige descricao da solucao`() {
        val tecnico = criarEntidadeUsuario(usuarioId = 11, perfil = Perfil.TECNICO)
        val chamado = criarEntidadeChamado(status = Status.EM_ATENDIMENTO, responsavel = tecnico)
        inicioAcao(tecnico, chamado)

        service.resolverChamado(chamado.chamadoId, ResolverChamado(solucao = "Solucao"), tecnico.email)

        assertEquals("Solucao", chamado.solucao)
        assertNotNull(chamado.resolvidoEm)
        assertEquals(Status.RESOLVIDO, chamado.status)
    }

    @Test
    fun `RN-012 depois de resolvido o solicitante confirma ou reabre `() {
        val solicitante = criarEntidadeUsuario(usuarioId = 2, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.RESOLVIDO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)

        service.confirmarSolucao(chamado.chamadoId, solicitante.email)

        assertEquals(Status.FECHADO, chamado.status)
        assertNotNull(chamado.fechadoEm)
    }

    @Test
    fun `RN-012 apos 7 dias da solucao nao reabre chamado `() {
        val solicitante = criarEntidadeUsuario(usuarioId = 12, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(
            status = Status.RESOLVIDO, solicitante = solicitante, resolvidoEm = OffsetDateTime.now(
                ZoneOffset.UTC
            ).minusDays(8)
        )
        inicioAcao(solicitante, chamado)

        val erro = assertThrows<RegraNegocioException> {
            service.reabrirChamado(chamado.chamadoId, ReabrirChamado(motivo = "Motivo para reabrir"), solicitante.email)
        }

        assertEquals("RN-012", erro.regra)

    }

    @Test
    fun `RN-012 a rotina agendada fecha chamados resolvidos com mais de 7 dias`() {
        val chamado = criarEntidadeChamado(
            status = Status.RESOLVIDO,
            resolvidoEm = OffsetDateTime.now(ZoneOffset.UTC).minusDays(8)
        )

        every { chamadoRepository.findByStatusAndResolvidoEmBefore(Status.RESOLVIDO, any()) } returns listOf(chamado)
        every { historicoRepository.save(any()) } answers { firstArg() }

        service.fecharResolvidos()

        assertEquals(Status.FECHADO, chamado.status)
        assertNotNull(chamado.fechadoEm)
    }


    @Test
    fun `RN-013 reabrir exige motivo e devolve ao mesmo responsavel com status em atendimento`() {
        val tecnico = criarEntidadeUsuario(usuarioId = 12, perfil = Perfil.TECNICO)
        val solicitante = criarEntidadeUsuario(usuarioId = 10, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.RESOLVIDO, solicitante = solicitante, responsavel = tecnico)
        inicioAcao(solicitante, chamado)

        service.reabrirChamado(chamado.chamadoId, ReabrirChamado(motivo = "Motivo"), solicitante.email)
        assertEquals(Status.EM_ATENDIMENTO, chamado.status)
        assertEquals(tecnico, chamado.responsavel)
        assertNull(chamado.resolvidoEm)
        assertNull(chamado.solucao)
    }

    @Test
    fun `RN-014 solicitante só cancela com o chamado em aberto`() {
        val solicitante =
            criarEntidadeUsuario(usuarioId = 10, perfil = Perfil.SOLICITANTE, setor = criarEntidadeSetor())
        val chamado = criarEntidadeChamado(status = Status.EM_ATENDIMENTO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)

        val erro = assertThrows<RegraNegocioException> {
            service.cancelarChamado(chamado.chamadoId, CancelarChamado("Resolvi"), solicitante.email)
        }

        assertEquals("RN-014", erro.regra)
        assertEquals(Status.EM_ATENDIMENTO, chamado.status)
    }

    @Test
    fun `RN-014 solicitante só cancela com motivo obrigatorio`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.SOLICITANTE, setor = criarEntidadeSetor())
        val chamado = criarEntidadeChamado(status = Status.ABERTO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)

        service.cancelarChamado(chamado.chamadoId, CancelarChamado("Abri por engano"), solicitante.email)

        assertEquals(Status.CANCELADO, chamado.status)
        assertEquals("Abri por engano", chamado.motivoCancelamento)
        assertNotNull(chamado.canceladoEm)
    }

    @Test
    fun `RN-015 apenas o solicitante avalia o chamado uma unica vez de 1 a 5`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 33, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.FECHADO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)

        service.avaliarChamado(chamado.chamadoId, AvaliarChamado(5, "Ótimo"), solicitante.email)

        assertEquals(5, chamado.avaliacaoNota)

        val erro = assertThrows<RegraNegocioException> {
            service.avaliarChamado(chamado.chamadoId, AvaliarChamado(nota = 1, comentario = "Ruim"), solicitante.email)
        }
        assertEquals("RN-015", erro.regra)
        assertEquals(5, chamado.avaliacaoNota)
    }

    @Test
    fun `RN-015 o solicitante pode avaliar apenas chamados com status fechado`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 7, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.ABERTO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)

        val erro = assertThrows<RegraNegocioException> {
            service.avaliarChamado(
                chamado.chamadoId,
                AvaliarChamado(nota = 4, comentario = "Muito bom"),
                solicitante.email
            )
        }
        assertEquals("RN-015", erro.regra)
    }

    @Test
    fun `RN-016 comentario interno apenas visto por admin ou tecnico`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 10, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.EM_ATENDIMENTO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)
        inicioComentario()

        service.comentarChamado(
            chamado.chamadoId,
            NovoChamadoComentario(texto = "Comentario", interno = true),
            solicitante.email
        )

        assertFalse(comentarioSlot.captured.interno)
    }

    @Test
    fun `RN-016 o solicitante nunca ve comentarios internos`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 22, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(solicitante = solicitante)

        every { usuarioRepository.findByEmail(solicitante.email) } returns solicitante
        every { chamadoRepository.findById(chamado.chamadoId) } returns Optional.of(chamado)
        every { comentarioRepository.findByChamadoAndInternoFalseOrderByCriadoEmAsc(chamado) } returns emptyList()

        service.listarComentarios(chamado.chamadoId, solicitante.email)

        verify(exactly = 1) { comentarioRepository.findByChamadoAndInternoFalseOrderByCriadoEmAsc(chamado) }
        verify(exactly = 0) { comentarioRepository.findByChamadoOrderByCriadoEmAsc(any()) }
    }

    @Test
    fun `RN-017 o solicitante so ve os proprios chamados `() {
        val solicitanteOriginal = criarEntidadeUsuario(usuarioId = 7, perfil = Perfil.SOLICITANTE)
        val solicitanteDiferente = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(solicitante = solicitanteOriginal)
        inicioAcao(solicitanteDiferente, chamado)

        assertThrows<RecursoNaoEncontradoException> {
            service.buscarChamado(chamado.chamadoId, solicitanteDiferente.email)
        }
    }

    @Test
    fun `RN-019 chamado fechado nao aceita comentario`() {
        val solicitante = criarEntidadeUsuario(usuarioId = 4, perfil = Perfil.SOLICITANTE)
        val chamado = criarEntidadeChamado(status = Status.FECHADO, solicitante = solicitante)
        inicioAcao(solicitante, chamado)

        val erro = assertThrows<RegraNegocioException> {
            service.comentarChamado(
                chamado.chamadoId,
                NovoChamadoComentario(texto = "comentario", interno = false),
                solicitante.email
            )
        }

        assertEquals("RN-019", erro.regra)
        verify(exactly = 0) { comentarioRepository.save(any()) }
    }

    @Test
    fun `RN-020 toda mudanca grava um registro no historico com valor antigo e novo`(){
        val tecnico = criarEntidadeUsuario(usuarioId = 3, perfil = Perfil.TECNICO)
        val chamado = criarEntidadeChamado(status = Status.ABERTO)
        inicioAcao(tecnico, chamado)

        val historicos = mutableListOf<ChamadoHistorico>()
        every { historicoRepository.save(capture(historicos)) } answers { firstArg() }

        service.assumirChamado(chamado.chamadoId, tecnico.email)

        assertEquals(listOf(Campo.STATUS, Campo.RESPONSAVEL), historicos.map { it.campo })
        assertEquals("ABERTO", historicos[0].valorAnterior)
        assertEquals("EM_ATENDIMENTO", historicos[0].valorNovo)
        assertEquals(tecnico.nome, historicos[1].valorNovo)
    }
}