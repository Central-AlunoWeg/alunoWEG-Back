-- Schema base da Central AlunoWEG (TEC02).
-- Regra do time: nunca editar este arquivo depois de aplicado; mudanças vão em uma nova migration.

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    registration  VARCHAR(20)  NOT NULL,
    email         VARCHAR(160) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_registration UNIQUE (registration),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ALUNO', 'ATENDENTE', 'ADMIN'))
);

CREATE TABLE request_types (
    id                   BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name                 VARCHAR(100) NOT NULL,
    requires_time        BOOLEAN      NOT NULL DEFAULT FALSE,
    requires_attachment  BOOLEAN      NOT NULL DEFAULT FALSE,
    requires_description BOOLEAN      NOT NULL DEFAULT FALSE,
    active               BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_request_types_name UNIQUE (name)
);

CREATE TABLE requests (
    id              BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    protocol        VARCHAR(11) NOT NULL,
    student_id      BIGINT      NOT NULL,
    request_type_id BIGINT      NOT NULL,
    occurred_on     DATE        NOT NULL,
    occurred_time   TIME        NULL,
    description     TEXT        NULL,
    status          VARCHAR(30) NOT NULL,
    assigned_to     BIGINT      NULL,
    -- Concorrência otimista (RNF012): o JPA usa esta coluna com @Version.
    version         INT         NOT NULL DEFAULT 0,
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_requests_protocol UNIQUE (protocol),
    CONSTRAINT fk_requests_student FOREIGN KEY (student_id) REFERENCES users (id),
    CONSTRAINT fk_requests_type FOREIGN KEY (request_type_id) REFERENCES request_types (id),
    CONSTRAINT fk_requests_assigned_to FOREIGN KEY (assigned_to) REFERENCES users (id),
    CONSTRAINT ck_requests_status CHECK (status IN
        ('ENVIADA', 'EM_ANALISE', 'PENDENTE_COMPLEMENTACAO', 'APROVADA', 'RECUSADA', 'CANCELADA'))
);

-- Índices das colunas de filtro do painel de atendimento (tipo, data, status).
CREATE INDEX ix_requests_type ON requests (request_type_id);
CREATE INDEX ix_requests_created_at ON requests (created_at);
CREATE INDEX ix_requests_status ON requests (status);

CREATE TABLE attachments (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id    BIGINT       NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    -- Nome do arquivo em disco (UUID); o caminho nunca é exposto ao cliente (RNF009).
    stored_name   CHAR(36)     NOT NULL,
    content_type  VARCHAR(100) NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    uploaded_by   BIGINT       NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_attachments_stored_name UNIQUE (stored_name),
    CONSTRAINT fk_attachments_request FOREIGN KEY (request_id) REFERENCES requests (id),
    CONSTRAINT fk_attachments_uploaded_by FOREIGN KEY (uploaded_by) REFERENCES users (id)
);

-- Histórico imutável (RNF010): a aplicação só insere, nunca atualiza ou apaga.
CREATE TABLE request_status_history (
    id              BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
    request_id      BIGINT      NOT NULL,
    previous_status VARCHAR(30) NULL,
    new_status      VARCHAR(30) NOT NULL,
    changed_by      BIGINT      NOT NULL,
    justification   TEXT        NULL,
    changed_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_history_request FOREIGN KEY (request_id) REFERENCES requests (id),
    CONSTRAINT fk_history_changed_by FOREIGN KEY (changed_by) REFERENCES users (id)
);

CREATE TABLE notifications (
    id         BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT       NOT NULL,
    request_id BIGINT       NULL,
    message    VARCHAR(255) NOT NULL,
    is_read    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_notifications_request FOREIGN KEY (request_id) REFERENCES requests (id)
);

-- O sino consulta "não lidas do usuário" a cada polling (RF007).
CREATE INDEX ix_notifications_user_read ON notifications (user_id, is_read);

CREATE TABLE faq_categories (
    id     BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    active BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_faq_categories_name UNIQUE (name)
);

CREATE TABLE faq_items (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT       NOT NULL,
    question    VARCHAR(255) NOT NULL,
    answer      TEXT         NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_faq_items_category FOREIGN KEY (category_id) REFERENCES faq_categories (id)
);
