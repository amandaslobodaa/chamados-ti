package projeto.api_chamados.services

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import projeto.api_chamados.dto.ChamadoView
import projeto.api_chamados.dto.NovoChamado
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.CategoriaViewMapper
import projeto.api_chamados.mapper.ChamadoMapper
import projeto.api_chamados.mapper.ChamadoViewMapper
import projeto.api_chamados.model.Perfil
import projeto.api_chamados.model.SequenciaChamado
import projeto.api_chamados.repository.CategoriaRepository
import projeto.api_chamados.repository.ChamadoRepository
import projeto.api_chamados.repository.SequenciaChamadoRepository
import projeto.api_chamados.repository.UsuarioRepository
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@Service
class ChamadoService(
    private val chamadoRepository: ChamadoRepository,
    private val sequenciaRepository: SequenciaChamadoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val chamadoMapper: ChamadoMapper,
    private val chamadoViewMapper: ChamadoViewMapper
) {

    @Transactional
    fun abrirChamado(novoChamado: NovoChamado, emailLogado: String): ChamadoView {
        val usuarioLogado = usuarioRepository.findByEmail(emailLogado)
            ?: throw RecursoNaoEncontradoException("Usuário não encontrado")

        val solicitanteId = novoChamado.solicitanteId
        val solicitante = if (usuarioLogado.perfil == Perfil.SOLICITANTE || solicitanteId == null) {
            usuarioLogado
        } else {
            usuarioRepository.findById(solicitanteId)
                .orElseThrow { RecursoNaoEncontradoException("Solicitante não encontrado") }
        }
        if (!solicitante.ativo) {
            throw RegraNegocioException("SOLICITANTE_INATIVO", "O solicitante está inativo")
        }
        val categoria = categoriaRepository.findById(novoChamado.categoriaId!!)
            .orElseThrow { RecursoNaoEncontradoException("Categoria não encontrada") }
        if (!categoria.ativo) {
            throw RegraNegocioException("RN-022", "A categoria está inativa")
        }
        val prioridade = categoria.prioridadePadrao

        val abertoEm = OffsetDateTime.now(ZoneOffset.UTC)
        val prazoPrimeiraResposta = abertoEm.plusHours(prioridade.horasPrimeiraResposta.toLong())
        val prazoSolucao = abertoEm.plusHours(prioridade.horasSolucao.toLong())

        val numero = gerarNumero(abertoEm)

        val chamado = chamadoMapper.map(
            novoChamado,
            numero,
            categoria,
            prioridade,
            solicitante,
            usuarioLogado,
            abertoEm,
            prazoPrimeiraResposta,
            prazoSolucao
        )
        val chamadoCadastrado = chamadoRepository.save(chamado)
        return chamadoViewMapper.map(chamadoCadastrado)
    }

    private fun gerarNumero(abertoEm: OffsetDateTime): String {
        val ano = abertoEm.atZoneSameInstant(ZoneId.of("America/Sao_Paulo")).year

        val sequencia = sequenciaRepository.buscar(ano.toLong())
            ?: sequenciaRepository.save(SequenciaChamado(ano = ano.toLong(), ultimoNumero = 0))

        sequencia.ultimoNumero += 1
        return "$ano-${sequencia.ultimoNumero.toString().padStart(5, '0')}"
        //minimo 5 caracteres, se tiver menos completa com 0
    }
}