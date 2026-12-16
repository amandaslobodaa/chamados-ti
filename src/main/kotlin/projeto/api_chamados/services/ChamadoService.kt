package projeto.api_chamados.services

import org.springframework.stereotype.Service
import projeto.api_chamados.dto.ChamadoView
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.mapper.CategoriaViewMapper
import projeto.api_chamados.mapper.ChamadoViewMapper
import projeto.api_chamados.repository.ChamadoRepository

@Service
class ChamadoService(
    private val repository: ChamadoRepository,
    private val chamadoViewMapper: ChamadoViewMapper,
    private val chamadoMapper: ChamadoViewMapper
) {

    fun buscarChamadoPorId(id: Long): ChamadoView{
        val chamado = repository.findById(id).orElseThrow { RecursoNaoEncontradoException("Chamado não encontrado") }
        return chamadoViewMapper.map(chamado)
    }
}