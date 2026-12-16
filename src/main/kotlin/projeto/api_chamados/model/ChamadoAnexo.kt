package projeto.api_chamados.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "chamado_anexo")
class ChamadoAnexo(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chamado_anexo_id")
    val chamadoAnexoId: Long = 0,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chamado_id", nullable = false)
    val chamado: Chamado,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enviado_por_id", nullable = false)
    var enviadoPor: Usuario,
    @Column(name = "nome_original", length = 200, nullable = false)
    var nomeOriginal: String,
    @Column(name = "tipo_conteudo", length = 50, nullable = false)
    var tipoConteudo: String,
    @Column(name = "tamanho_bytes", nullable = false)
    var tamanhoBytes: Long,
    @Column(name = "caminho", length = 300, nullable = false)
    var caminho: String,
    @Column(name = "criado_em", nullable = false)
    var criadoEm: OffsetDateTime = OffsetDateTime.now(),
)