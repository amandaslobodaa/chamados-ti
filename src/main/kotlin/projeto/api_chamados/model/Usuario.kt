package projeto.api_chamados.model

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(name = "usuario")
class Usuario(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_id")
    val usuarioId: Long = 0,
    @Column(name = "nome", length = 120, nullable = false)
    var nome: String,
    @Column(name = "email", length = 160, unique = true, nullable = false)
    var email: String,
    @Column(name = "senha_hash", length = 100, nullable = false)
    var senha: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "perfil", nullable = false)
    var perfil: Perfil,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "setor_id", nullable = false)
    var setor: Setor,
    @Column(name = "ativo", nullable = false)
    var ativo: Boolean = true,
    @Column(name = "criado_em", nullable = false)
    var criadoEm: OffsetDateTime = OffsetDateTime.now(),
)