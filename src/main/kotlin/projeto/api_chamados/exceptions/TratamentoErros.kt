package projeto.api_chamados.exceptions

import org.springframework.http.HttpStatus
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import projeto.api_chamados.dto.CampoErroView
import projeto.api_chamados.dto.ErroView

@RestControllerAdvice
class TratamentoErros {

    @ExceptionHandler(RegraNegocioException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    fun regraNegocio(e: RegraNegocioException) = ErroView( //422
        status = HttpStatus.UNPROCESSABLE_CONTENT.value(),
        codigo = e.regra,
        mensagem = "Regra de negócio violada"
    )

    @ExceptionHandler(AccessDeniedException::class)
    @ResponseStatus(HttpStatus.FORBIDDEN) //403
    fun acessoNegado(e: AccessDeniedException) = ErroView(
        status = HttpStatus.FORBIDDEN.value(),
        codigo = "ACESSO_NEGADO",
        mensagem = "Você não tem permissão para esse recurso"
    )

    @ExceptionHandler(RecursoNaoEncontradoException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND) //404
    fun naoEncontrado(e: RecursoNaoEncontradoException) = ErroView(
        status = HttpStatus.NOT_FOUND.value(),
        codigo = "NAO_ENCONTRADO",
        mensagem = "Cadastro não encontrado"
    )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) //400
    fun validacao(e: MethodArgumentNotValidException) = ErroView(
        status = HttpStatus.BAD_REQUEST.value(),
        codigo = "VALIDACAO",
        mensagem = "Erro de validação",
        campo = e.bindingResult.fieldErrors.map {
            CampoErroView(it.field, it.defaultMessage ?: "Valor inválido") //erro da validação
        }
    )

    @ExceptionHandler(AuthenticationException::class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED) //quando erra email ou senha
    fun credenciaisInvalidas(e: AuthenticationException) = ErroView(
        status = HttpStatus.UNAUTHORIZED.value(),
        codigo = "CREDENCIAIS_INVALIDAS",
        mensagem = "Email ou senha inválidos"
    )

}
