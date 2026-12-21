package projeto.api_chamados.dto

import java.time.OffsetDateTime

data class PainelView(
    val inicio: OffsetDateTime,
    val fim: OffsetDateTime,
    val totalChamados: Long,
    val totalStatus: List<TotalStatusView>,
    val totalCategorias: List<TotalCategoriaView>,
    val sla: SLAView,
    val atrasados: List<ChamadoAtrasadoView>,
    val tecnicos: List<IndicadorTecnicoView>
)
