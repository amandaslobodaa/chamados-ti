package projeto.api_chamados.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "prioridade")
class Prioridade(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prioridade_id")
    val prioridadeId: Long = 0,
    @Column(name = "nome", length = 40, unique = true, nullable = false)
    var nome: String,
    @Column(name = "ordem", nullable = false)
    var ordem: Int,
    @Column(name = "horas_primeira_resposta", nullable = false)
    var horasPrimeiraResposta: Int,
    @Column(name = "horas_solucao", nullable = false)
    var horasSolucao: Int,
    @Column(name = "ativo", nullable = false)
    var ativo: Boolean = true
)