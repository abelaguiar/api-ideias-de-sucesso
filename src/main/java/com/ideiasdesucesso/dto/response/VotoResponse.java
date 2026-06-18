package com.ideiasdesucesso.dto.response;

import java.util.UUID;

public record VotoResponse(UUID ideiaId, int totalVotos, String mensagem) {

    public static VotoResponse sucesso(UUID ideiaId, int totalVotos) {
        return new VotoResponse(ideiaId, totalVotos, "Voto registrado com sucesso");
    }
}
