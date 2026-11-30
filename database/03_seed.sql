-- 15 Pessoas (1..10 = Artistas | 11..12 = Secretários | 13..15 = Engenheiros)
INSERT INTO PESSOA (id_pessoa, nome, telefone, email) VALUES
  (1,  'Ana Clara Silva',   '(61) 98765-4321', 'ana.silva@email.com'),
  (2,  'Lucas Mendes',      '(61) 99876-5432', 'lucas.mendes@email.com'),
  (3,  'Mariana Rocha',     '(61) 99111-2233', 'mariana.rocha@email.com'),
  (4,  'Pedro Henrique',    '(61) 99222-3344', 'pedro.henrique@email.com'),
  (5,  'Camila Ferreira',   '(61) 99333-4455', 'camila.ferreira@email.com'),
  (6,  'Thiago Alves',      '(61) 99444-5566', 'thiago.alves@email.com'),
  (7,  'Juliana Martins',   '(61) 99555-6677', 'juliana.martins@email.com'),
  (8,  'Bruno Carvalho',    '(61) 99666-7788', 'bruno.carvalho@email.com'),
  (9,  'Larissa Ribeiro',   '(61) 99777-8899', 'larissa.ribeiro@email.com'),
  (10, 'Gabriel Nogueira',  '(61) 99888-9900', 'gabriel.nogueira@email.com'),
  (11, 'Marcos Oliveira',   '(61) 97654-3210', 'marcos.oliveira@estudio.com'),
  (12, 'Fernanda Lima',     '(61) 97543-2109', 'fernanda.lima@estudio.com'),
  (13, 'Beatriz Costa',     '(61) 96543-2109', 'beatriz.costa@estudio.com'),
  (14, 'Rafael Souza',      '(61) 95432-1098', 'rafael.souza@estudio.com'),
  (15, 'Diego Santana',     '(61) 94321-0987', 'diego.santana@estudio.com');

INSERT INTO ARTISTA (id_pessoa) VALUES (1),(2),(3),(4),(5),(6),(7),(8),(9),(10);
INSERT INTO FUNCIONARIO (id_pessoa) VALUES (11),(12),(13),(14),(15);
INSERT INTO SECRETARIO (id_pessoa) VALUES (11),(12);
INSERT INTO ENGENHEIRO_SOM (id_pessoa) VALUES (13),(14),(15);

-- 3 Estúdios (unidade de negócio — quantidade inferior a 10 justificada pelo domínio)
INSERT INTO ESTUDIO (id_estudio, nome, endereco, telefone) VALUES
  (1, 'SoundWave Asa Norte', 'CLN 208 Bloco B - Brasília, DF', '(61) 3210-9876'),
  (2, 'Acústica Sudoeste',   'CLSW 302 Bloco A - Brasília, DF', '(61) 3543-2109'),
  (3, 'Vibe Águas Claras',   'Av. Castanheiras, 820 - Brasília, DF', '(61) 3612-4455');

-- 10 Salas
INSERT INTO SALA (id_sala, id_estudio, capacidade) VALUES
  (1, 1, 10), (2, 1, 6), (3, 1, 4), (4, 1, 8),
  (5, 2, 12), (6, 2, 5), (7, 2, 4),
  (8, 3, 10), (9, 3, 6), (10, 3, 3);

-- 10 Equipamentos
INSERT INTO EQUIPAMENTO (id_equipamento, id_estudio, nome, marca, status) VALUES
  (1,  1, 'Microfone Condensador U87',     'Neumann',  'Disponível'),
  (2,  1, 'Mesa Analógica 24 Canais',      'SSL',      'Em uso'),
  (3,  1, 'Amplificador Twin Reverb',      'Fender',   'Manutenção'),
  (4,  1, 'Interface de Áudio Apollo x8',  'Universal Audio', 'Disponível'),
  (5,  2, 'Par de Monitores HS8',          'Yamaha',   'Disponível'),
  (6,  2, 'Microfone Dinâmico SM7B',       'Shure',    'Disponível'),
  (7,  2, 'Controlador MIDI 61 Teclas',    'Arturia',  'Em uso'),
  (8,  3, 'Bateria Acústica Stage Custom', 'Yamaha',   'Disponível'),
  (9,  3, 'Compressor Óptico LA-2A',       'Teletronix', 'Disponível'),
  (10, 3, 'Fone de Referência DT 770 Pro', 'Beyerdynamic', 'Disponível');

-- 10 Slots de Horário
INSERT INTO HORARIO_SLOT (id_slot, id_sala, hora_inicio, hora_fim) VALUES
  (1,  1,  '09:00:00', '13:00:00'),
  (2,  1,  '14:00:00', '18:00:00'),
  (3,  2,  '09:00:00', '13:00:00'),
  (4,  3,  '14:00:00', '18:00:00'),
  (5,  4,  '19:00:00', '23:00:00'),
  (6,  5,  '09:00:00', '13:00:00'),
  (7,  6,  '14:00:00', '18:00:00'),
  (8,  7,  '10:00:00', '14:00:00'),
  (9,  8,  '15:00:00', '19:00:00'),
  (10, 9,  '18:00:00', '22:00:00');

