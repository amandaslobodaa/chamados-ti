package projeto.api_chamados

import projeto.api_chamados.dto.*
import projeto.api_chamados.model.*
import java.time.OffsetDateTime
import java.time.ZoneOffset

fun criarEntidadeCategoria(
    categoriaId: Long = 1,
    nome: String = "Rede",
    prioridadePadrao: Prioridade = criarEntidadePrioridade(),
    ativo: Boolean = true
) = Categoria(
    categoriaId = categoriaId,
    nome = nome,
    prioridadePadrao = prioridadePadrao,
    ativo = ativo
)

fun criarCategoriaView(
    categoriaId: Long = 1,
    nome: String = "Rede",
    prioridadePadrao: PrioridadeView,
    ativo: Boolean = true
) = CategoriaView(
    categoriaId = categoriaId,
    nome = nome,
    prioridadePadrao = prioridadePadrao,
    ativo = ativo
)

fun criarNovaCategoria(
    nome: String = "Sistema SIGH",
    prioridadePadraoId: Long,
    ativo: Boolean = true
) = NovaCategoria(
    nome = nome,
    prioridadePadraoId = prioridadePadraoId,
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
    prioridadeId = id ?: 0,
    nome = nome,
    ordem = ordem,
    horasPrimeiraResposta = horasPrimeiraResposta,
    horasSolucao = horasSolucao,
    ativo = ativo
)

fun criarPrioridadeView(
    id: Long = 2,
    nome: String = "Média",
    ordem: Int = 2,
    horasPrimeiraResposta: Int = 6,
    horasSolucao: Int = 18,
    ativo: Boolean = true
) = PrioridadeView(
    prioridadeId = id,
    nome = nome,
    ordem = ordem,
    horasPrimeiraResposta = horasPrimeiraResposta,
    horasSolucao = horasSolucao,
    ativo = ativo
)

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

fun criarEntidadeUsuario(
    usuarioId: Long = 1,
    nome: String = "Tecnico",
    email: String = "tecnico@email.com",
    senha: String = "12345678",
    perfil: Perfil = Perfil.TECNICO,
    setor: Setor = criarEntidadeSetor(),
    ativo: Boolean = true,
    criadoEm: OffsetDateTime = OffsetDateTime.now()
) = Usuario(
    usuarioId = usuarioId,
    nome = nome,
    email = email,
    senha = senha,
    perfil = perfil,
    setor = setor,
    ativo = ativo,
    criadoEm = criadoEm
)

fun criarUsuarioView(
    usuarioId: Long = 2,
    nome: String = "Tecnico"
) = UsuarioView(
    usuarioId = usuarioId,
    nome = nome
)

fun criarNovoUsuario(
    nome: String = "Tecnico",
    email: String = "tecnico@email.com",
    senha: String = "12345678",
    perfil: Perfil = Perfil.TECNICO,
    setor: Long = 1,
    ativo: Boolean = true
) = NovoUsuario(
    nome = nome,
    email = email,
    senha = senha,
    perfil = perfil,
    setor = setor,
    ativo = ativo
)

fun criarEntidadeSetor(
    setorId: Long = 1,
    nome: String = "TI",
    ativo: Boolean = true
) = Setor(
    setorId = setorId,
    nome = nome,
    ativo = ativo
)

fun criarSetorView(
    setorId: Long = 3,
    nome: String = "TI",
    ativo: Boolean = true
) = SetorView(
    setorId = setorId,
    nome = nome,
    ativo = ativo
)

fun criarNovoSetor(
    nome: String = "TI",
    ativo: Boolean = true
) = NovoSetor(
    nome = nome,
    ativo = ativo
)

