package projeto.api_chamados

import projeto.api_chamados.dto.*
import projeto.api_chamados.model.*
import java.time.OffsetDateTime

fun criarEntidadeCategoria(
    categoriaId: Long = 1,
    nome: String = "Rede",
    prioridadePadrao: Prioridade,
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
    setor: Setor,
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
