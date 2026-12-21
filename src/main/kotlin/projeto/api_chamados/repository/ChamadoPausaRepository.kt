package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Chamado
import projeto.api_chamados.model.ChamadoPausa
import java.time.OffsetDateTime

@Repository
interface ChamadoPausaRepository : JpaRepository<ChamadoPausa, Long> {
    fun findByChamado(chamado: Chamado): List<ChamadoPausa>
    fun findByChamadoAndFimIsNull(chamado: Chamado): ChamadoPausa?

    @Query(
        """
        select p from ChamadoPausa p join fetch p.chamado c where c.abertoEm >= :inicio and c.abertoEm <= :fim and p.fim is not null
        """
    )
    fun buscarFechadasNoPeriodo(
        @Param("inicio") inicio: OffsetDateTime,
        @Param("fim") fim: OffsetDateTime
    ): List<ChamadoPausa>
}