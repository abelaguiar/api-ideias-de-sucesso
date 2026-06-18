package com.ideiasdesucesso.dto.response;

import com.ideiasdesucesso.model.Usuario;

import java.util.UUID;

public record AutorResponse(UUID id, String nome) {

    public static AutorResponse from(Usuario usuario) {
        return new AutorResponse(usuario.getId(), usuario.getNome());
    }
}
