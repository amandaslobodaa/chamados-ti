package projeto.api_chamados.exceptions

class RegraNegocioException(val regra: String, mensagem: String) : RuntimeException(mensagem) {
}