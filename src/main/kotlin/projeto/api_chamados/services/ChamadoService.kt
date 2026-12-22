package projeto.api_chamados.services

import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import projeto.api_chamados.dto.ArquivoBaixado
import projeto.api_chamados.dto.AvaliarChamado
import projeto.api_chamados.dto.CancelarChamado
import projeto.api_chamados.dto.ChamadoAnexoView
import projeto.api_chamados.dto.MudarPrioridade
import projeto.api_chamados.dto.ChamadoComentarioView
import projeto.api_chamados.dto.ChamadoDetalhesView
import projeto.api_chamados.dto.ChamadoHistoricoView
import projeto.api_chamados.dto.ChamadoView
import projeto.api_chamados.dto.NovoChamado
import projeto.api_chamados.dto.NovoChamadoComentario
import projeto.api_chamados.dto.PedirInformacao
import projeto.api_chamados.dto.ReabrirChamado
import projeto.api_chamados.dto.ResolverChamado
import projeto.api_chamados.dto.TransferirChamado
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.ChamadoAnexoViewMapper
import projeto.api_chamados.mapper.ChamadoComentarioViewMapper
import projeto.api_chamados.mapper.ChamadoDetalhesViewMapper
import projeto.api_chamados.mapper.ChamadoHistoricoViewMapper
import projeto.api_chamados.mapper.ChamadoMapper
import projeto.api_chamados.mapper.ChamadoViewMapper
import projeto.api_chamados.model.ArmazenamentoArquivos
import projeto.api_chamados.model.Campo
import projeto.api_chamados.model.Categoria
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoAnexo
import projeto.api_chamados.model.ChamadoComentario
import projeto.api_chamados.model.ChamadoHistorico
import projeto.api_chamados.model.ChamadoPausa
import projeto.api_chamados.model.Perfil
import projeto.api_chamados.model.Prioridade
import projeto.api_chamados.model.SequenciaChamado
import projeto.api_chamados.model.Status
import projeto.api_chamados.model.Usuario
import projeto.api_chamados.repository.CategoriaRepository
import projeto.api_chamados.repository.ChamadoAnexoRepository
import projeto.api_chamados.repository.ChamadoComentarioRepository
import projeto.api_chamados.repository.ChamadoHistoricoRepository
import projeto.api_chamados.repository.ChamadoPausaRepository
import projeto.api_chamados.repository.ChamadoRepository
import projeto.api_chamados.repository.PrioridadeRepository
import projeto.api_chamados.repository.SequenciaChamadoRepository
import projeto.api_chamados.repository.UsuarioRepository
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset

