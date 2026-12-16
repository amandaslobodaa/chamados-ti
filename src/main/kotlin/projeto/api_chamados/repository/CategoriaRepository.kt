package projeto.api_chamados.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import projeto.api_chamados.model.Categoria

@Repository
interface CategoriaRepository : JpaRepository<Categoria, Long> {
    fun findByNome(nome: String): Categoria?
    fun findByAtivo(ativo: Boolean, paginacao: Pageable): Page<Categoria>
}