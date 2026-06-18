package com.ideiasdesucesso.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "email é obrigatório")
        @Email(message = "email deve ter formato válido")
        String email,

        @NotBlank(message = "senha é obrigatória")
        String senha) {
}
