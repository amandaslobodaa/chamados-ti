package projeto.api_chamados.model

import jakarta.persistence.*

@Entity
@Table(name = "sequencia_chamado")
class SequenciaChamado(
    @Id
    @Column(name = "ano")
    val ano: Int,
    @Column(name = "ultimo_numero", nullable = false)
    var ultimoNumero: Int
)