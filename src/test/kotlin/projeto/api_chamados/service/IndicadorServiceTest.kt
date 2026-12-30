package projeto.api_chamados.service

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.extension.ExtendWith
import projeto.api_chamados.criarEntidadeChamado
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.Status
import projeto.api_chamados.repository.ChamadoPausaRepository
import projeto.api_chamados.repository.ChamadoRepository
import projeto.api_chamados.services.IndicadorService
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.test.Test

@ExtendWith(MockKExtension::class)
class IndicadorServiceTest {
    @MockK
    private lateinit var chamadoRepository: ChamadoRepository

    @MockK
    private lateinit var pausaRepository: ChamadoPausaRepository

    @InjectMockKs
    private lateinit var service: IndicadorService

    @Test
    fun `RN-023 chamado atrasado quando passou o prazo e nao esta resolvido`() {
        val agora = OffsetDateTime.now(ZoneOffset.UTC)
        val atrasado = agora.minusHours(5)
        val chamadoAtrasado = criarEntidadeChamado(
            chamadoId = 1,
            numero = "2026-00001",
            status = Status.EM_ATENDIMENTO,
            prazoSolucao = atrasado
        )
        val chamadoNoPrazo = criarEntidadeChamado(
            chamadoId = 2,
            numero = "2026-00002",
            status = Status.EM_ATENDIMENTO,
            prazoSolucao = agora.plusHours(5)
        )
        val chamadoResolvido = criarEntidadeChamado(
            chamadoId = 3,
            numero = "2026-00003",
            status = Status.RESOLVIDO,
            prazoSolucao = atrasado
        )
        val chamadoFechado =
            criarEntidadeChamado(chamadoId = 4, numero = "2026-00004", status = Status.FECHADO, prazoSolucao = atrasado)
        val chamadoCancelado = criarEntidadeChamado(
            chamadoId = 5,
            numero = "2026-0005",
            status = Status.CANCELADO,
            prazoSolucao = atrasado
        )

        every { chamadoRepository.buscarEmPeriodo(any(), any()) } returns
                listOf(chamadoAtrasado, chamadoNoPrazo, chamadoResolvido, chamadoFechado, chamadoCancelado)
        every { pausaRepository.buscarFechadasNoPeriodo(any(), any()) } returns emptyList()

        val painel = service.gerarPainelIndicador(null, null)
        assertEquals(listOf(1L), painel.atrasados.map { it.chamadoId })
    }
}