-- 10 Agendamentos
INSERT INTO AGENDAMENTO (id_agendamento, id_artista, id_secretario, data_reserva, valor_total) VALUES
  (1,  1,  11, '2026-11-01', 1200.00),
  (2,  2,  11, '2026-11-02', 650.00),
  (3,  3,  12, '2026-11-03', 800.00),
  (4,  4,  11, '2026-11-04', 950.00),
  (5,  5,  12, '2026-11-05', 500.00),
  (6,  6,  11, '2026-11-06', 1100.00),
  (7,  7,  12, '2026-11-07', 720.00),
  (8,  8,  11, '2026-11-08', 600.00),
  (9,  9,  12, '2026-11-09', 1400.00),
  (10, 10, 11, '2026-11-10', 850.00);

-- 12 Pagamentos
INSERT INTO PAGAMENTO (id_pagamento, id_agendamento, data, valor, metodo) VALUES
  (1,  1,  '2026-11-01', 600.00,  'PIX'),
  (2,  1,  '2026-11-05', 600.00,  'Cartão de Crédito'),
  (3,  2,  '2026-11-02', 650.00,  'PIX'),
  (4,  3,  '2026-11-03', 800.00,  'Cartão de Débito'),
  (5,  4,  '2026-11-04', 475.00,  'PIX'),
  (6,  4,  '2026-11-10', 475.00,  'PIX'),
  (7,  5,  '2026-11-05', 500.00,  'Dinheiro'),
  (8,  6,  '2026-11-06', 1100.00, 'Cartão de Crédito'),
  (9,  7,  '2026-11-07', 720.00,  'PIX'),
  (10, 8,  '2026-11-08', 600.00,  'PIX'),
  (11, 9,  '2026-11-09', 1400.00, 'Cartão de Crédito'),
  (12, 10, '2026-11-10', 850.00,  'PIX');

-- 11 Sessões (sem conflito de sala + slot + data)
INSERT INTO SESSAO (id_sessao, id_agendamento, id_sala, id_slot, data_hora, tipo, status) VALUES
  (1,  1,  1, 1,  '2026-11-15 09:00:00', 'Gravação',      'Concluída'),
  (2,  1,  1, 2,  '2026-11-15 14:00:00', 'Mixagem',       'Concluída'),
  (3,  2,  2, 3,  '2026-11-16 09:00:00', 'Gravação',      'Concluída'),
  (4,  3,  3, 4,  '2026-11-17 14:00:00', 'Masterização',  'Concluída'),
  (5,  4,  4, 5,  '2026-11-18 19:00:00', 'Gravação',      'Concluída'),
  (6,  5,  5, 6,  '2026-11-19 09:00:00', 'Ensaio',        'Concluída'),
  (7,  6,  6, 7,  '2026-11-20 14:00:00', 'Gravação',      'Agendada'),
  (8,  7,  7, 8,  '2026-11-21 10:00:00', 'Mixagem',       'Agendada'),
  (9,  8,  8, 9,  '2026-11-22 15:00:00', 'Gravação',      'Agendada'),
  (10, 9,  9, 10, '2026-11-23 18:00:00', 'Masterização',  'Agendada'),
  (11, 10, 1, 1,  '2026-11-24 09:00:00', 'Gravação',      'Agendada');

-- 10 Faixas Gravadas (chave composta id_sessao + num_faixa)
INSERT INTO FAIXA_GRAVADA (id_sessao, num_faixa, titulo, duracao) VALUES
  (1, 1, 'Ventos do Cerrado',      '00:03:45'),
  (1, 2, 'Horizonte Perdido',      '00:04:12'),
  (3, 1, 'Noite no Eixão',         '00:02:58'),
  (3, 2, 'Sinal Verde',            '00:03:20'),
  (4, 1, 'Eco Analógico (Master)', '00:04:05'),
  (5, 1, 'Chuva de Novembro',      '00:03:50'),
  (5, 2, 'Acústico da Madrugada',  '00:03:11'),
  (7, 1, 'Pulso Urbano',           '00:02:47'),
  (9, 1, 'Linha de Baixo',         '00:04:30'),
  (11, 1, 'Abertura 2026',         '00:03:15');

-- 12 Alocações de Engenheiros
INSERT INTO SESSAO_ENGENHEIRO (id_sessao, id_engenheiro) VALUES
  (1, 13), (1, 14), (2, 13), (3, 14), (4, 15), (5, 13),
  (6, 15), (7, 14), (8, 13), (9, 15), (10, 14), (11, 13);

-- Sincronização das sequences de autoincremento
SELECT setval(pg_get_serial_sequence('pessoa', 'id_pessoa'), COALESCE(MAX(id_pessoa), 1)) FROM pessoa;
SELECT setval(pg_get_serial_sequence('estudio', 'id_estudio'), COALESCE(MAX(id_estudio), 1)) FROM estudio;
SELECT setval(pg_get_serial_sequence('sala', 'id_sala'), COALESCE(MAX(id_sala), 1)) FROM sala;
SELECT setval(pg_get_serial_sequence('equipamento', 'id_equipamento'), COALESCE(MAX(id_equipamento), 1)) FROM equipamento;
SELECT setval(pg_get_serial_sequence('horario_slot', 'id_slot'), COALESCE(MAX(id_slot), 1)) FROM horario_slot;
SELECT setval(pg_get_serial_sequence('agendamento', 'id_agendamento'), COALESCE(MAX(id_agendamento), 1)) FROM agendamento;
SELECT setval(pg_get_serial_sequence('pagamento', 'id_pagamento'), COALESCE(MAX(id_pagamento), 1)) FROM pagamento;
SELECT setval(pg_get_serial_sequence('sessao', 'id_sessao'), COALESCE(MAX(id_sessao), 1)) FROM sessao;