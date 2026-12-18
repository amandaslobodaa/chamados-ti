package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoPausa

@Repository
interface ChamadoPausaRepository : JpaRepository<ChamadoPausa, Long> {
    fun findByChamado(chamado: Chamado): List<ChamadoPausa>
    fun findByChamadoAndFimIsNull(chamado: Chamado): ChamadoPausa?
}