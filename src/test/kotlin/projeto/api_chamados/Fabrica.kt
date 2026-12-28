package projeto.api_chamados

import projeto.api_chamados.dto.CategoriaView
import projeto.api_chamados.dto.NovaCategoria
import projeto.api_chamados.dto.NovaPrioridade
import projeto.api_chamados.dto.PrioridadeView
import projeto.api_chamados.model.Categoria
import projeto.api_chamados.model.Prioridade

fun criarNovaCategoria(
    nome: String = "Sistema SIGH",
    prioridadePadraoId: Long,
    ativo: Boolean = true
) = NovaCategoria(
    nome = nome,
    prioridadePadraoId = prioridadePadraoId,
    ativo = ativo
)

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