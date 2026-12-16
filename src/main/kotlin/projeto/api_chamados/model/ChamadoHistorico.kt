package projeto.api_chamados.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.OffsetDateTime

@Entity
@Table(name = "chamado_historico")
class ChamadoHistorico(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chamado_historico_id")
    val chamadoHistoricoId: Long = 0,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chamado_id", nullable = false)
    val chamado: Chamado,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    var usuario: Usuario? = null,
    @Enumerated(EnumType.STRING)
    @Column(name = "campo", nullable = false)
    var campo: Campo,
    @Column(name = "valor_anterior", length = 100)
    var valorAnterior: String? = null,
    @Column(name = "valor_novo", length = 100, nullable = false)
    var valorNovo: String,
    @Column(name = "observacao", length = 500)
    var observacao: String? = null,
    @Column(name = "criado_em", nullable = false)
    var criadoEm: OffsetDateTime = OffsetDateTime.now(),
)