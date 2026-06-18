CREATE TABLE ideias (
    id            UUID         NOT NULL DEFAULT gen_random_uuid(),
    titulo        VARCHAR(150) NOT NULL,
    descricao     TEXT         NOT NULL,
    usuario_id    UUID         NOT NULL,
    total_votos   INTEGER      NOT NULL DEFAULT 0,
    criado_em     TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMP    NOT NULL DEFAULT NOW(),
    CONSTRAINT ideias_pkey PRIMARY KEY (id),
    CONSTRAINT ideias_usuario_id_fkey FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_ideias_total_votos ON ideias (total_votos DESC);
CREATE INDEX idx_ideias_usuario_id ON ideias (usuario_id);
