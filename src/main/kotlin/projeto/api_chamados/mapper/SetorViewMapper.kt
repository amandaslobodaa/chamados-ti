package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.SetorView
import projeto.api_chamados.model.Setor

@Component
class SetorViewMapper : Mapper<Setor, SetorView> {
    override fun map(i: Setor): SetorView {
        return SetorView(
            setorId = i.setorId,
            nome = i.nome,
            ativo = i.ativo
        )
    }
}
