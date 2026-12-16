package projeto.api_chamados.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Setor

@Repository
interface SetorRepository: JpaRepository<Setor, Long> {
    fun findByNome(nome: String): Setor?
}