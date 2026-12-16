package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.UsuarioView
import projeto.api_chamados.model.Usuario

@Component
class UsuarioViewMapper : Mapper<Usuario, UsuarioView> {
    override fun map(i: Usuario): UsuarioView {
        return UsuarioView(
            usuarioId = i.usuarioId,
            nome = i.nome
        )
    }
}
