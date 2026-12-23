package projeto.api_chamados.exceptions

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component

private fun mensagemErro(response: HttpServletResponse, status: Int, codigo: String, mensagem: String){
    response.status = status
    response.contentType = "application/json;charset=UTF-8"
    response.writer.write("""{"status":$status,"codigo":"$codigo","mensagem":"$mensagem"}""")
}

@Component
class EntryPointJson : AuthenticationEntryPoint {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) {
        mensagemErro(response, 401, "NAO_AUTENTICADO", "Faça login para acessar este recurso")
    }
}

@Component
class AcessoNegado: AccessDeniedHandler{
    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) {
        mensagemErro(response, 403, "ACESSO_NEGADO", "Você não tem permissão para esse recurso")
    }
}