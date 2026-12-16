package projeto.api_chamados

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

fun main() {
    println(BCryptPasswordEncoder().encode("Admin@123"))
}