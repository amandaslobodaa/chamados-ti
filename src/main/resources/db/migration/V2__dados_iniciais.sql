CREATE TABLE setor
(
    setor_id BIGSERIAL PRIMARY KEY,
    nome     VARCHAR(80) UNIQUE   NOT NULL,
    ativo    BOOLEAN DEFAULT TRUE NOT NULL
);


CREATE TABLE usuario
(
    usuario_id BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(120)                          NOT NULL,
    email      VARCHAR(160) UNIQUE                   NOT NULL,
    senha_hash VARCHAR(100)                          NOT NULL,
    perfil     VARCHAR(20)                           NOT NULL CHECK (perfil IN ('SOLICITANTE', 'TECNICO', 'ADMIN')),
    setor_id   BIGINT                                NOT NULL REFERENCES setor (setor_id),
    ativo      BOOLEAN     DEFAULT TRUE              NOT NULL,
    criado_em  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE prioridade
(
    prioridade_id           BIGSERIAL PRIMARY KEY,
    nome                    VARCHAR(40) UNIQUE   NOT NULL,
    ordem                   INT                  NOT NULL,
    horas_primeira_resposta INT                  NOT NULL CHECK (horas_primeira_resposta > 0),
    horas_solucao           INT                  NOT NULL CHECK (horas_solucao > horas_primeira_resposta),
    ativo                   BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE categoria
(
    categoria_id         BIGSERIAL PRIMARY KEY,
    nome                 VARCHAR(80) UNIQUE   NOT NULL,
    prioridade_padrao_id BIGINT               NOT NULL REFERENCES prioridade (prioridade_id),
    ativo                BOOLEAN DEFAULT TRUE NOT NULL
);

CREATE TABLE chamado
(
    chamado_id              BIGSERIAL PRIMARY KEY,
    numero                  VARCHAR(10) UNIQUE NOT NULL,
    titulo                  VARCHAR(120)       NOT NULL,
    descricao               TEXT               NOT NULL,
    status                  VARCHAR(30)        NOT NULL CHECK (status IN
                                                               ('ABERTO', 'EM_ATENDIMENTO', 'AGUARDANDO_SOLICITANTE',
                                                                'RESOLVIDO', 'FECHADO', 'CANCELADO')),
    categoria_id            BIGINT             NOT NULL REFERENCES categoria (categoria_id),
    prioridade_id           BIGINT             NOT NULL REFERENCES prioridade (prioridade_id),
    solicitante_id          BIGINT             NOT NULL REFERENCES usuario (usuario_id),
    registrado_por_id       BIGINT             NOT NULL REFERENCES usuario (usuario_id),
    responsavel_id          BIGINT REFERENCES usuario (usuario_id),
    aberto_em               TIMESTAMPTZ        NOT NULL,
    prazo_primeira_resposta TIMESTAMPTZ        NOT NULL,
    prazo_solucao           TIMESTAMPTZ        NOT NULL,
    primeira_resposta_em    TIMESTAMPTZ,
    resolvido_em            TIMESTAMPTZ,
    fechado_em              TIMESTAMPTZ,
    solucao                 TEXT,
    motivo_cancelamento     VARCHAR(500),
    cancelado_em            TIMESTAMPTZ,
    avaliacao_nota          SMALLINT CHECK (avaliacao_nota BETWEEN 1 AND 5),
    avaliacao_comentario    VARCHAR(500),
    avaliado_em             TIMESTAMPTZ,
    version                 INT                NOT NULL
);

CREATE TABLE chamado_comentario
(
    chamado_comentario_id BIGSERIAL PRIMARY KEY,
    chamado_id            BIGINT                                NOT NULL REFERENCES chamado (chamado_id),
    autor_id              BIGINT                                NOT NULL REFERENCES usuario (usuario_id),
    texto                 TEXT                                  NOT NULL,
    interno               BOOLEAN     DEFAULT FALSE             NOT NULL,
    criado_em             TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE chamado_anexo
(
    chamado_anexo_id BIGSERIAL PRIMARY KEY,
    chamado_id       BIGINT                                NOT NULL REFERENCES chamado (chamado_id),
    enviado_por_id   BIGINT                                NOT NULL REFERENCES usuario (usuario_id),
    nome_original    VARCHAR(200)                          NOT NULL,
    tipo_conteudo    VARCHAR(50)                           NOT NULL CHECK (tipo_conteudo IN ('image/jpeg', 'image/png', 'application/pdf')),
    tamanho_bytes    BIGINT                                NOT NULL CHECK (tamanho_bytes > 0 AND tamanho_bytes <= 5242880),
    caminho          VARCHAR(300)                          NOT NULL,
    criado_em        TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE chamado_historico
(
    chamado_historico_id BIGSERIAL PRIMARY KEY,
    chamado_id           BIGINT                                NOT NULL REFERENCES chamado (chamado_id),
    usuario_id           BIGINT                                NOT NULL REFERENCES usuario (usuario_id),
    campo                VARCHAR(30)                           NOT NULL CHECK (campo IN ('STATUS', 'PRIORIDADE', 'RESPONSAVEL')),
    valor_anterior       VARCHAR(100),
    valor_novo           VARCHAR(100)                          NOT NULL,
    observacao           VARCHAR(500),
    criado_em            TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE chamado_pausa
(
    chamado_pausa_id BIGSERIAL PRIMARY KEY,
    chamado_id       BIGINT      NOT NULL REFERENCES chamado (chamado_id),
    inicio           TIMESTAMPTZ NOT NULL,
    fim              TIMESTAMPTZ
);

CREATE TABLE sequencia_chamado
(
    ano           INT PRIMARY KEY,
    ultimo_numero INT NOT NULL
);

INSERT INTO prioridade (nome, ordem, horas_primeira_resposta, horas_solucao)
VALUES
    ('BAIXA', 1, 24, 72),
    ('MEDIA', 2, 12, 48),
    ('ALTA', 3, 4, 24),
    ('URGENTE', 4, 1, 8);