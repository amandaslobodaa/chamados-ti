package projeto.api_chamados.exceptions

import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.orm.ObjectOptimisticLockingFailureException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import projeto.api_chamados.dto.CampoErroView
import projeto.api_chamados.dto.ErroView

@RestControllerAdvice
class TratamentoErros {
    private val log = LoggerFactory.getLogger(TratamentoErros::class.java)

    @ExceptionHandler(RegraNegocioException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    fun regraNegocio(e: RegraNegocioException) = ErroView(
        status = HttpStatus.UNPROCESSABLE_CONTENT.value(),
        codigo = e.regra,
        mensagem = e.message ?: "Regra de negócio violada"
    )

    @ExceptionHandler(AccessDeniedException::class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    fun acessoNegado(e: AccessDeniedException) = ErroView(
        status = HttpStatus.FORBIDDEN.value(),
        codigo = "ACESSO_NEGADO",
        mensagem = "Você não tem permissão para esse recurso"
    )

    @ExceptionHandler(RecursoNaoEncontradoException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun naoEncontrado(e: RecursoNaoEncontradoException) = ErroView(
        status = HttpStatus.NOT_FOUND.value(),
        codigo = "NAO_ENCONTRADO",
        mensagem = e.message ?: "Cadastro não encontrado"
    )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun validacao(e: MethodArgumentNotValidException) = ErroView(
        status = HttpStatus.BAD_REQUEST.value(),
        codigo = "VALIDACAO",
        mensagem = "Erro de validação",
        campos = e.bindingResult.fieldErrors.map {
            CampoErroView(it.field, it.defaultMessage ?: "Valor inválido")
        }
    )

    @ExceptionHandler(AuthenticationException::class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    fun credenciaisInvalidas(e: AuthenticationException) = ErroView(
        status = HttpStatus.UNAUTHORIZED.value(),
        codigo = "CREDENCIAIS_INVALIDAS",
        mensagem = "Email ou senha inválidos"
    )

    @ExceptionHandler(HttpMessageNotReadableException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun jsonInvalido(e: HttpMessageNotReadableException) = ErroView(
        status = HttpStatus.BAD_REQUEST.value(),
        codigo = "JSON_INVALIDO",
        mensagem = "Corpo da requisição inválido"
    )

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun parametroInvalido(e: MethodArgumentTypeMismatchException) = ErroView(
        status = HttpStatus.BAD_REQUEST.value(),
        codigo = "PARAMETRO_INVALIDO",
        mensagem = "Valor inválido"
    )

    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun duplicado(e: DataIntegrityViolationException) = ErroView(
        status = HttpStatus.CONFLICT.value(),
        codigo = "DUPLICADO",
        mensagem = "Já existe um registro com esses dados"
    )

    @ExceptionHandler(ObjectOptimisticLockingFailureException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun conflito(e: ObjectOptimisticLockingFailureException) = ErroView(
        status = HttpStatus.CONFLICT.value(),
        codigo = "CONFLITO",
        mensagem = "O registro foi alterado por outra pessoa"
    )

    @ExceptionHandler(MaxUploadSizeExceededException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    fun arquivoGrande(e: MaxUploadSizeExceededException) = ErroView(
        status = HttpStatus.UNPROCESSABLE_CONTENT.value(),
        codigo = "RN-018",
        mensagem = "O arquivo deve ter no máximo 5MB"
    )

    @ExceptionHandler(Exception::class)
    fun erroGenerico(e: Exception): ResponseEntity<ErroView> {
        if (e is ErrorResponse) {
            val status = e.statusCode
            return ResponseEntity.status(status).body(
                ErroView(
                    status.value(), "ERRO_REQUISICAO", e.body.detail ?: "Requisição inválida"
                )
            )
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ErroView(
                500, "ERRO_INTERNO", "Erro interno. Tente novamente mais tarde."
            )
        )
    }
}
