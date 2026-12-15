-- Administrador 1 configura 0..* tipos: a carga inicial fica em nome do administrador da V2.
SET @admin_id = (SELECT id FROM usuarios WHERE numero_cadastro = '000000');


INSERT INTO tipos_solicitacao (nome, exige_declaracao, exige_horario, motivo_obrigatorio, administrador_id) VALUES
('Alistamento',                              'NAO', FALSE, FALSE, @admin_id),
('Evento escolar (previamente autorizado)',  'NAO', FALSE, FALSE, @admin_id),
('Visitas programadas WEG',                  'NAO', FALSE, FALSE, @admin_id),
('Entrada tardia',                           'NAO', TRUE,  FALSE, @admin_id),
('Perdi/Esqueci o crachá',                   'NAO', FALSE, FALSE, @admin_id),
('Registro do ponto (erro, esquecimento)',   'NAO', TRUE,  FALSE, @admin_id),
('Saída antecipada',                         'NAO', TRUE,  FALSE, @admin_id),
('Falta (dia inteiro)',                      'NAO', FALSE, FALSE, @admin_id),
('Atraso de ônibus',                         'NAO', TRUE,  FALSE, @admin_id),
('Documento (RG, CPF, passaporte)',          'NAO', FALSE, FALSE, @admin_id),
('Saída particular',                         'NAO', TRUE,  TRUE,  @admin_id),
('EPI',                                      'NAO', FALSE, FALSE, @admin_id),
('Outro',                                    'NAO', FALSE, TRUE,  @admin_id);


-- Saida particular (informar o motivo no proximo item)


-- EPI(ali que vai ter a opção de qual EPI ele precisa, incluindo o oculos de grau)