@Service
class ChamadoService(
    private val chamadoRepository: ChamadoRepository,
    private val sequenciaRepository: SequenciaChamadoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val historicoRepository: ChamadoHistoricoRepository,
    private val comentarioRepository: ChamadoComentarioRepository,
    private val prioridadeRepository: PrioridadeRepository,
    private val pausaRepository: ChamadoPausaRepository,
    private val chamadoMapper: ChamadoMapper,
    private val chamadoViewMapper: ChamadoViewMapper,
    private val chamadoDetalhesViewMapper: ChamadoDetalhesViewMapper,
    private val comentarioViewMapper: ChamadoComentarioViewMapper,
    private val historicoViewMapper: ChamadoHistoricoViewMapper,
    private val anexoRepository: ChamadoAnexoRepository,
    private val anexoViewMapper: ChamadoAnexoViewMapper,
    private val armazenamento: ArmazenamentoArquivos
) {
    private val transicoesValidas: Map<Status, Set<Status>> = mapOf(
        Status.ABERTO to setOf(Status.EM_ATENDIMENTO, Status.CANCELADO),
        Status.EM_ATENDIMENTO to setOf(Status.AGUARDANDO_SOLICITANTE, Status.RESOLVIDO),
        Status.AGUARDANDO_SOLICITANTE to setOf(Status.EM_ATENDIMENTO),
        Status.RESOLVIDO to setOf(Status.FECHADO, Status.EM_ATENDIMENTO),
        Status.FECHADO to emptySet(),
        Status.CANCELADO to emptySet()
    )

    @Transactional(readOnly = true)
    fun buscarChamado(id: Long, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        return chamadoViewMapper.map(buscarChamadoVisivel(id, usuario))
    }

    @Transactional(readOnly = true)
    fun buscarDetalhesChamado(id: Long, emailLogado: String): ChamadoDetalhesView {
        val usuario = buscarUsuario(emailLogado)
        return chamadoDetalhesViewMapper.map(buscarChamadoVisivel(id, usuario))
    }

    @Transactional(readOnly = true)
    fun listarChamados(
        emailLogado: String,
        status: Status?,
        categoriaId: Long?,
        prioridadeId: Long?,
        responsavelId: Long?,
        inicio: OffsetDateTime?,
        fim: OffsetDateTime?,
        atrasados: Boolean?,
        paginacao: Pageable,
    ): Page<ChamadoView> {
        val usuario = buscarUsuario(emailLogado)
        val filtro = filtrar(usuario, status, categoriaId, prioridadeId, responsavelId, inicio, fim, atrasados)
        return chamadoRepository.findAll(filtro, paginacao)
            .map { chamadoViewMapper.map(it) }
    }

    @Transactional(readOnly = true)
    fun listarComentarios(id: Long, emailLogado: String): List<ChamadoComentarioView> {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        val comentarios = if (usuario.perfil == Perfil.SOLICITANTE) {
            comentarioRepository.findByChamadoAndInternoFalseOrderByCriadoEmAsc(chamado)
        } else {
            comentarioRepository.findByChamadoOrderByCriadoEmAsc(chamado)
        }
        return comentarios.map { comentarioViewMapper.map(it) }
    }

    @Transactional(readOnly = true)
    fun listarHistorico(id: Long, emailLogado: String): List<ChamadoHistoricoView> {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        return historicoRepository.findByChamadoOrderByCriadoEmAsc(chamado)
            .map { historicoViewMapper.map(it) }
    }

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

    @Transactional
    fun assumirChamado(id: Long, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        exigePerfil(
            usuario, "RN-006", "Só o técnico ou admin assume um chamado",
            Perfil.TECNICO, Perfil.ADMIN
        )
        val chamado = buscarChamadoVisivel(id, usuario)
        if (chamado.status != Status.ABERTO) {
            throw RegraNegocioException("RN-006", "Só é possível assumir chamados abertos")
        } else {
            val agora = agora()
            mudarStatus(chamado, Status.EM_ATENDIMENTO, usuario)
            registrarHistorico(chamado, usuario, Campo.RESPONSAVEL, chamado.responsavel?.nome, usuario.nome)
            chamado.responsavel = usuario
            if (chamado.primeiraRespostaEm == null) {
                chamado.primeiraRespostaEm = agora
            }
            return chamadoViewMapper.map(chamado)
        }
    }

    @Transactional
    fun mudarPrioridade(id: Long, dados: MudarPrioridade, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        exigeChamadoAberto(chamado)
        exigeResponsavel(chamado, usuario)

        val novaPrioridade = prioridadeRepository.findById(dados.prioridadeId!!)
            .orElseThrow { RecursoNaoEncontradoException("Prioridade não existente") }
        if (!novaPrioridade.ativo) {
            throw RegraNegocioException("PRIORIDADE_INATIVA", "A prioridade está inativa")
        }
        if (novaPrioridade.prioridadeId != chamado.prioridade.prioridadeId) {
            registrarHistorico(
                chamado,
                usuario,
                Campo.PRIORIDADE,
                chamado.prioridade.nome,
                novaPrioridade.nome,
                dados.justificativa
            )
            chamado.prioridade = novaPrioridade

            chamado.prazoPrimeiraResposta = chamado.abertoEm.plusHours(novaPrioridade.horasPrimeiraResposta.toLong())
            chamado.prazoSolucao = chamado.abertoEm
                .plusHours(novaPrioridade.horasSolucao.toLong())
                .plus(totalPausado(chamado))
        }
        return chamadoViewMapper.map(chamado)
    }

    @Transactional
    fun pedirInformacaoSolicitante(id: Long, dados: PedirInformacao, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        exigeChamadoAberto(chamado)
        exigeResponsavel(chamado, usuario)

        mudarStatus(chamado, Status.AGUARDANDO_SOLICITANTE, usuario)
        salvarComentario(chamado, usuario, dados.pergunta, interno = false)
        pausaRepository.save(ChamadoPausa(chamado = chamado, inicio = agora(), fim = null))
        return chamadoViewMapper.map(chamado)
    }

    @Transactional
    fun resolverChamado(id: Long, dados: ResolverChamado, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        exigeChamadoAberto(chamado)
        exigeResponsavel(chamado, usuario)

        mudarStatus(chamado, Status.RESOLVIDO, usuario)
        chamado.solucao = dados.solucao
        chamado.resolvidoEm = agora()
        return chamadoViewMapper.map(chamado)
    }

    @Transactional
    fun confirmarSolucao(id: Long, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        exigePerfil(usuario, "RN-012", "Só o solicitante pode confirmar a solução", Perfil.SOLICITANTE)
        val chamado = buscarChamadoVisivel(id, usuario)

        mudarStatus(chamado, Status.FECHADO, usuario)
        chamado.fechadoEm = agora()
        return chamadoViewMapper.map(chamado)
    }

    @Transactional
    fun reabrirChamado(id: Long, dados: ReabrirChamado, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        exigePerfil(usuario, "RN-013", "Só o solicitante pode reabrir o chamado", Perfil.SOLICITANTE)
        val chamado = buscarChamadoVisivel(id, usuario)

        val resolvidoEm = chamado.resolvidoEm
        if (chamado.status == Status.RESOLVIDO
            && resolvidoEm != null
            && resolvidoEm.plusDays(7).isBefore(agora())
        ) {
            throw RegraNegocioException("RN-012", "O prazo para reabrir o chamado já foi encerrado")
        } else {
            mudarStatus(chamado, Status.EM_ATENDIMENTO, usuario, dados.motivo)
            chamado.resolvidoEm = null
            chamado.solucao = null
            return chamadoViewMapper.map(chamado)
        }
    }

    @Transactional
    fun cancelarChamado(id: Long, dados: CancelarChamado, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        exigePerfil(usuario, "RN-014", "Só o solicitante pode cancelar o chamado", Perfil.SOLICITANTE)
        val chamado = buscarChamadoVisivel(id, usuario)

        if (chamado.status != Status.ABERTO) {
            throw RegraNegocioException("RN-014", "Apenas chamados com Status Aberto podem ser cancelados")
        } else {
            mudarStatus(chamado, Status.CANCELADO, usuario, dados.motivo)
            chamado.motivoCancelamento = dados.motivo
            chamado.canceladoEm = agora()
            return chamadoViewMapper.map(chamado)
        }
    }

    @Transactional
    fun transferirChamado(id: Long, transferencia: TransferirChamado, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        exigeChamadoAberto(chamado)
        exigeResponsavel(chamado, usuario)

        val responsavelAtual = chamado.responsavel
            ?: throw RegraNegocioException("RN-008", "O chamado ainda não foi assumido")
        val novoResponsavel = usuarioRepository.findById(transferencia.tecnicoId!!)
            .orElseThrow { RecursoNaoEncontradoException("Técnico não encontrado") }

        if (novoResponsavel.perfil != Perfil.TECNICO || !novoResponsavel.ativo) {
            throw RegraNegocioException("RN-008", "A transferência só pode ir para um técnico ativo")
        }
        if (novoResponsavel.usuarioId == responsavelAtual.usuarioId) {
            throw RegraNegocioException("RN-008", "O técnico ativo tem que ser diferente do atual")
        }

        registrarHistorico(chamado, usuario, Campo.RESPONSAVEL, responsavelAtual.nome, novoResponsavel.nome)
        chamado.responsavel = novoResponsavel
        salvarComentario(chamado, usuario, transferencia.motivo, interno = true)
        return chamadoViewMapper.map(chamado)
    }

    @Transactional
    fun avaliarChamado(id: Long, dados: AvaliarChamado, emailLogado: String): ChamadoView {
        val usuario = buscarUsuario(emailLogado)
        exigePerfil(usuario, "RN-015", "Só o solicitante pode avaliar o atendimento", Perfil.SOLICITANTE)
        val chamado = buscarChamadoVisivel(id, usuario)

        if (chamado.status != Status.FECHADO) {
            throw RegraNegocioException("RN-015", "O chamado só pode ser avaliado depois de estar fechado")
        }
        if (chamado.avaliacaoNota != null) {
            throw RegraNegocioException("RN-015", "O chamado só pode ser avaliado uma vez")
        }
        chamado.avaliacaoNota = dados.nota!!.toShort()
        chamado.avaliacaoComentario = dados.comentario
        chamado.avaliadoEm = agora()
        return chamadoViewMapper.map(chamado)
    }

    @Transactional
    fun comentarChamado(id: Long, dados: NovoChamadoComentario, emailLogado: String): ChamadoComentarioView {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        exigeChamadoAberto(chamado)

        val interno = dados.interno && usuario.perfil != Perfil.SOLICITANTE
        val comentario = salvarComentario(chamado, usuario, dados.texto, interno)

        if (usuario.perfil == Perfil.SOLICITANTE && chamado.status == Status.AGUARDANDO_SOLICITANTE) {
            mudarStatus(chamado, Status.EM_ATENDIMENTO, usuario)
            encerrarPausa(chamado)
        }
        return comentarioViewMapper.map(comentario)
    }

    private fun gerarNumero(abertoEm: OffsetDateTime): String {
        val ano = abertoEm.atZoneSameInstant(ZoneId.of("America/Sao_Paulo")).year

        val sequencia = sequenciaRepository.buscar(ano)
            ?: sequenciaRepository.save(SequenciaChamado(ano = ano, ultimoNumero = 0))

        sequencia.ultimoNumero += 1
        return "$ano-${sequencia.ultimoNumero.toString().padStart(5, '0')}"
    }

    private fun buscarUsuario(email: String): Usuario {
        return usuarioRepository.findByEmail(email)
            ?: throw RecursoNaoEncontradoException("Usuário não encontrado")
    }

    private fun buscarChamadoVisivel(id: Long, usuario: Usuario): Chamado {
        val chamado = chamadoRepository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Chamado não encontrado") }
        if (usuario.perfil == Perfil.SOLICITANTE && chamado.solicitante.usuarioId != usuario.usuarioId) {
            throw RecursoNaoEncontradoException("Chamado não encontrado")
        } else {
            return chamado
        }
    }

    private fun exigeChamadoAberto(chamado: Chamado) {
        if (chamado.status == Status.FECHADO || chamado.status == Status.CANCELADO) {
            throw RegraNegocioException("RN-019", "O chamado está fechado ou cancelado e não pode ser alterado")
        }
    }

    private fun exigeResponsavel(chamado: Chamado, usuario: Usuario) {
        val estaResponsavel = chamado.responsavel?.usuarioId == usuario.usuarioId
        if (usuario.perfil == Perfil.ADMIN) {
            return
        }
        if (usuario.perfil != Perfil.TECNICO || !estaResponsavel) {
            throw RegraNegocioException("RN-007", "Só o responsável ou admin pode alterar um chamado")
        }
    }

    private fun exigePerfil(usuario: Usuario, regra: String, mensagem: String, vararg perfis: Perfil) {
        if (usuario.perfil !in perfis) {
            throw RegraNegocioException(regra, mensagem)
        }
    }

    private fun agora(): OffsetDateTime = OffsetDateTime.now(ZoneOffset.UTC)

    private fun totalPausado(chamado: Chamado): Duration {
        return pausaRepository.findByChamado(chamado)
            .mapNotNull { pausa -> pausa.fim?.let { Duration.between(pausa.inicio, it) } }
            .fold(Duration.ZERO) { total, duracao -> total.plus(duracao) }
    }

    private fun encerrarPausa(chamado: Chamado) {
        val pausa = pausaRepository.findByChamadoAndFimIsNull(chamado) ?: return
        val agora = agora()
        pausa.fim = agora
        chamado.prazoSolucao = chamado.prazoSolucao.plus(Duration.between(pausa.inicio, agora))
    }

    @Transactional
    fun fecharResolvidos() {
        val agora = agora()
        chamadoRepository.findByStatusAndResolvidoEmBefore(Status.RESOLVIDO, agora.minusDays(7))
            .forEach { chamado ->
                mudarStatus(chamado, Status.FECHADO, null)
                chamado.fechadoEm = agora
            }
    }

    private fun registrarHistorico(
        chamado: Chamado,
        usuario: Usuario?,
        campo: Campo,
        valorAnterior: String?,
        valorNovo: String,
        observacao: String? = null
    ) {
        historicoRepository.save(
            ChamadoHistorico(
                chamado = chamado,
                usuario = usuario,
                campo = campo,
                valorAnterior = valorAnterior,
                valorNovo = valorNovo,
                observacao = observacao,
                criadoEm = agora()
            )
        )
    }

    private fun salvarComentario(chamado: Chamado, autor: Usuario, texto: String, interno: Boolean): ChamadoComentario {
        return comentarioRepository.save(
            ChamadoComentario(
                chamado = chamado,
                autor = autor,
                texto = texto,
                interno = interno,
                criadoEm = agora()
            )
        )
    }

    private fun mudarStatus(chamado: Chamado, novoStatus: Status, usuario: Usuario?, observacao: String? = null) {
        val permitidos = transicoesValidas.getValue(chamado.status)
        if (novoStatus !in permitidos) {
            throw RegraNegocioException(
                "RN-005",
                "\"A transição de \${chamado.status} para \$novoStatus não é permitida\""
            )
        } else {
            registrarHistorico(chamado, usuario, Campo.STATUS, chamado.status.name, novoStatus.name, observacao)
            chamado.status = novoStatus
        }
    }

    private fun filtrar(
        usuario: Usuario,
        status: Status?,
        categoriaId: Long?,
        prioridadeId: Long?,
        responsavelId: Long?,
        inicio: OffsetDateTime?,
        fim: OffsetDateTime?,
        atrasados: Boolean?
    ): Specification<Chamado> {
        return Specification<Chamado> { root, _, cb ->
            val predicados = mutableListOf<Predicate>()
            if (usuario.perfil == Perfil.SOLICITANTE) {
                predicados.add(cb.equal(root.get<Usuario>("solicitante").get<Long>("usuarioId"), usuario.usuarioId))
            }
            status?.let { predicados.add(cb.equal(root.get<Status>("status"), it)) }
            categoriaId?.let {
                predicados.add(cb.equal(root.get<Categoria>("categoria").get<Long>("categoriaId"), it))
            }
            prioridadeId?.let {
                predicados.add(cb.equal(root.get<Prioridade>("prioridade").get<Long>("prioridadeId"), it))
            }
            responsavelId?.let {
                predicados.add(cb.equal(root.get<Usuario>("responsavel").get<Long>("usuarioId"), it))
            }
            inicio?.let { predicados.add(cb.greaterThanOrEqualTo(root.get<OffsetDateTime>("abertoEm"), it)) }
            fim?.let { predicados.add(cb.lessThanOrEqualTo(root.get<OffsetDateTime>("abertoEm"), it)) }

            if (atrasados == true) {
                predicados.add(
                    cb.lessThan(
                        root.get<OffsetDateTime>("prazoSolucao"),
                        OffsetDateTime.now(ZoneOffset.UTC)
                    )
                )
                predicados.add(
                    cb.not(root.get<Status>("status").`in`(Status.RESOLVIDO, Status.FECHADO, Status.CANCELADO))
                )
            }
            cb.and(*predicados.toTypedArray())
        }
    }

    companion object {
        private const val anexosMax = 5
        private const val tamanhoMax = 5L * 1024 * 1024
        private val extensoes = mapOf(
            "image/jpeg" to "jpg",
            "image/png" to "png",
            "application/pdf" to "pdf"
        )
    }

    private fun conferirBytes(arquivo: MultipartFile, tipo: String): Boolean {
        val inicio = arquivo.inputStream.use { it.readNBytes(4) }
        return when (tipo) {
            "image/jpeg" -> inicio.size >= 3 && inicio[0] == 0xFF.toByte()
                    && inicio[1] == 0xD8.toByte() && inicio[2] == 0xFF.toByte()

            "image/png" -> inicio.size >= 4 &&
                    inicio[0] == 0x89.toByte() && inicio[1] == 0x50.toByte()
                    && inicio[2] == 0x4E.toByte() && inicio[3] == 0x47.toByte()

            "application/pdf" -> inicio.size >= 4 &&
                    inicio[0] == 0x25.toByte() && inicio[1] == 0x50.toByte() &&
                    inicio[2] == 0x44.toByte() && inicio[3] == 0x46.toByte()

            else -> false
        }
    }

    @Transactional(readOnly = true)
    fun baixarAnexos(chamadoId: Long, anexoId: Long, emailLogado: String): ArquivoBaixado {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(chamadoId, usuario)
        val anexo = anexoRepository.findById(anexoId)
            .orElseThrow { RecursoNaoEncontradoException("Anexo não encontrado") }
        if (anexo.chamado.chamadoId != chamado.chamadoId) {
            throw RecursoNaoEncontradoException("Anexo não encontrado")
        }
        return ArquivoBaixado(
            armazenamento.carregar(anexo.caminho), anexo.nomeOriginal,
            anexo.tipoConteudo
        )
    }

    @Transactional(readOnly = true)
    fun listarAnexos(id: Long, emailLogado: String): List<ChamadoAnexoView> {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        return anexoRepository.findByChamadoOrderByCriadoEmAsc(chamado)
            .map { anexoViewMapper.map(it) }
    }

    @Transactional
    fun anexarArquivo(id: Long, arquivo: MultipartFile, emailLogado: String): ChamadoAnexoView {
        val usuario = buscarUsuario(emailLogado)
        val chamado = buscarChamadoVisivel(id, usuario)
        exigeChamadoAberto(chamado)

        if (arquivo.isEmpty) {
            throw RegraNegocioException("RN-018", "O arquivo está vazio")
        }
        if (anexoRepository.countByChamado(chamado) >= anexosMax) {
            throw RegraNegocioException("RN-018", "O chamado só pode ter até 5 anexos")
        }
        if (arquivo.size > tamanhoMax) {
            throw RegraNegocioException("RN-018", "O arquivo deve ter no máximo 5MB")
        }
        val tipo = arquivo.contentType ?: ""
        val extensao = extensoes[tipo]
            ?: throw RegraNegocioException("RN-018", "O arquivo deve ser JPG, PNG ou PDF")
        if (!conferirBytes(arquivo, tipo)) {
            throw RegraNegocioException("RN-018", "O conteúdo do arquivo não corresponde ao tipo")
        }
        val nomeOriginal = (arquivo.originalFilename ?: "arquivo.$extensao")
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .take(200)

        val nomeGravado = armazenamento.salvarArquivo(arquivo, extensao)
        try {
            val anexo = anexoRepository.saveAndFlush(
                ChamadoAnexo(
                    chamado = chamado,
                    enviadoPor = usuario,
                    nomeOriginal = nomeOriginal,
                    tipoConteudo = tipo,
                    tamanhoBytes = arquivo.size,
                    caminho = nomeGravado,
                    criadoEm = agora()
                )
            )

            return anexoViewMapper.map(anexo)
        } catch (e: Exception) {
            armazenamento.apagar(nomeGravado)
            throw e
        }
    }
}
