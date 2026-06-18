package com.ideiasdesucesso.unit.security;

import com.ideiasdesucesso.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    private static final String SECRET = "secret-de-teste-com-no-minimo-32-bytes-ok!!";

    private final JwtTokenProvider provider = new JwtTokenProvider(SECRET, 3_600_000L);

    @Test
    void gerarTokenRetornaTokenNaoVazio() {
        String token = provider.gerarToken(UUID.randomUUID(), "maria@email.com");
        assertThat(token).isNotBlank();
    }

    @Test
    void extrairEmailRetornaEmailCorreto() {
        String token = provider.gerarToken(UUID.randomUUID(), "maria@email.com");
        assertThat(provider.extrairEmail(token)).isEqualTo("maria@email.com");
    }

    @Test
    void extrairUsuarioIdRetornaIdCorreto() {
        UUID id = UUID.randomUUID();
        String token = provider.gerarToken(id, "maria@email.com");
        assertThat(provider.extrairUsuarioId(token)).isEqualTo(id);
    }

    @Test
    void validarTokenGeradoRetornaTrue() {
        String token = provider.gerarToken(UUID.randomUUID(), "maria@email.com");
        assertThat(provider.validar(token)).isTrue();
    }

    @Test
    void validarTokenExpiradoRetornaFalse() {
        JwtTokenProvider providerExpirado = new JwtTokenProvider(SECRET, -1L);
        String token = providerExpirado.gerarToken(UUID.randomUUID(), "maria@email.com");
        assertThat(providerExpirado.validar(token)).isFalse();
    }

    @Test
    void validarTokenComSecretDiferenteRetornaFalse() {
        String token = provider.gerarToken(UUID.randomUUID(), "maria@email.com");
        JwtTokenProvider outroProvider =
                new JwtTokenProvider("outro-secret-completamente-diferente-32b!!", 3_600_000L);
        assertThat(outroProvider.validar(token)).isFalse();
    }

    @Test
    void validarTokenInvalidoRetornaFalse() {
        assertThat(provider.validar("nao-e-um-token")).isFalse();
    }
}
