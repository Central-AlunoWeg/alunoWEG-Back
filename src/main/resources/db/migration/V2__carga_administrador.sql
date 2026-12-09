-- Administrador inicial (dados fictícios, RNF001). Senha de desenvolvimento: Admin@2026 (hash BCrypt).
-- Troque a senha no primeiro acesso de qualquer ambiente que não seja o seu computador.
INSERT INTO users (name, registration, email, password_hash, role)
VALUES ('Administrador', '000000', 'admin@alunoweg.local',
        '$2y$10$RNJOnLy3S/m53kgq18sFleCLS2PcfaabFeRGBjSCBTTAySF.Qbu2y', 'ADMIN');
