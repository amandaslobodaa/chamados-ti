//package projeto.api_chamados.mapper
//
//import org.springframework.stereotype.Component
//import projeto.api_chamados.dto.NovoChamado
//import projeto.api_chamados.model.Chamado
//import projeto.api_chamados.model.Status
//
//@Component
//class ChamadoMapper {
//    fun map(i: NovoChamado, numero: String, status: Status): Chamado {
//        return Chamado(
//            numero = numero,
//            titulo = i.titulo,
//            descricao = i.descricao,
//            status = status,
//            nomeCategoria = i.nomeCategoria,
//            avaliacaoNota = i.avaliacaoNota!!,
//            avaliacaoComentario = i.avaliacaoComentario!!
//        )
//    }
//}