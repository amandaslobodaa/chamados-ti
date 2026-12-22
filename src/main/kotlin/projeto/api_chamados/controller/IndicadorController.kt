package projeto.api_chamados.controller

import io.swagger.v3.oas.annotations.security.SecurityRequirement
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import projeto.api_chamados.dto.PainelView
import projeto.api_chamados.services.IndicadorService
import java.time.OffsetDateTime

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/indicadores")
class IndicadorController(
    private val service: IndicadorService
) {
    @GetMapping
    fun gerarPainelIndicador(
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) inicio: OffsetDateTime?,
        @RequestParam(required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) fim: OffsetDateTime?
    ): PainelView {
        return service.gerarPainelIndicador(inicio, fim)
    }
}