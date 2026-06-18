package com.ideiasdesucesso.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroUsuarioRequest(

        @NotBlank(message = "nome é obrigatório")
        @Size(min = 2, max = 100, message = "nome deve ter entre 2 e 100 caracteres")
        String nome,

        @NotBlank(message = "email é obrigatório")
        @Email(message = "email deve ter formato válido")
        @Size(max = 150, message = "email deve ter no máximo 150 caracteres")
        String email,

        @NotBlank(message = "senha é obrigatória")
        @Size(min = 8, max = 100, message = "senha deve ter no mínimo 8 caracteres")
        String senha) {
}
