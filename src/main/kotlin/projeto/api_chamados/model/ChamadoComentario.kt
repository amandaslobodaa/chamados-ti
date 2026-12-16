package projeto.api_chamados.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "chamado_comentario")
class ChamadoComentario(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chamado_comentario_id")
    val chamadoComentarioId: Long = 0,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chamado_id", nullable = false)
    var chamado: Chamado,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_id", nullable = false)
    var autor: Usuario,
    @Column(name = "texto", nullable = false, columnDefinition = "text")
    var texto: String,
    @Column(name = "interno", nullable = false)
    var interno: Boolean = false,
    @Column(name = "criado_em", nullable = false)
    var criadoEm: OffsetDateTime = OffsetDateTime.now()
)