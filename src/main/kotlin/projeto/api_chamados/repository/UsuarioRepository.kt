package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Usuario

@Repository
interface UsuarioRepository : JpaRepository<Usuario, Long> {

    fun findByNome(nome: String): Usuario?
    fun findByEmail(email: String): Usuario?
}