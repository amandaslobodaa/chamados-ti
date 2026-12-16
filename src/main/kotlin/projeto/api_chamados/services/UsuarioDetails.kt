package projeto.api_chamados.services

import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import projeto.api_chamados.model.Usuario

class UsuarioDetails(val usuario: Usuario) : UserDetails {
    override fun getAuthorities() = listOf(SimpleGrantedAuthority("ROLE_${usuario.perfil.name}"))

    override fun getPassword() = usuario.senha

    override fun getUsername() = usuario.email

    override fun isAccountNonExpired() = true

    override fun isAccountNonLocked() = true

    override fun isCredentialsNonExpired() = true

    override fun isEnabled() = usuario.ativo
}