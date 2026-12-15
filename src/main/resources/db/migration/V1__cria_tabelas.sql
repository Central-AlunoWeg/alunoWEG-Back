-- Schema base da Central AlunoWEG (TEC02), alinhado aos diagramas conceitual, de classes e de casos de uso.
-- Regra do time: nunca editar este arquivo depois de aplicado; mudanças vão em uma nova migration.


-- Aluno, Atendente e Administrador são especializações de Usuário (diagrama "é um"):
-- ficam na mesma tabela, diferenciados pela coluna perfil.
CREATE TABLE usuarios (
                          id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                          nome            VARCHAR(120) NOT NULL,
    -- VARCHAR, e não INT, para preservar zeros à esquerda (ex.: 000000).
                          numero_cadastro VARCHAR(20)  NOT NULL,
                          cpf             CHAR(11)     NOT NULL,
                          email           VARCHAR(160) NOT NULL,
                          senha_hash      VARCHAR(100) NOT NULL,
                          data_nascimento DATE         NULL,
                          perfil          VARCHAR(20)  NOT NULL,
    -- matricula e turma_id pertencem só ao perfil ALUNO.
                          matricula       VARCHAR(20)  NULL,
                          turma_id        BIGINT       NULL,
                          ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
                          criado_em       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT uk_usuarios_numero_cadastro UNIQUE (numero_cadastro),
                          CONSTRAINT uk_usuarios_cpf UNIQUE (cpf),
                          CONSTRAINT uk_usuarios_email UNIQUE (email),
                          CONSTRAINT uk_usuarios_matricula UNIQUE (matricula),
                          CONSTRAINT ck_usuarios_perfil CHECK (perfil IN ('ALUNO', 'ATENDENTE', 'ADMIN')),
    -- Aluno (1,1) refere-se a Turma e é identificado pela matrícula.
                          CONSTRAINT ck_usuarios_aluno CHECK (perfil <> 'ALUNO' OR (matricula IS NOT NULL AND turma_id IS NOT NULL))
);


-- Administrador 1 gerencia 0..* turmas; Turma 1 tem 0..* alunos.
CREATE TABLE turmas (
                        id                BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                        nome              VARCHAR(100) NOT NULL,
                        quantidade_alunos INT          NOT NULL DEFAULT 0,
    -- Caso de uso "Cadastrar Turma" estende "Inativar".
                        ativo             BOOLEAN      NOT NULL DEFAULT TRUE,
                        administrador_id  BIGINT       NOT NULL,
                        CONSTRAINT uk_turmas_nome UNIQUE (nome),
                        CONSTRAINT fk_turmas_administrador FOREIGN KEY (administrador_id) REFERENCES usuarios (id),
                        CONSTRAINT ck_turmas_quantidade_alunos CHECK (quantidade_alunos >= 0)
);


-- Criada depois de turmas, que por sua vez depende de usuarios.
ALTER TABLE usuarios
    ADD CONSTRAINT fk_usuarios_turma FOREIGN KEY (turma_id) REFERENCES turmas (id);


-- Administrador 1 configura 0..* tipos de solicitação.
CREATE TABLE tipos_solicitacao (
                                   id                 BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                   nome               VARCHAR(100) NOT NULL,
                                   exige_declaracao   VARCHAR(10)  NOT NULL DEFAULT 'NAO',
                                   exige_horario      BOOLEAN      NOT NULL DEFAULT FALSE,
                                   motivo_obrigatorio BOOLEAN      NOT NULL DEFAULT FALSE,
                                   ativo              BOOLEAN      NOT NULL DEFAULT TRUE,
                                   administrador_id   BIGINT       NOT NULL,
                                   CONSTRAINT uk_tipos_solicitacao_nome UNIQUE (nome),
                                   CONSTRAINT fk_tipos_solicitacao_administrador FOREIGN KEY (administrador_id) REFERENCES usuarios (id),
                                   CONSTRAINT ck_tipos_solicitacao_exige_declaracao CHECK (exige_declaracao IN ('NAO', 'OPCIONAL', 'SIM'))
);


