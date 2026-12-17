package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Chamado

@Repository
interface ChamadoRepository : JpaRepository<Chamado, Long>, JpaSpecificationExecutor<Chamado>