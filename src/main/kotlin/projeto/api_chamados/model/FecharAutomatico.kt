package projeto.api_chamados.model

import org.springframework.scheduling.annotation.Scheduled
import projeto.api_chamados.services.ChamadoService

class FecharAutomatico(
    private val service: ChamadoService
) {
    @Scheduled(cron = "0 0 * * * *")
    fun executar(){
        service.fecharResolvidos()
    }
}