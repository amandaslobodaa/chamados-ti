package projeto.api_chamados.mapper

import org.springframework.stereotype.Component
import projeto.api_chamados.dto.NovoUsuario
import projeto.api_chamados.model.Setor
import projeto.api_chamados.model.Usuario

@Component
class UsuarioMapper {
    fun map(i: NovoUsuario, setor: Setor, senhaHash: String): Usuario {
        return Usuario(
            nome = i.nome,
            email = i.email,
            senha = senhaHash,
            perfil = i.perfil,
            setor = setor,
            ativo = i.ativo
        )
    }
}