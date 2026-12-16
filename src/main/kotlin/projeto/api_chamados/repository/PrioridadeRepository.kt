package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Prioridade

@Repository
interface PrioridadeRepository : JpaRepository<Prioridade, Long> {
    fun findByNome(nome: String): Prioridade?
}