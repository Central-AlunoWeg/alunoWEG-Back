-- Schema base da Central AlunoWEG (TEC02).
-- Regra do time: nunca editar este arquivo depois de aplicado; mudanças vão em uma nova migration.

CREATE TABLE usuarios (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(120) NOT NULL,
    cadastro   VARCHAR(20)  NOT NULL,
    email      VARCHAR(160) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    perfil     VARCHAR(20)  NOT NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuarios_cadastro UNIQUE (cadastro),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('ALUNO', 'ATENDENTE', 'ADMIN'))
);

CREATE TABLE tipos_solicitacao (
    id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome            VARCHAR(100) NOT NULL,
    exige_horario   BOOLEAN      NOT NULL DEFAULT FALSE,
    exige_anexo     BOOLEAN      NOT NULL DEFAULT FALSE,
    exige_descricao BOOLEAN      NOT NULL DEFAULT FALSE,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_tipos_solicitacao_nome UNIQUE (nome)
);

CREATE TABLE solicitacoes (
    id                   BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    protocolo            VARCHAR(11) NOT NULL,
    aluno_id             BIGINT      NOT NULL,
    tipo_solicitacao_id  BIGINT      NOT NULL,
    data_ocorrido        DATE        NOT NULL,
    horario_ocorrido     TIME        NULL,
    descricao            TEXT        NULL,
    status               VARCHAR(30) NOT NULL,
    responsavel_id       BIGINT      NULL,
    -- Concorrência otimista (RNF012): o JPA usa esta coluna com @Version.
    versao               INT         NOT NULL DEFAULT 0,
    criado_em            DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_solicitacoes_protocolo UNIQUE (protocolo),
    CONSTRAINT fk_solicitacoes_aluno FOREIGN KEY (aluno_id) REFERENCES usuarios (id),
    CONSTRAINT fk_solicitacoes_tipo FOREIGN KEY (tipo_solicitacao_id) REFERENCES tipos_solicitacao (id),
    CONSTRAINT fk_solicitacoes_responsavel FOREIGN KEY (responsavel_id) REFERENCES usuarios (id),
    CONSTRAINT ck_solicitacoes_status CHECK (status IN
        ('ENVIADA', 'EM_ANALISE', 'PENDENTE_COMPLEMENTACAO', 'APROVADA', 'RECUSADA', 'CANCELADA'))
);

-- Índices das colunas de filtro do painel de atendimento (tipo, data, status).
CREATE INDEX ix_solicitacoes_tipo ON solicitacoes (tipo_solicitacao_id);
CREATE INDEX ix_solicitacoes_criado_em ON solicitacoes (criado_em);
CREATE INDEX ix_solicitacoes_status ON solicitacoes (status);

CREATE TABLE anexos (
    id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    solicitacao_id  BIGINT       NOT NULL,
    nome_original   VARCHAR(255) NOT NULL,
    -- Nome do arquivo em disco (UUID); o caminho nunca é exposto ao cliente (RNF009).
    nome_armazenado CHAR(36)     NOT NULL,
    tipo_conteudo   VARCHAR(100) NOT NULL,
    tamanho_bytes   BIGINT       NOT NULL,
    enviado_por     BIGINT       NOT NULL,
    criado_em       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_anexos_nome_armazenado UNIQUE (nome_armazenado),
    CONSTRAINT fk_anexos_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes (id),
    CONSTRAINT fk_anexos_enviado_por FOREIGN KEY (enviado_por) REFERENCES usuarios (id)
);

-- Histórico imutável (RNF010): a aplicação só insere, nunca atualiza ou apaga.
CREATE TABLE historico_status (
    id              BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    solicitacao_id  BIGINT      NOT NULL,
    status_anterior VARCHAR(30) NULL,
    status_novo     VARCHAR(30) NOT NULL,
    alterado_por    BIGINT      NOT NULL,
    justificativa   TEXT        NULL,
    alterado_em     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historico_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes (id),
    CONSTRAINT fk_historico_alterado_por FOREIGN KEY (alterado_por) REFERENCES usuarios (id)
);

CREATE TABLE notificacoes (
    id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    usuario_id     BIGINT       NOT NULL,
    solicitacao_id BIGINT       NULL,
    mensagem       VARCHAR(255) NOT NULL,
    lida           BOOLEAN      NOT NULL DEFAULT FALSE,
    criado_em      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notificacoes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
    CONSTRAINT fk_notificacoes_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes (id)
);

-- O sino consulta "não lidas do usuário" a cada polling (RF007).
CREATE INDEX ix_notificacoes_usuario_lida ON notificacoes (usuario_id, lida);

CREATE TABLE faq_categorias (
    id    BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nome  VARCHAR(100) NOT NULL,
    ativo BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_faq_categorias_nome UNIQUE (nome)
);

CREATE TABLE faq_perguntas (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    categoria_id BIGINT       NOT NULL,
    pergunta     VARCHAR(255) NOT NULL,
    resposta     TEXT         NOT NULL,
    ativo        BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_faq_perguntas_categoria FOREIGN KEY (categoria_id) REFERENCES faq_categorias (id)
);