CREATE TABLE solicitacoes (
                              id                   BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
                              protocolo            VARCHAR(11) NOT NULL,
                              aluno_id             BIGINT      NOT NULL,
                              tipo_solicitacao_id  BIGINT      NOT NULL,
                              descricao            TEXT        NULL,
                              data_ocorrido        DATE        NOT NULL,
                              horario              TIME        NULL,
                              status               VARCHAR(30) NOT NULL,
    -- Justificativa da última decisão do atendente; o histórico guarda todas.
                              justificativa        TEXT        NULL,
    -- Atendente (0,1) analisa a solicitação.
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
-- O filtro por turma usa o índice da FK usuarios.turma_id.
CREATE INDEX ix_solicitacoes_tipo ON solicitacoes (tipo_solicitacao_id);
CREATE INDEX ix_solicitacoes_criado_em ON solicitacoes (criado_em);
CREATE INDEX ix_solicitacoes_status ON solicitacoes (status);


CREATE TABLE anexos (
                        id              BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                        solicitacao_id  BIGINT       NOT NULL,
                        nome_arquivo    VARCHAR(255) NOT NULL,
    -- Nome do arquivo em disco (UUID); o caminho nunca é exposto ao cliente (RNF009).
                        nome_armazenado CHAR(36)     NOT NULL,
                        formato         VARCHAR(4)   NOT NULL,
                        tamanho_bytes   BIGINT       NOT NULL,
                        data_envio      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT uk_anexos_nome_armazenado UNIQUE (nome_armazenado),
                        CONSTRAINT fk_anexos_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes (id),
                        CONSTRAINT ck_anexos_formato CHECK (formato IN ('PDF', 'JPG', 'PNG')),
    -- Limite de 5 MB (RF003).
                        CONSTRAINT ck_anexos_tamanho CHECK (tamanho_bytes BETWEEN 1 AND 5242880)
);


-- Histórico imutável (RNF010): a aplicação só insere, nunca atualiza ou apaga.
CREATE TABLE historico_status (
                                  id              BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                  solicitacao_id  BIGINT      NOT NULL,
                                  status_anterior VARCHAR(30) NULL,
                                  status_novo     VARCHAR(30) NOT NULL,
                                  justificativa   TEXT        NULL,
                                  alterado_por    BIGINT      NOT NULL,
                                  data_alteracao  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT fk_historico_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes (id),
                                  CONSTRAINT fk_historico_alterado_por FOREIGN KEY (alterado_por) REFERENCES usuarios (id)
);


CREATE TABLE notificacoes (
                              id             BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                              usuario_id     BIGINT       NOT NULL,
                              solicitacao_id BIGINT       NULL,
                              mensagem       VARCHAR(255) NOT NULL,
                              lida           BOOLEAN      NOT NULL DEFAULT FALSE,
                              data_envio     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT fk_notificacoes_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id),
                              CONSTRAINT fk_notificacoes_solicitacao FOREIGN KEY (solicitacao_id) REFERENCES solicitacoes (id)
);


-- O sino consulta "não lidas do usuário" a cada polling (RF007).
CREATE INDEX ix_notificacoes_usuario_lida ON notificacoes (usuario_id, lida);


-- Administrador 1 gerencia 0..* FAQs; categorias fixas do enum CategoriaFAQ.
CREATE TABLE faq (
                     id               BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
                     pergunta         VARCHAR(255) NOT NULL,
                     resposta         TEXT         NOT NULL,
                     categoria        VARCHAR(30)  NOT NULL,
    -- RF006: só perguntas ativas aparecem.
                     ativo            BOOLEAN      NOT NULL DEFAULT TRUE,
                     data_atualizacao DATE         NOT NULL DEFAULT (CURRENT_DATE),
                     administrador_id BIGINT       NOT NULL,
                     CONSTRAINT fk_faq_administrador FOREIGN KEY (administrador_id) REFERENCES usuarios (id),
                     CONSTRAINT ck_faq_categoria CHECK (categoria IN
                                                        ('PONTO_E_AUSENCIA', 'AMBULATORIO_E_ATESTADO', 'CRACHA_E_JALECO', 'EPI',
                                                         'VALE_TRANSPORTE', 'WEG_PLUS', 'EVENTOS_E_RH', 'CADASTRO_E_DOCUMENTOS'))
);


CREATE INDEX ix_faq_categoria ON faq (categoria);