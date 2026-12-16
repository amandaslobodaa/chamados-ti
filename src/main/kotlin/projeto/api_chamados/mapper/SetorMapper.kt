package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.NovoSetor
import projeto.api_chamados.model.Setor

@Component
class SetorMapper() : Mapper<NovoSetor, Setor> {
    override fun map(i: NovoSetor): Setor {
        return Setor(
            nome = i.nome,
            ativo = i.ativo
        )
    }
}