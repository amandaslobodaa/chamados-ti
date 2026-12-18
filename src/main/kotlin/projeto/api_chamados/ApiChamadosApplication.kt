package projeto.api_chamados

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ApiChamadosApplication

fun main(args: Array<String>) {
    runApplication<ApiChamadosApplication>(*args)
}
