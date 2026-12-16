package projeto.api_chamados.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "chamado_pausa")
class ChamadoPausa(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chamado_pausa_id")
    val chamadoPausaId: Long = 0,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chamado_id", nullable = false)
    var chamado: Chamado,
    @Column(name = "inicio", nullable = false)
    var inicio: OffsetDateTime,
    @Column(name = "fim")
    var fim: OffsetDateTime? = null,
)