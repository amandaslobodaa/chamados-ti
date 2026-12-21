package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoAnexo

interface ChamadoAnexoRepository : JpaRepository<ChamadoAnexo, Long> {
    fun findByChamadoOrderByCriadoEmAsc(chamado: Chamado): List<ChamadoAnexo>
    fun countByChamado(chamado: Chamado): Long
}