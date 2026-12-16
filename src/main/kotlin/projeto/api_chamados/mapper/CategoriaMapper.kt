package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.NovaCategoria
import projeto.api_chamados.model.Categoria
import projeto.api_chamados.model.Prioridade

@Component
class CategoriaMapper() {
    fun map(i: NovaCategoria, prioridadePadrao: Prioridade): Categoria {
        return Categoria(
            nome = i.nome,
            prioridadePadrao = prioridadePadrao,
            ativo = i.ativo
        )
    }
}
