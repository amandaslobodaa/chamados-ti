package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.UsuarioDetalhesView
import projeto.api_chamados.model.Usuario

@Component
class UsuarioDetalhesViewMapper(
    private val setorViewMapper: SetorViewMapper
) : Mapper<Usuario, UsuarioDetalhesView> {
    override fun map(i: Usuario): UsuarioDetalhesView {
        return UsuarioDetalhesView(
            usuarioId = i.usuarioId,
            nome = i.nome,
            email = i.email,
            perfil = i.perfil,
            setor = setorViewMapper.map(i.setor),
            ativo = i.ativo,
            criadoEm = i.criadoEm
        )
    }
}
