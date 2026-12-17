package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoHistorico

interface ChamadoHistoricoRepository : JpaRepository<ChamadoHistorico, Long> {
    fun findByChamadoOrder(chamado: Chamado): List<ChamadoHistorico>
}