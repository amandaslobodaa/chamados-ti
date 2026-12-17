package projeto.api_chamados.repository

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.SequenciaChamado

@Repository
interface SequenciaChamadoRepository : JpaRepository<SequenciaChamado, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SequenciaChamado s where s.ano =: ano")
    fun buscar(@Param("ano") ano: Long): SequenciaChamado
}