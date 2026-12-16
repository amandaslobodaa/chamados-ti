package projeto.api_chamados.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "chamado")
class Chamado(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chamado_id")
    val chamadoId: Long = 0,
    @Column(name = "numero", length = 10, unique = true, nullable = false)
    val numero: String,
    @Column(name = "titulo", length = 120, nullable = false)
    var titulo: String,
    @Column(name = "descricao", nullable = false, columnDefinition = "text")
    var descricao: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    var status: Status,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    var categoria: Categoria,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prioridade_id", nullable = false)
    var prioridade: Prioridade,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitante_id", nullable = false)
    var solicitante: Usuario,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id", nullable = false)
    var registradoPor: Usuario,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id")
    var responsavel: Usuario? = null,
    @Column(name = "aberto_em", nullable = false)
    var abertoEm: OffsetDateTime = OffsetDateTime.now(),
    @Column(name = "prazo_primeira_resposta", nullable = false)
    var prazoPrimeiraResposta: OffsetDateTime,
    @Column(name = "prazo_solucao", nullable = false)
    var prazoSolucao: OffsetDateTime,
    @Column(name = "primeira_resposta_em")
    var primeiraRespostaEm: OffsetDateTime? = null,
    @Column(name = "resolvido_em")
    var resolvidoEm: OffsetDateTime? = null,
    @Column(name = "fechado_em")
    var fechadoEm: OffsetDateTime? = null,
    @Column(name = "solucao", columnDefinition = "text")
    var solucao: String? = null,
    @Column(name = "motivo_cancelamento", length = 500)
    var motivoCancelamento: String? = null,
    @Column(name = "cancelado_em")
    var canceladoEm: OffsetDateTime? = null,
    @Column(name = "avaliacao_nota")
    var avaliacaoNota: Short? = null,
    @Column(name = "avaliacao_comentario", length = 500)
    var avaliacaoComentario: String? = null,
    @Column(name = "avaliado_em")
    var avaliadoEm: OffsetDateTime? = null,
    @Version
    @Column(name = "version", nullable = false)
    var version: Int = 0
)