fun criarEntidadeChamado(
    chamadoId: Long = 1,
    numero: String = "2026-00082",
    titulo: String = "Impressora com erro",
    descricao: String = "Impressora não funciona",
    status: Status = Status.ABERTO,
    categoria: Categoria = criarEntidadeCategoria(
        categoriaId = 1,
        nome = "Hardware",
        prioridadePadrao = criarEntidadePrioridade()
    ),
    prioridade: Prioridade = categoria.prioridadePadrao,
    solicitante: Usuario = criarEntidadeUsuario(
        usuarioId = 2,
        perfil = Perfil.SOLICITANTE,
        setor = criarEntidadeSetor()
    ),
    registradoPor: Usuario = solicitante,
    responsavel: Usuario? = null,
    abertoEm: OffsetDateTime = OffsetDateTime.now(ZoneOffset.UTC),
    prazoPrimeiraResposta: OffsetDateTime = abertoEm.plusHours(2),
    prazoSolucao: OffsetDateTime = abertoEm.plusHours(14),
    primeiraRespostaEm: OffsetDateTime? = null,
    resolvidoEm: OffsetDateTime? = null,
    fechadoEm: OffsetDateTime? = null,
    solucao: String? = null,
    motivoCancelamento: String? = null,
    canceladoEm: OffsetDateTime? = null,
    avaliacaoNota: Short? = null,
    avaliacaoComentario: String? = null,
    avaliadoEm: OffsetDateTime? = null,
    version: Int = 0
) = Chamado(
    chamadoId = chamadoId,
    numero = numero,
    titulo = titulo,
    descricao = descricao,
    status = status,
    categoria = categoria,
    prioridade = prioridade,
    solicitante = solicitante,
    registradoPor = registradoPor,
    responsavel = responsavel,
    abertoEm = abertoEm,
    prazoPrimeiraResposta = prazoPrimeiraResposta,
    prazoSolucao = prazoSolucao,
    primeiraRespostaEm = primeiraRespostaEm,
    resolvidoEm = resolvidoEm,
    fechadoEm = fechadoEm,
    solucao = solucao,
    motivoCancelamento = motivoCancelamento,
    canceladoEm = canceladoEm,
    avaliacaoNota = avaliacaoNota,
    avaliacaoComentario = avaliacaoComentario,
    avaliadoEm = avaliadoEm,
    version = version
)

fun criarChamadoView(
    chamadoId: Long = 1,
    numero: String = "2026-00082",
    titulo: String = "Impressora com erro",
    descricao: String = "Impressora não funciona",
    status: Status = Status.ABERTO,
    nomeCategoria: String = "Hardware",
    prioridade: String = "Media",
    registradoPor: UsuarioView = criarUsuarioView(),
    responsavel: UsuarioDetalhesView? = null,
    solucao: String? = null,
    avaliacaoNota: Short? = null,
    avaliacaoComentario: String? = null
) = ChamadoView(
    chamadoId = chamadoId,
    numero = numero,
    titulo = titulo,
    descricao = descricao,
    status = status,
    nomeCategoria = nomeCategoria,
    prioridade = prioridade,
    registradoPor = registradoPor,
    responsavel = responsavel,
    solucao = solucao,
    avaliacaoNota = avaliacaoNota,
    avaliacaoComentario = avaliacaoComentario
)

fun criarNovoChamado(
    titulo: String = "Impressora com erro",
    descricao: String = "Impressora não funciona",
    categoriaId: Long = 1,
    solicitanteId: Long? = null
) = NovoChamado(
    titulo = titulo,
    descricao = descricao,
    categoriaId = categoriaId,
    solicitanteId = solicitanteId
)

fun criarComentarioView(
    chamadoComentarioId: Long = 1,
    autor: UsuarioView = criarUsuarioView(),
    texto: String = "Comentario",
    interno: Boolean = false,
    criadoEm: OffsetDateTime = OffsetDateTime.now()
) = ChamadoComentarioView(
    chamadoComentarioId = chamadoComentarioId,
    autor = autor,
    texto = texto,
    interno = interno,
    criadoEm = criadoEm
)

fun criarAtualizarUsuario(
    nome: String = "Usuario",
    email: String = "usuario@email.com",
    perfil: Perfil = Perfil.TECNICO,
    setor: Long = 1,
    ativo: Boolean = true
) = AtualizarUsuario(
    nome = nome,
    email = email,
    perfil = perfil,
    setor = setor,
    ativo = ativo
)




