package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoComentario

interface ChamadoComentarioRepository : JpaRepository<ChamadoComentario, Long> {
    fun findByChamadoOrderByCriadoEmAsc(chamado: Chamado): List<ChamadoComentario>

    fun findByChamadoAndInternoFalseOrderByCriadoEmAsc(chamado: Chamado): List<ChamadoComentario>
}