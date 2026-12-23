INSERT INTO prioridade (nome, ordem, horas_primeira_resposta, horas_solucao)
VALUES ('BAIXA', 1, 24, 72),
       ('MEDIA', 2, 12, 48),
       ('ALTA', 3, 4, 24),
       ('URGENTE', 4, 1, 8);

INSERT INTO categoria (nome, prioridade_padrao_id)
VALUES ('Hardware', (SELECT prioridade_id FROM prioridade WHERE nome = 'Alta')),
       ('Rede', (SELECT prioridade_id FROM prioridade WHERE nome = 'Alta')),
       ('Sistema SIGH', (SELECT prioridade_id FROM prioridade WHERE nome = 'Média')),
       ('Acesso e senha', (SELECT prioridade_id FROM prioridade WHERE nome = 'Média')),
       ('Impressora', (SELECT prioridade_id FROM prioridade WHERE nome = 'Baixa'));

INSERT INTO setor (nome)
VALUES ('TI'),
       ('Administrativo'),
       ('Financeiro');

INSERT INTO usuario(nome, email, senha_hash, perfil, setor_id)
VALUES ('Solicitante', 'solic@email.com', '$2a$10$6l.JT8fVMG/ME9.kamu3de4Rr8hjmf3vXtafefM91wFAyqb.MOG3W', 'SOLICITANTE',
        3),
       ('Tecnico', 'tec@email.com', '$2a$10$D4tby2CwmhRaVdwWvs4Jb.Uhvdyo58.YWrzQ5pQes06.HtOvtgNf2', 'TECNICO', 1),
       ('Admin', 'admin@email.com', '$2a$10$2isWvVXwNlOcUvAfita9EexlPk3YShYKqSmldbd1dtH6R68NVeG/S', 'ADMIN', 2)
