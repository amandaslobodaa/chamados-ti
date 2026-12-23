package projeto.api_chamados.services

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import projeto.api_chamados.dto.MudarSenha
import projeto.api_chamados.dto.NovoUsuario
import projeto.api_chamados.dto.UsuarioView
import projeto.api_chamados.exceptions.RecursoNaoEncontradoException
import projeto.api_chamados.exceptions.RegraNegocioException
import projeto.api_chamados.mapper.UsuarioMapper
import projeto.api_chamados.mapper.UsuarioViewMapper
import projeto.api_chamados.repository.SetorRepository
import projeto.api_chamados.repository.UsuarioRepository

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val setorRepository: SetorRepository,
    private val usuarioViewMapper: UsuarioViewMapper,
    private val usuarioMapper: UsuarioMapper,
    private val passwordEncoder: PasswordEncoder
) {

    fun buscarPorId(id: Long): UsuarioView {
        val usuario =
            usuarioRepository.findById(id).orElseThrow { (RecursoNaoEncontradoException("Usuário não encontrado")) }
        return usuarioViewMapper.map(usuario)
    }

    fun listarUsuarios(paginacao: Pageable): Page<UsuarioView> {
        return usuarioRepository.findAll(paginacao)
            .map { usuarioViewMapper.map(it) }
    }

    @Transactional
    fun cadastrarUsuario(novoUsuario: NovoUsuario): UsuarioView {
        val usuarioExiste = usuarioRepository.findByEmail(novoUsuario.email)
        if (usuarioExiste != null) {
            throw RegraNegocioException("USUARIO_DUPLICADO", "Usuário já existente")
        } else {
            val setor = setorRepository.findById(novoUsuario.setor)
                .orElseThrow { RecursoNaoEncontradoException("Setor não encontrado") }
            val senhaHash = passwordEncoder.encode(novoUsuario.senha)

            val usuario = usuarioMapper.map(novoUsuario, setor, senhaHash!!)
            val usuarioAdicionado = usuarioRepository.save(usuario)
            return usuarioViewMapper.map(usuarioAdicionado)
        }
    }

    @Transactional
    fun atualizarUsuario(id: Long, novoUsuario: NovoUsuario): UsuarioView {
        val usuario =
            usuarioRepository.findById(id).orElseThrow { (RecursoNaoEncontradoException("Usuário não encontrado")) }
        val usuarioExiste = usuarioRepository.findByEmail(novoUsuario.email)

        if (usuarioExiste != null && usuarioExiste.usuarioId != usuario.usuarioId) {
            throw RegraNegocioException("USUARIO_DUPLICADO", "Usuário já existente")
        } else {
            val setor = setorRepository.findById(novoUsuario.setor)
                .orElseThrow { RecursoNaoEncontradoException("Setor não encontrado") }

            usuario.nome = novoUsuario.nome
            usuario.email = novoUsuario.email
            usuario.senha = passwordEncoder.encode(novoUsuario.senha)!!
            usuario.perfil = novoUsuario.perfil
            usuario.setor = setor
            usuario.ativo = novoUsuario.ativo

            val usuarioAtualizado = usuarioRepository.save(usuario)
            return usuarioViewMapper.map(usuarioAtualizado)
        }
    }

    fun mudarSenha(emailLogado: String, dados: MudarSenha) {
        val usuario = usuarioRepository.findByEmail(emailLogado)
            ?: throw RecursoNaoEncontradoException("Usuário não encontrado")

        if (!passwordEncoder.matches(dados.senhaAtual, usuario.senha)) {
            throw RegraNegocioException("SENHA_INCORRETA", "Senha incorreta")
        }
        if (passwordEncoder.matches(dados.novaSenha, usuario.senha)) {
            throw RegraNegocioException("SENHA_IGUAL", "A nova senha deve ser diferente da atual")
        }
        usuario.senha = passwordEncoder.encode(dados.novaSenha)!!
    }
}