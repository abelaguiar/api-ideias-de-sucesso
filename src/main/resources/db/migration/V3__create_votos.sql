CREATE TABLE votos (
    id         UUID      NOT NULL DEFAULT gen_random_uuid(),
    usuario_id UUID      NOT NULL,
    ideia_id   UUID      NOT NULL,
    criado_em  TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT votos_pkey PRIMARY KEY (id),
    CONSTRAINT votos_usuario_id_fkey FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE,
    CONSTRAINT votos_ideia_id_fkey FOREIGN KEY (ideia_id)
        REFERENCES ideias (id) ON DELETE CASCADE,
    CONSTRAINT votos_usuario_ideia_key UNIQUE (usuario_id, ideia_id)
);

CREATE INDEX idx_votos_usuario_id ON votos (usuario_id);
CREATE INDEX idx_votos_ideia_id ON votos (ideia_id);
