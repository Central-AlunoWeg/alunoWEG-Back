INSERT INTO tipos_solicitacao (nome, exige_declaracao, exige_horario, motivo_obrigatorio) VALUES
('Alistamento',                              'NAO', FALSE, FALSE),
('Evento escolar (previamente autorizado)',  'NAO', FALSE, FALSE),
('Visitas programadas WEG',                  'NAO', FALSE, FALSE),
('Entrada tardia',                           'NAO', TRUE,  FALSE),
('Perdi/Esqueci o crachá',                   'NAO', FALSE, FALSE),
('Registro do ponto (erro, esquecimento)',   'NAO', TRUE,  FALSE),
('Saída antecipada',                         'NAO', TRUE,  FALSE),
('Falta (dia inteiro)',                      'NAO', FALSE, FALSE),
('Atraso de ônibus',                         'NAO', TRUE,  FALSE),
('Documento (RG, CPF, passaporte)',          'NAO', FALSE, FALSE),
('Saída particular',                         'NAO', TRUE,  TRUE),
('EPI',                                      'NAO', FALSE, FALSE),
('Outro',                                    'NAO', FALSE, TRUE);

-- Saida particular (informar o motivo no proximo item)

-- EPI(ali que vai ter a opção de qual EPI ele precisa, incluindo o oculos de grau)