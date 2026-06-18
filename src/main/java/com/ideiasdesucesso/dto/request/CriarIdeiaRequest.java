package com.ideiasdesucesso.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarIdeiaRequest(

        @NotBlank(message = "titulo é obrigatório")
        @Size(min = 5, max = 150, message = "titulo deve ter entre 5 e 150 caracteres")
        String titulo,

        @NotBlank(message = "descricao é obrigatória")
        @Size(min = 20, max = 2000, message = "descricao deve ter entre 20 e 2000 caracteres")
        String descricao) {
}
