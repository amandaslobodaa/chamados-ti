package projeto.api_chamados.service

import projeto.api_chamados.criarEntidadeUsuario
import projeto.api_chamados.services.UsuarioDetails
import kotlin.test.Test
import kotlin.test.assertFalse

class UsuarioDetailsTest {

    @Test
    fun `RN-021 usuario inativo nao faz login`(){
        val usuarioInativo = criarEntidadeUsuario(usuarioId = 4, ativo = false)

        assertFalse(UsuarioDetails(usuarioInativo).isEnabled())
    }
}