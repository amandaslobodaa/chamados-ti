package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.Status
import projeto.api_chamados.model.Usuario
import java.time.OffsetDateTime

@Repository
interface ChamadoRepository : JpaRepository<Chamado, Long>, JpaSpecificationExecutor<Chamado> {
    fun findByStatusAndResolvidoEmBefore(status: Status, limite: OffsetDateTime): List<Chamado>

    @Query(
        """ select c from Chamado c join fetch c.categoria left join fetch c.responsavel where c.abertoEm >= :inicio and c.abertoEm <= :fim
        """
    )
    fun buscarEmPeriodo(@Param("inicio") inicio: OffsetDateTime, @Param("fim") fim: OffsetDateTime): List<Chamado>
    fun countByResponsavelAndStatusIn(responsavel: Usuario, status: Collection<Status>): Long
}
