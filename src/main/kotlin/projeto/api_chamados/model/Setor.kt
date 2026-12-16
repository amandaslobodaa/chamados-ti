package projeto.api_chamados.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.intellij.lang.annotations.Identifier

@Entity
@Table(name = "setor")
class Setor(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "setor_id")
    val setorId: Long = 0,
    @Column(name = "nome", length = 80, unique = true, nullable = false)
    var nome: String,
    @Column(name = "ativo", nullable = false)
    var ativo: Boolean = true
)
