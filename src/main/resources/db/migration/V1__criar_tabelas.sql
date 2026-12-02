CREATE TABLE pedidos (
    id BIGSERIAL PRIMARY KEY,
    external_id VARCHAR(80) NOT NULL UNIQUE,
    cliente_nome VARCHAR(120) NOT NULL,
    cliente_email VARCHAR(160) NOT NULL,
    valor_total NUMERIC(12,2) NOT NULL CHECK (valor_total > 0),
    status VARCHAR(20) NOT NULL,
    tentativas INTEGER NOT NULL DEFAULT 0,
    erp_codigo VARCHAR(80),
    ultimo_erro VARCHAR(500),
    simular_falha BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em TIMESTAMP NOT NULL,
    atualizado_em TIMESTAMP NOT NULL
);
CREATE TABLE eventos_integracao (
    id BIGSERIAL PRIMARY KEY,
    pedido_id BIGINT NOT NULL REFERENCES pedidos(id),
    tipo VARCHAR(30) NOT NULL,
    mensagem VARCHAR(500) NOT NULL,
    criado_em TIMESTAMP NOT NULL
);
CREATE INDEX idx_eventos_pedido ON eventos_integracao(pedido_id, criado_em);
