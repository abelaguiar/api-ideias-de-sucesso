package com.ideiasdesucesso.unit.service;

import com.ideiasdesucesso.dto.request.CadastroUsuarioRequest;
import com.ideiasdesucesso.dto.request.LoginRequest;
import com.ideiasdesucesso.dto.response.TokenResponse;
import com.ideiasdesucesso.dto.response.UsuarioResponse;
import com.ideiasdesucesso.exception.EmailAlreadyExistsException;
import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.repository.UsuarioRepository;
import com.ideiasdesucesso.security.JwtTokenProvider;
import com.ideiasdesucesso.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider tokenProvider;

    @InjectMocks
    private AuthService authService;

    @Test
    void cadastrarComDadosValidosRetornaUsuario() {
        CadastroUsuarioRequest request = new CadastroUsuarioRequest("Maria Silva", "maria@email.com", "senha1234");
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(passwordEncoder.encode("senha1234")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse response = authService.cadastrar(request);

        assertThat(response.nome()).isEqualTo("Maria Silva");
        assertThat(response.email()).isEqualTo("maria@email.com");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void cadastrarComEmailDuplicadoLancaExcecao() {
        CadastroUsuarioRequest request = new CadastroUsuarioRequest("Maria", "maria@email.com", "senha1234");
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.cadastrar(request))
                .isInstanceOf(EmailAlreadyExistsException.class);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void loginComCredenciaisValidasRetornaToken() {
        Usuario usuario = new Usuario("Maria", "maria@email.com", "hash");
        when(usuarioRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senha1234", "hash")).thenReturn(true);
        when(tokenProvider.gerarToken(any(), anyString())).thenReturn("jwt-token");
        when(tokenProvider.calcularExpiracao()).thenReturn(Instant.now().plusSeconds(3600));

        TokenResponse response = authService.autenticar(new LoginRequest("maria@email.com", "senha1234"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.tipo()).isEqualTo("Bearer");
    }

    @Test
    void loginComSenhaIncorretaLancaExcecao() {
        Usuario usuario = new Usuario("Maria", "maria@email.com", "hash");
        when(usuarioRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.autenticar(new LoginRequest("maria@email.com", "errada")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void loginComEmailInexistenteLancaExcecao() {
        when(usuarioRepository.findByEmail("naoexiste@email.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.autenticar(new LoginRequest("naoexiste@email.com", "senha1234")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
