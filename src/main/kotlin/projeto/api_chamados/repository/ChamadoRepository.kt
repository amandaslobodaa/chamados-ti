package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.Status
import java.time.OffsetDateTime

@Repository
interface ChamadoRepository : JpaRepository<Chamado, Long>, JpaSpecificationExecutor<Chamado> {
    fun findByStatusAndResolvidoEmBefore(status: Status, limite: OffsetDateTime): List<Chamado>
}