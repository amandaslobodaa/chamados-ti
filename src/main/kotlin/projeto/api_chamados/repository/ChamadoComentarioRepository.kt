package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoComentario

interface ChamadoComentarioRepository : JpaRepository<ChamadoComentario, Long> {
    fun findByChamado(chamado: Chamado): List<ChamadoComentario>

    fun findByChamadoInterno(chamado: Chamado): List<ChamadoComentario>
}