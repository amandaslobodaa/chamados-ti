package projeto.api_chamados.model

import jakarta.persistence.*

@Entity
@Table(name = "categoria")
class Categoria(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "categoria_id")
    val categoriaId: Long = 0,
    @Column(name = "nome", length = 80, unique = true, nullable = false)
    var nome: String,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prioridade_padrao_id", nullable = false)
    var prioridadePadrao: Prioridade,
    @Column(name = "ativo", nullable = false)
    var ativo: Boolean = true
)
