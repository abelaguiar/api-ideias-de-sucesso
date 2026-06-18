package com.ideiasdesucesso.service;

import com.ideiasdesucesso.dto.request.CadastroUsuarioRequest;
import com.ideiasdesucesso.dto.request.LoginRequest;
import com.ideiasdesucesso.dto.response.AutorResponse;
import com.ideiasdesucesso.dto.response.TokenResponse;
import com.ideiasdesucesso.dto.response.UsuarioResponse;
import com.ideiasdesucesso.exception.EmailAlreadyExistsException;
import com.ideiasdesucesso.model.Usuario;
import com.ideiasdesucesso.repository.UsuarioRepository;
import com.ideiasdesucesso.security.JwtTokenProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public UsuarioResponse cadastrar(CadastroUsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("E-mail já cadastrado: " + request.email());
        }
        Usuario usuario = new Usuario(
                request.nome(),
                request.email(),
                passwordEncoder.encode(request.senha()));
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public TokenResponse autenticar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Credenciais inválidas"));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        String token = tokenProvider.gerarToken(usuario.getId(), usuario.getEmail());
        return TokenResponse.bearer(token, tokenProvider.calcularExpiracao(), AutorResponse.from(usuario));
    }
}
