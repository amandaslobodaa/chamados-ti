package projeto.api_chamados.mapper

interface Mapper<I, O> {
    fun map(from: I): O
}
