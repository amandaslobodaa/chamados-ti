package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.CategoriaView
import projeto.api_chamados.model.Categoria

@Component
class CategoriaViewMapper(
    private val prioridadeViewMapper: PrioridadeViewMapper
) : Mapper<Categoria, CategoriaView> {
    override fun map(i: Categoria): CategoriaView {
        return CategoriaView(
            categoriaId = i.categoriaId,
            nome = i.nome,
            prioridadePadrao = prioridadeViewMapper.map(i.prioridadePadrao),
            ativo = i.ativo
        )
    }
}
